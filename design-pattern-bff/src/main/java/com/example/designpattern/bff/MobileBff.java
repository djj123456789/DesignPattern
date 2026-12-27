package com.example.designpattern.bff;

import java.util.List;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——移动端专属后端：为手机端聚合裁剪出精简响应
 * <p>
 * 角色：BFF（Backend for Frontend）——手机端专属取餐台，BFF 模式的主角之一。
 * 类结构：MobileBff 持有 UserService 与 OrderService 两个通用后端服务的引用（依赖注入），
 *         mobileProfile 一次调用内部先后访问两个后端服务，聚合（拼装）后裁剪（挑字段）
 *         出"昵称 + 最近一单"的精简响应，手写 JSON 字符串模拟真实 HTTP 响应报文。
 * 设计思路：手机屏幕小、流量贵，只需要用户昵称和最近一单两个信息；
 *         若直连通用后端会收到 6 个用户字段 + 3 条订单（大量冗余）。本类把"两次后端查询、
 *         多字段裁剪"封装成手机端一次调用，响应又小又正好够用——
 *         聚合（aggregation，把多个后端调用的结果拼成一个响应）与裁剪（trim，只挑需要的字段）
 *         正是 BFF 的两大核心动作。
 * 适用场景：淘宝 App 的移动端网关、Netflix 等公司按设备划分的专属后端；与 GraphQL 思路相近
 *         （GraphQL 让前端按需声明字段，BFF 则是服务端替前端写死字段取舍）。
 * 通俗理解：本类就是自助餐定制区的"手机端取餐台"——顾客（手机 App）来了，取餐台自己去后厨
 *         端全家桶（调 UserService/OrderService），但只挑出鸡腿和可乐（昵称 + 最近一单）
 *         摆盘端给顾客，薯条汉堡原样退回后厨，顾客不用自己动手挑。
 */
public class MobileBff {

    /** 通用后端用户服务（BFF 依赖的下游服务） */
    private final UserService userService;

    /** 通用后端订单服务（BFF 依赖的下游服务） */
    private final OrderService orderService;

    /**
     * 构造移动端 BFF（把通用后端服务注入进来）
     * @param userService  通用后端用户服务
     * @param orderService 通用后端订单服务
     */
    public MobileBff(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    /**
     * 为手机端生成"我的主页"精简响应：只取昵称 + 最近一单（商品名、金额）
     * <p>
     * 职责分两步：先聚合——内部连续调用用户服务与订单服务，把两次查询结果拼装成一份；
     * 再裁剪——只挑手机端需要的字段，其余一律丢弃，响应体积大幅缩小。
     * @param userId 用户 id
     * @return 精简响应字符串（模拟 JSON 报文，只含昵称与最近一单）
     */
    public String mobileProfile(long userId) {
        // 1. 聚合：调用两个通用后端服务拿数据
        User user = userService.getUserById(userId);
        List<Order> orders = orderService.getOrdersByUserId(userId);

        // 2. 裁剪：只取手机端需要的字段——昵称 + 最近一单（列表最后一条即时间上最新）
        Order latestOrder = orders.get(orders.size() - 1);
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"nickname\":\"").append(user.getNickname()).append("\",");
        json.append("\"latestOrder\":{");
        json.append("\"productName\":\"").append(latestOrder.getProductName()).append("\",");
        json.append("\"price\":").append(latestOrder.getPrice());
        json.append("}");
        json.append("}");
        return json.toString();
    }
}
