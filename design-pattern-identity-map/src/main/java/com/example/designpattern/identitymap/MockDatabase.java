package com.example.designpattern.identitymap;

import java.util.HashMap;
import java.util.Map;

/**
 * 【身份映射】（Identity Map，架构类）——模拟数据库：每次查询都打印 SQL 并"装载"出新对象
 * 角色：数据源（DataSource），身份映射模式中"昂贵的真实存储"。
 * 类结构：内存 Map 预置两条用户记录，findById 每次调用都打印"查询数据库"字样
 *         并统计查询次数，且每次都 new 一个新 User 返回（模拟从库中装载）；
 *         查询计数 getQueryCount 供演示证明"真实查库只发生了一次"。
 * 设计思路：让"查库"这个动作可观测——打印 SQL 让演示者肉眼看到查库次数，
 *         每次都 new 新对象则模拟数据库"每次装载都是新实例"的真实行为，
 *         从而凸显身份映射"少查库 + 保身份"两大价值。
 * 适用场景：对应真实数据库（MySQL 等）的 SELECT 查询。
 * 通俗理解：就像"慢吞吞的档案室"——每次调档（查库）都要打印调档单（打印 SQL），
 *         而且每次都重新复印一份档案（new 新对象），调档次数和复印张数都记得清清楚楚。
 */
public class MockDatabase {

    /** 模拟数据库表：主键 id → 用户记录 */
    private final Map<Integer, User> records = new HashMap<Integer, User>();

    /** 真实查库次数计数（演示用） */
    private int queryCount;

    /**
     * 构造模拟数据库：预置两条用户记录（id=1 张三、id=2 李四）
     */
    public MockDatabase() {
        records.put(1, new User(1, "张三", 25));
        records.put(2, new User(2, "李四", 30));
    }

    /**
     * 按主键查询：打印 SQL、查询计数 +1，并"装载"出一个新对象返回
     * @param id 主键
     * @return 新装载出的实体（每次调用都是新对象），未找到返回 null
     */
    public User findById(int id) {
        queryCount++;
        System.out.println("  【真实查库】第 " + queryCount + " 次 SQL：SELECT * FROM user WHERE id = " + id);
        User stored = records.get(id);
        if (stored == null) {
            return null;
        }
        // 模拟"从库中装载"：数据库每次返回的都是重新构造的新实例（身份与旧实例不同）
        return new User(stored.getId(), stored.getName(), stored.getAge());
    }

    /**
     * 读取真实查库总次数（演示用）
     * @return 已发生的真实查库次数
     */
    public int getQueryCount() {
        return queryCount;
    }
}
