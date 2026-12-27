package com.example.designpattern.identitymap;

/**
 * 【身份映射】（Identity Map，架构类）——查找器：先查身份映射，未命中才查库并回填
 * 角色：查找器（Finder），身份映射模式中"带缓存的查询入口"。
 * 类结构：持有 UserIdentityMap（缓存）与 MockDatabase（真实数据源）两个依赖，
 *         提供 findById(id) 完成"查缓存 → 未命中查库 → 回填缓存"三步；
 *         被 IdentityMapDemo 调用演示"同一 id 查两次只查一次库"。
 * 设计思路：身份映射模式的价值就体现在这"三步"里——
 *         第二步"查库"是昂贵的（数据库 I/O、网络往返），第三步"回填"让昂贵的操作只发生一次；
 *         第一步"查缓存"把重复请求挡在内存里，同时保证返回的永远是同一个实例（身份一致）。
 * 适用场景：Hibernate 中 session.get() 的行为即如此——先查一级缓存，
 *         命中直接返回同一实例，未命中才发 SQL 并把结果放入一级缓存。
 * 通俗理解：就像"前台接待员的访客登记"——来了访客先翻登记本（查缓存），
 *         本上有（命中）直接指路，不用再打电话到公司内部核实（查库）；
 *         本上没有才打电话核实，核实完马上记到本上（回填），下次再来就不用再打电话了。
 */
public class UserFinder {

    /** 身份映射缓存：查库成功即回填 */
    private final UserIdentityMap identityMap = new UserIdentityMap();

    /** 真实数据源：模拟数据库 */
    private final MockDatabase database;

    /**
     * 构造查找器：绑定一个模拟数据库
     * @param database 真实数据源（模拟数据库）
     */
    public UserFinder(MockDatabase database) {
        this.database = database;
    }

    /**
     * 按主键查找实体：先查身份映射（缓存），未命中才查数据库并回填缓存
     * @param id 实体主键
     * @return 命中的实体实例（同一 id 多次查询返回同一个对象引用），未找到返回 null
     */
    public User findById(int id) {
        // 第一步：查身份映射——命中直接返回缓存实例（对象身份与首次加载时一致）
        User cached = identityMap.getById(id);
        if (cached != null) {
            System.out.println("  身份映射命中 id=" + id + "：直接返回缓存实例，不查数据库");
            return cached;
        }
        // 第二步：未命中，才真正查数据库
        User fromDb = database.findById(id);
        if (fromDb != null) {
            // 第三步：查库结果回填身份映射，下次再查直接命中
            identityMap.put(fromDb);
            System.out.println("  身份映射未命中：查库后回填 id=" + id + "（下次再查将直接命中）");
        }
        return fromDb;
    }

    /**
     * 读取内部身份映射（演示中用于观察缓存内容）
     * @return 身份映射缓存
     */
    public UserIdentityMap getIdentityMap() {
        return identityMap;
    }
}
