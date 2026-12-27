package com.example.designpattern.cacheaside;

/**
 * 【缓存旁路模式】（Cache-Aside，架构类）——演示客户端：首次读回源、二次读命中、两种写策略变体对比
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Cache（缓存）、MockDatabase（数据库）、CacheAsideService（旁路服务）等模式角色组装起来跑一遍
 * 类结构：CacheAsideDemo 扮演应用层调用方：创建 Cache/MockDatabase/CacheAsideService，
 *         按“读旁路 → 写变体一 → 写变体二 → 统计”的顺序演示。
 * 设计思路：演示按模式标准流程组织——（1）首次 get 必然未命中 → 回源数据库 → 回填缓存（读旁路三步曲）；
 *         （2）二次 get 直接命中缓存，数据库零压力（缓存的价值）；
 *         （3）updateWithInvalidate（删除缓存）：更新后再 get 又回源拿新值（标准姿势、最终一致）；
 *         （4）updateWithRefresh（改写缓存）：更新后再 get 直接命中新值（变体二、强一致）——
 *         两种写策略的取舍一目了然；（5）输出命中统计。
 * 适用场景：教学演示，直观感受 Redis+MySQL 旁路缓存的读写套路。
 * 运行方式：java com.example.designpattern.cacheaside.CacheAsideDemo
 * 通俗理解：查单词——第一次查“name”，小词典没有，翻大词典查到“张三”并抄到小词典上（回填）；
 *         第二次直接翻小词典（命中）；大词典改版后，要么撕掉小词典那页（变体一），要么当场改正（变体二）。
 */
public class CacheAsideDemo {

    /**
     * 程序入口：演示缓存旁路模式的读流程（先查缓存、未命中回源回填）与两种写策略（删缓存/改缓存）
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 缓存旁路模式（Cache-Aside）演示 ==========");
        System.out.println("核心思想：应用自己负责缓存读写——读：先查缓存，未命中查库并回填；写：先落库，再删缓存（或改缓存）\n");

        // 组装三件套：缓存（小词典）+ 数据库（大词典）+ 旁路服务（调度员）
        Cache cache = new Cache();
        MockDatabase database = new MockDatabase();
        CacheAsideService service = new CacheAsideService(cache, database);

        // ---- 场景一：首次读取——缓存未命中，回源数据库并回填缓存 ----
        // 演示特征：读旁路三步曲——先查缓存（未命中）→ 回源数据库（打印“查询数据库”）→ 回填缓存；
        //          首次读取必然走完整流程，缓存从一开始就“热”起来（预热：缓存里先有数据）
        System.out.println("【场景一】首次读取 key=name（缓存为空，必然未命中）...");
        System.out.println("  结果：" + service.get("name"));

        // ---- 场景二：二次读取——缓存命中，不再回源 ----
        // 演示特征：同样的 key 再读一次，直接从缓存返回，全程没有“查询数据库”日志——
        //          这就是缓存的价值：把数据库从重复查询中解放出来（命中率越高，数据库压力越小）
        System.out.println("\n【场景二】二次读取同一个 key=name（应命中缓存）...");
        System.out.println("  结果：" + service.get("name"));

        // ---- 场景三：写变体一（标准姿势）——更新数据库后删除缓存 ----
        // 演示特征：先落库、再删缓存（使失效：删掉后缓存里没这条了）；紧接着的读取必然未命中 →
        //          回源数据库拿到新值并回填，最终一致（短暂不一致后自动对齐最新值）
        System.out.println("\n【场景三】写变体一：更新 key=name 为「李四」→ 先落库、再删除缓存...");
        service.updateWithInvalidate("name", "李四");
        System.out.println("  更新后立即读取：" + service.get("name") + "（缓存已失效 → 回源数据库拿新值并回填）");

        // ---- 场景四：写变体二——更新数据库后同步改写缓存 ----
        // 演示特征：先落库、再直接改写缓存；更新后紧接着的读取直接命中缓存（不再回源）——
        //          对比变体一：变体二缓存始终是最新值（强一致），代价是多写一次缓存、并发更新有覆盖风险
        System.out.println("\n【场景四】写变体二：更新 key=name 为「王五」→ 先落库、再同步改写缓存...");
        service.updateWithRefresh("name", "王五");
        System.out.println("  更新后立即读取：" + service.get("name") + "（缓存已改写 → 直接命中缓存，不回源）");

        // ---- 场景五：命中统计 ----
        // 演示特征：命中率（命中次数/总读取次数）直观反映缓存“帮数据库挡了多少次查询”——
        //          4 次读取中 2 次命中（场景二、场景四），数据库只被查了 2 次
        System.out.println("\n【场景五】输出缓存命中统计...");
        service.printStats();

        System.out.println("\n==================================================");
        System.out.println("总结：旁路=应用自己编排缓存与数据库——读：先查缓存、未命中回源并回填；写：先落库、删缓存（标准）或改缓存（变体）");
    }
}
