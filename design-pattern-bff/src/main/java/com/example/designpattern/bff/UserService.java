package com.example.designpattern.bff;

import java.util.HashMap;
import java.util.Map;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——通用后端用户服务：只提供一份全量用户数据，不感知任何前端
 * <p>
 * 角色：通用后端服务（Downstream Service）——被各个 BFF 复用的通用能力提供方。
 * 类结构：UserService 内部用一个内存字典（Map）模拟用户数据库，构造时预置两条用户数据；
 *         getUserById 按 id 返回全量 User 对象，MobileBff 与 WebBff 都调用它。
 * 设计思路：通用后端是"做一份菜给所有人"的角色——它不判断调用方是手机还是网页，
 *         永远返回同一份全量数据；前端之间的差异（谁要哪些字段）与它无关，
 *         这正是 BFF 模式想保住的设计：前端差异不进通用后端。
 * 适用场景：真实项目中对应淘宝/京东用户中心微服务、Spring Cloud 体系中的用户基础服务。
 * 通俗理解：本类就是自助餐后厨——不管哪个取餐台来端菜，端出的都是同一份全家桶；
 *         后厨不需要知道手机端顾客不吃薯条、网页端顾客饭量大，那是取餐台（BFF）的事。
 */
public class UserService {

    /** 内存字典：模拟用户数据库（key 为用户 id，value 为全量用户数据） */
    private final Map<Long, User> users = new HashMap<Long, User>();

    /**
     * 构造用户服务并预置演示数据（模拟数据库里已有的两条用户记录）
     */
    public UserService() {
        users.put(1001L, new User(1001L, "张三丰", "zhangsanfeng@example.com", "138-0013-8000",
                "上海市浦东新区张江路 100 号", "2021-03-15"));
        users.put(1002L, new User(1002L, "李四", "lisi@example.com", "139-2222-3333",
                "北京市海淀区中关村大街 1 号", "2022-08-01"));
    }

    /**
     * 按 id 查询用户：永远返回全量字段（通用后端不做任何前端定制）
     * @param userId 用户 id
     * @return 全量用户数据；查不到时返回 null
     */
    public User getUserById(long userId) {
        return users.get(userId);
    }
}
