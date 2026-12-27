package com.example.designpattern.cacheaside;

import java.util.HashMap;
import java.util.Map;

/**
 * 【缓存旁路模式】（Cache-Aside，架构类）——模拟数据库：慢速的“权威数据源”，每次读写都打印执行日志
 * 意图：应用自己负责缓存读写，读时先查缓存未命中回源数据库并回填；本类是回源的“最终真相”。
 * 角色：数据库（Database）——数据的“最终真相”，所有缓存数据最初都来自它。
 * 类结构：内部 Map 预置两条初始数据；query(key) 打印“查询数据库”并返回数据，update(key, value)
 *         打印“更新数据库”并写入；被 CacheAsideService 调用——每次被调用都代表“真实落到了数据库”，
 *         是否回源一眼可见。
 * 设计思路：演示的关键是“一眼看出到底有没有查库”——因此每个方法都打印明显日志；
 *         真实项目中的数据库（MySQL/Oracle）就是本类的工业实现：慢、权威、读写有开销。
 * 适用场景：模拟任何慢速权威数据源；真实项目中对应 MySQL 等关系数据库。
 * Spring 对照：Spring Boot + MyBatis/JPA 访问的 MySQL 就站在本类的位置；
 *             Redis+MySQL 标准搭配里 MySQL 是“源”，Redis 是“旁路快照”。
 * 通俗理解：查单词用的大词典——权威、但翻起来慢；小词典（缓存）上有的词，就不用翻它了。
 */
public class MockDatabase {

    /** 数据库存储：预置两条初始数据（相当于数据库里已有的表数据） */
    private final Map<String, String> data = new HashMap<String, String>();

    /**
     * 构造模拟数据库并预置初始数据
     */
    public MockDatabase() {
        data.put("name", "张三"); // 模拟 users 表里的 name 字段
        data.put("stock", "100"); // 模拟 products 表里的 stock 字段
    }

    /**
     * 查询数据库（慢操作：每次调用都打印日志，证明“真的回源了”）
     * @param key 键（如 "name"）
     * @return 数据库中的值；没有该键时返回 null
     */
    public String query(String key) {
        System.out.println("    [数据库] 查询数据库：SELECT * FROM t WHERE key = '" + key + "'（慢操作，模拟耗时约 100ms）");
        return data.get(key);
    }

    /**
     * 更新数据库（写操作：数据库永远是权威，更新必须先落库）
     * @param key   键
     * @param value 新值
     */
    public void update(String key, String value) {
        System.out.println("    [数据库] 更新数据库：UPDATE t SET value = '" + value + "' WHERE key = '" + key + "'");
        data.put(key, value);
    }
}
