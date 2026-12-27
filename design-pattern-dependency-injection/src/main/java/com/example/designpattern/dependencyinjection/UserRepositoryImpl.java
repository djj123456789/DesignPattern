package com.example.designpattern.dependencyinjection;

import java.util.HashMap;
import java.util.Map;

/**
 * 【依赖注入】（Dependency Injection，架构类）——存储层实现（依赖的具体实现）：内存 Map 模拟数据库
 * 角色：被依赖的具体实现（依赖注入模式中"依赖"的实现类，由调用方或容器创建后注入）。
 * 类结构：实现 UserRepository 接口，用 Map + 自增 id 模拟一张数据库表；
 *         构造时打印一句话，让"谁创建了我"在演示中一目了然。
 * 设计思路：把"对象创建"与"对象使用"分离——本类只关心存取逻辑，不关心谁使用自己；
 *         谁来创建它由外部决定：手动注入时是调用方 new，容器注入时是 MiniContainer 反射 new，
 *         这就是控制反转（IoC，创建权从业务类反转到调用方或容器）的直观体现。
 * 适用场景：Spring 中 @Repository 标注的 DAO/Repository 实现类即被容器创建并注入的对象。
 * 通俗理解：就像一名"仓库保管员"——他只管收货、发货（存取），谁派他上岗他不管；
 *         手动注入是老板直接点名派他，容器注入是人事系统（容器）统一调配。
 */
public class UserRepositoryImpl implements UserRepository {

    /** 模拟数据库表：id → 用户 */
    private final Map<Integer, User> storage = new HashMap<Integer, User>();

    /** 自增主键（模拟数据库的自增列） */
    private int nextId = 1;

    /**
     * 构造存储实现：打印一句话，证明"本对象确实被创建了"
     * 设计考量：在构造器里打印是为了让演示能看出对象的创建时机与创建者——
     *         手动注入时紧跟调用方的 new，容器注入时则出现在 MiniContainer 反射实例化之后，
     *         直观展示"创建权在谁手里"。
     */
    public UserRepositoryImpl() {
        System.out.println("    [存储层] UserRepositoryImpl 被实例化——创建我的人，就是掌握依赖创建权的人");
    }

    /**
     * 保存用户：分配自增 id 并存入内存 Map
     * @param user 待保存的用户实体
     */
    @Override
    public void save(User user) {
        int id = nextId++;
        storage.put(id, user);
        System.out.println("    [存储层] 保存 " + user + "，分配自增 id=" + id);
    }

    /**
     * 按 id 查询用户
     * @param id 用户 id
     * @return 命中的用户实体，未找到返回 null
     */
    @Override
    public User findById(int id) {
        return storage.get(id);
    }
}
