package com.example.designpattern.cacheaside;

/**
 * 【缓存旁路模式】（Cache-Aside，架构类）——旁路缓存服务：应用自己负责缓存读写，
 * 读时“先查缓存、未命中回源并回填”，写时“先落库、再处理缓存”
 * 意图：应用代码自己编排缓存与数据库的配合（缓存读写不经过框架，而是“旁路”在数据库旁边、由应用直接操纵），
 *      这是最常见的缓存用法。
 * 角色：旁路缓存服务（CacheAsideService）——缓存与数据库之间的“调度员”，模式核心。
 * 类结构：持有 Cache 与 MockDatabase 两个协作者；get(key) 实现读旁路（先查缓存 → 未命中回源 → 回填缓存），
 *         updateWithInvalidate(key, value) 与 updateWithRefresh(key, value) 提供两种写策略变体；
 *         同时维护命中/未命中计数，printStats() 输出命中率（命中率：缓存命中次数占总读取次数的比例）。
 * 设计思路：“旁路”的含义是——缓存不拦截数据库调用，读写流程全由应用代码显式编排：
 *         读：先查缓存，命中直接返回；未命中查库、回填缓存（下次就命中了）；
 *         写：先更新数据库（保证数据不丢），再处理缓存——两种变体：删除缓存（使失效，下次读回源回填）
 *         或同步改写缓存；删除缓存是标准姿势（实现简单、避免并发写覆盖、最终一致），
 *         改写缓存适合“更新后马上要读”的强一致（任何时刻读到的一定是最新值）需求。
 * 适用场景：读多写少的热点数据（用户资料、商品详情、字典）查询加速，Redis+MySQL 标准搭配。
 * Spring 对照：Spring Cache 的 @Cacheable（读：命中缓存直接返回，未命中执行方法并回填）与
 *             @CacheEvict（写：删除缓存）就是本类 get() 与 updateWithInvalidate() 的注解化版本。
 * 通俗理解：查单词——先翻手头小词典（缓存），没有才查大词典（数据库），查到后把词记到小词典上（回填）；
 *         大词典修订后（更新数据库），要么撕掉小词典上那页（删除缓存，下次重抄），要么当场改正（改写缓存）。
 */
public class CacheAsideService {

    /** 协作者一：内存缓存（快） */
    private final Cache cache;
    /** 协作者二：数据库（慢、权威） */
    private final MockDatabase database;
    /** 缓存命中次数（命中：要读的数据缓存里正好有） */
    private int hitCount = 0;
    /** 缓存未命中次数（未命中：缓存里没有，只能回源数据库） */
    private int missCount = 0;

    /**
     * 构造旁路缓存服务，绑定缓存与数据库两个协作者
     * @param cache    内存缓存
     * @param database 模拟数据库
     */
    public CacheAsideService(Cache cache, MockDatabase database) {
        this.cache = cache;
        this.database = database;
    }

    /**
     * 读旁路：先查缓存，命中直接返回；未命中查数据库并回填缓存（回填：把查库结果写进缓存，下次直接命中）
     * 这就是缓存旁路模式“读”的标准流程——应用自己编排，框架不介入。
     *
     * @param key 键
     * @return 值（来自缓存或数据库）；数据库也没有该键时返回 null
     */
    public String get(String key) {
        // 第一步：先查缓存（快）——缓存命中（要的数据缓存里正好有）就到此为止，数据库一次都不用碰
        if (cache.containsKey(key)) {
            hitCount++;
            System.out.println("  [旁路服务] 缓存命中：key=" + key + " → " + cache.get(key) + "（未查数据库）");
            return cache.get(key);
        }
        // 第二步：缓存未命中 → 回源数据库（慢）拿权威数据
        missCount++;
        System.out.println("  [旁路服务] 缓存未命中：key=" + key + "，回源数据库查询...");
        String value = database.query(key);
        if (value == null) {
            System.out.println("  [旁路服务] 数据库中也没有该 key，返回 null（生产环境面对缓存穿透会缓存空值兜底）");
            return null;
        }
        // 第三步：回填缓存（把查库结果写进缓存，下次同样的 key 直接命中，不用再查库）
        cache.put(key, value);
        System.out.println("  [旁路服务] 已回填缓存：key=" + key + " → " + value);
        return value;
    }

    /**
     * 写策略变体一（标准姿势）：先更新数据库，再删除缓存（使缓存失效）
     * 删除而不是改写的原因：实现简单、天然避免并发写导致的缓存与库不一致；
     * 缓存被删后，下一次读取必然未命中 → 回源数据库拿最新值并回填，保证读到的是新数据
     * （最终一致：允许短暂不一致，但最终会与数据库对齐）。
     *
     * @param key   键
     * @param value 新值
     */
    public void updateWithInvalidate(String key, String value) {
        System.out.println("  [旁路服务-变体一] 更新流程：先更新数据库，再删除缓存（使失效）...");
        database.update(key, value); // 第一步：先落库（数据库永远是权威，更新必须先写它，保证数据不丢）
        cache.remove(key);           // 第二步：删除缓存（使失效：删掉后下次读取必然回源拿最新值并回填）
        System.out.println("  [旁路服务-变体一] 缓存已删除（失效），下次读取将回源数据库并回填新值");
    }

    /**
     * 写策略变体二：先更新数据库，再同步改写缓存
     * 与变体一对比：缓存里始终是“更新后立刻可用”的新值，更新后紧接着的读取会直接命中缓存
     * （强一致：任何时刻读到的一定是最新值）；代价是多写一次缓存、
     * 并发更新时可能出现缓存被旧值覆盖的次序问题，因此生产上默认用变体一。
     *
     * @param key   键
     * @param value 新值
     */
    public void updateWithRefresh(String key, String value) {
        System.out.println("  [旁路服务-变体二] 更新流程：先更新数据库，再同步改写缓存...");
        database.update(key, value); // 第一步：先落库（与变体一相同，数据库永远先写）
        cache.put(key, value);       // 第二步：同步改写缓存（而不是删除）——更新后马上读，能直接命中新值
        System.out.println("  [旁路服务-变体二] 缓存已改写为新值，下次读取直接命中缓存（不再回源）");
    }

    /**
     * 输出缓存命中统计（命中率 = 命中次数 / 总读取次数，衡量缓存“帮数据库挡了多少次查询”）
     */
    public void printStats() {
        int total = hitCount + missCount;
        double hitRate = total == 0 ? 0.0 : (double) hitCount / total * 100;
        System.out.println("  [统计] 总读取 " + total + " 次：命中 " + hitCount + " 次、未命中 " + missCount
                + " 次，缓存命中率 " + String.format("%.1f%%", hitRate));
    }
}
