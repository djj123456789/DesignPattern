package com.example.designpattern.cacheaside;

import java.util.HashMap;
import java.util.Map;

/**
 * 【缓存旁路模式】（Cache-Aside，架构类）——内存缓存：存“常用数据”的快速存取容器，访问速度远快于数据库
 * 意图：读多写少的热点数据放进内存缓存，应用先查缓存、未命中再回源数据库并回填，
 *      减少数据库压力、提升响应速度。
 * 角色：缓存（Cache）——“手头的小词典”。
 * 类结构：内部 Map&lt;String, String&gt; 存储键值对；提供 get/put/remove/containsKey/size 五个基础操作；
 *         被 CacheAsideService 读写——缓存自己不管“数据从哪来、什么时候该失效”，只负责存取（单一职责：一个类只干一件事）。
 * 设计思路：内存访问（纳秒~微秒级）比数据库访问（毫秒级，还受网络/磁盘影响）快几个数量级，
 *         用 Map 模拟真实缓存中间件的语义：真实项目用 Redis/Memcached（独立部署的内存存储服务）替代本 Map，
 *         但“键值存取 + 过期失效”的核心语义完全一致。
 * 适用场景：缓存热点查询结果（用户资料、字典数据、商品详情）等读多写少的数据。
 * Spring 对照：Spring Cache（@Cacheable/@CacheEvict 注解）背后对接的 Redis/Caffeine 就是本类的工业实现。
 * 通俗理解：查单词时手头的小词典——翻它（查缓存）比翻大词典（查数据库）快得多；
 *         小词典上没有的词，才去翻大词典，查到后把词抄到小词典上（回填）。
 */
public class Cache {

    /** 缓存存储：键值对（键 → 值），内存中的 Map 就是最朴素的缓存 */
    private final Map<String, String> store = new HashMap<String, String>();

    /**
     * 从缓存读取
     * @param key 键
     * @return 缓存中的值；没有该键时返回 null（表示“缓存未命中”，需要回源数据库）
     */
    public String get(String key) {
        return store.get(key);
    }

    /**
     * 写入缓存（回填：把数据库查到的结果放进缓存，供下次直接读取）
     * @param key   键
     * @param value 值
     */
    public void put(String key, String value) {
        store.put(key, value);
    }

    /**
     * 从缓存删除（使缓存失效：删掉后下次读取必然“未命中”，只能回源数据库拿最新值）
     * @param key 键
     */
    public void remove(String key) {
        store.remove(key);
    }

    /**
     * 判断缓存中是否存在该键
     * @param key 键
     * @return true 表示缓存命中（缓存里有该键）
     */
    public boolean containsKey(String key) {
        return store.containsKey(key);
    }

    /**
     * 缓存当前条目数
     * @return 缓存中键值对的数量
     */
    public int size() {
        return store.size();
    }
}
