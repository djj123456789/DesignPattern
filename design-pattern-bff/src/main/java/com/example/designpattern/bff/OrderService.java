package com.example.designpattern.bff;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——通用后端订单服务：只提供一份全量订单列表，不感知任何前端
 * <p>
 * 角色：通用后端服务（Downstream Service）——被各个 BFF 复用的通用能力提供方。
 * 类结构：OrderService 内部用内存字典（Map）模拟订单数据库，构造时为用户 1001 预置三条订单；
 *         getOrdersByUserId 按用户 id 返回该用户全部订单，MobileBff 只取最近一单，
 *         WebBff 把全部订单聚合进响应。
 * 设计思路：订单服务返回"全部订单"是通用后端最自然的做法——它不知道手机端首页只要一行
 *         "最近买了什么"、网页端却要完整订单列表；这个"多退少补"的裁剪聚合工作由 BFF 承担。
 * 适用场景：真实项目中对应电商订单中心微服务、Spring Cloud 体系中的订单基础服务。
 * 通俗理解：本类就是后厨的流水账本——每一单都完整记录；取餐台（BFF）想抄哪几行、
 *         抄多抄少，账本一律配合，但账本自己绝不会为某个取餐台单独开一页。
 */
public class OrderService {

    /** 内存字典：模拟订单数据库（key 为用户 id，value 为该用户的全部订单） */
    private final Map<Long, List<Order>> ordersByUser = new HashMap<Long, List<Order>>();

    /**
     * 构造订单服务并预置演示数据（模拟数据库里用户 1001 已有的三条订单）
     */
    public OrderService() {
        List<Order> ordersOf1001 = new ArrayList<Order>();
        ordersOf1001.add(new Order(9001L, 1001L, "Java 编程思想(书)", 108.0, "2023-01-05 10:20"));
        ordersOf1001.add(new Order(9002L, 1001L, "机械键盘", 399.0, "2023-03-18 15:40"));
        ordersOf1001.add(new Order(9003L, 1001L, "无线鼠标", 129.0, "2023-06-02 09:05"));
        ordersByUser.put(1001L, ordersOf1001);
    }

    /**
     * 按用户 id 查询全部订单（通用后端不做任何前端定制，永远返回完整列表）
     * @param userId 用户 id
     * @return 该用户的全部订单列表；查不到时返回空列表
     */
    public List<Order> getOrdersByUserId(long userId) {
        List<Order> orders = ordersByUser.get(userId);
        if (orders == null) {
            return new ArrayList<Order>();
        }
        return orders;
    }
}
