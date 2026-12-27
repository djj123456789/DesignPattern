package com.example.designpattern.bff;

import java.util.List;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——网页端专属后端：为网页端聚合出全量响应
 * <p>
 * 角色：BFF（Backend for Frontend）——网页端专属取餐台，BFF 模式的主角之一。
 * 类结构：WebBff 与 MobileBff 一样持有 UserService 与 OrderService 两个通用后端服务引用，
 *         webProfile 聚合（拼装）用户全量字段与全部订单，输出一份完整响应。
 * 设计思路：网页端屏幕大、带宽宽，订单页需要"用户全量信息 + 全部订单"；
 *         与 MobileBff 形成鲜明对比——同一套通用后端，两个 BFF 各自按前端需求
 *         裁剪聚合出完全不同的响应，而通用后端从头到尾一行代码都不用改。
 * 适用场景：电商网页版（PC 端）的专属后端、管理后台的专属后端；
 *         这正是"每个前端一个专属后端"（one BFF per frontend）的典型落地。
 * 通俗理解：本类就是自助餐定制区的"网页端取餐台"——网页端顾客食量大、要的品种多，
 *         取餐台把全家桶（用户全量 + 全部订单）原原本本摆盘端上；
 *         同一个后厨，手机端取餐台只端两样、网页端取餐台端整桶，后厨毫不知情。
 */
public class WebBff {

    /** 通用后端用户服务（BFF 依赖的下游服务） */
    private final UserService userService;

    /** 通用后端订单服务（BFF 依赖的下游服务） */
    private final OrderService orderService;

    /**
     * 构造网页端 BFF（把通用后端服务注入进来）
     * @param userService  通用后端用户服务
     * @param orderService 通用后端订单服务
     */
    public WebBff(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    /**
     * 为网页端生成"用户中心"全量响应：用户全量字段 + 全部订单
     * <p>
     * 职责分两步：先聚合——连续调用用户服务与订单服务把结果拼装成一份响应；
     * 本 BFF 不做裁剪——网页端要的字段多，全部保留。
     * @param userId 用户 id
     * @return 全量聚合响应字符串（模拟 JSON 报文，含用户全字段与全部订单）
     */
    public String webProfile(long userId) {
        // 1. 聚合：调用两个通用后端服务拿数据
        User user = userService.getUserById(userId);
        List<Order> orders = orderService.getOrdersByUserId(userId);

        // 2. 网页端字段全要：用户全量字段 + 全部订单原样聚合
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"id\":").append(user.getId()).append(",");
        json.append("\"nickname\":\"").append(user.getNickname()).append("\",");
        json.append("\"email\":\"").append(user.getEmail()).append("\",");
        json.append("\"phone\":\"").append(user.getPhone()).append("\",");
        json.append("\"address\":\"").append(user.getAddress()).append("\",");
        json.append("\"registerTime\":\"").append(user.getRegisterTime()).append("\",");
        json.append("\"orders\":[");
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            json.append("{");
            json.append("\"orderId\":").append(order.getOrderId()).append(",");
            json.append("\"productName\":\"").append(order.getProductName()).append("\",");
            json.append("\"price\":").append(order.getPrice()).append(",");
            json.append("\"createdTime\":\"").append(order.getCreatedTime()).append("\"");
            json.append("}");
            if (i < orders.size() - 1) {
                json.append(",");
            }
        }
        json.append("]");
        json.append("}");
        return json.toString();
    }
}
