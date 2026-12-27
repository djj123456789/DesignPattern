package com.example.designpattern.identitymap;

import java.util.HashMap;
import java.util.Map;

/**
 * 【身份映射】（Identity Map，架构类）——身份映射表：按主键缓存已加载的实体实例
 * 角色：身份映射（IdentityMap），身份映射模式的核心角色。
 * 类结构：内部一个 Map<Integer, User>（主键 → 实体实例），
 *         提供 getById（命中返回缓存实例、未命中返回 null）与 put（回填）两个操作；
 *         被 UserFinder 持有，每次查库成功后回填。
 * 设计思路：用"主键 → 对象引用"的映射保证同一会话内"同一个 id 永远对应同一个对象"——
 *         业务代码第一次查库拿到实例 A，第二次再查还是实例 A（同一内存地址），
 *         对 A 的任何修改对其他持有 A 的代码立即可见，避免"分身"带来的不一致。
 * 适用场景：Hibernate 一级缓存（Session 级）内部即维护这样一张身份映射表；
 *         JPA 的持久化上下文（Persistence Context，管理实体生命周期的缓存容器）同理。
 * 通俗理解：就像"同声传译的备忘录"——刚翻译过的话（查过的实体）记在本子上，
 *         同样的话再来一遍直接念备忘录（返回缓存实例），不用再费劲听一遍（查库）。
 */
public class UserIdentityMap {

    /** 缓存表：主键 id → 已加载的实体实例 */
    private final Map<Integer, User> cache = new HashMap<Integer, User>();

    /**
     * 按主键查缓存：命中返回缓存中的实例（注意返回的是"同一个对象引用"），未命中返回 null
     * @param id 实体主键
     * @return 命中的缓存实例，未命中返回 null
     */
    public User getById(int id) {
        return cache.get(id);
    }

    /**
     * 把实体回填进缓存（通常发生在从数据库加载之后）
     * @param user 刚从数据库加载的实体
     */
    public void put(User user) {
        cache.put(user.getId(), user);
    }

    /**
     * 读取当前缓存条目数（演示中用于观察缓存增长）
     * @return 缓存条目数
     */
    public int size() {
        return cache.size();
    }
}
