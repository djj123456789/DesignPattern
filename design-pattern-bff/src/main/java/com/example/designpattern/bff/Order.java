package com.example.designpattern.bff;

/**
 * 【BFF 模式】(Backend for Frontend，云原生架构类)——订单数据模型：通用后端返回的订单信息
 * <p>
 * 角色：数据模型（被 BFF 聚合裁剪的"原材料"，本身不是 BFF 模式的主角）。
 * 类结构：Order 持有订单号/用户 id/商品名/金额/下单时间五个字段，只提供 getter（只读），
 *         由通用后端 OrderService 创建并返回；MobileBff 只取"最近一单"里的商品名与金额，
 *         WebBff 则把全部订单原样聚合进响应。
 * 设计思路：同一份订单数据，不同前端用法不同——手机端首页只要"最近一单"一句提醒，
 *         网页端订单列表要全部订单。这些取舍由 BFF 完成，通用后端订单服务零定制。
 * 适用场景：真实项目中订单中心等通用微服务返回的订单实体（如电商订单服务返回的订单 DTO）。
 * 通俗理解：订单数据就像后厨记的流水账——每一单都记得清清楚楚；
 *         手机端取餐台（MobileBff）只从账本里抄"最近一单"两行给顾客看，
 *         网页端取餐台（WebBff）把整本账本都端上来，抄多抄少全由取餐台说了算。
 */
public class Order {

    /** 订单号（唯一标识） */
    private final long orderId;

    /** 下单用户 id */
    private final long userId;

    /** 商品名 */
    private final String productName;

    /** 金额（元） */
    private final double price;

    /** 下单时间 */
    private final String createdTime;

    /**
     * 构造一个订单（全部字段一次给齐，创建后不可修改）
     * @param orderId     订单号
     * @param userId      下单用户 id
     * @param productName 商品名
     * @param price       金额（元）
     * @param createdTime 下单时间
     */
    public Order(long orderId, long userId, String productName, double price, String createdTime) {
        this.orderId = orderId;
        this.userId = userId;
        this.productName = productName;
        this.price = price;
        this.createdTime = createdTime;
    }

    /**
     * 获取订单号
     * @return 订单号
     */
    public long getOrderId() {
        return orderId;
    }

    /**
     * 获取下单用户 id
     * @return 下单用户 id
     */
    public long getUserId() {
        return userId;
    }

    /**
     * 获取商品名
     * @return 商品名
     */
    public String getProductName() {
        return productName;
    }

    /**
     * 获取金额（元）
     * @return 金额（元）
     */
    public double getPrice() {
        return price;
    }

    /**
     * 获取下单时间
     * @return 下单时间
     */
    public String getCreatedTime() {
        return createdTime;
    }
}
