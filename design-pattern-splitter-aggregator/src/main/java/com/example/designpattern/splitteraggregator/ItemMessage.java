package com.example.designpattern.splitteraggregator;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——小消息：从大订单拆出的一条商品明细
 * 职责：承载单个商品的加工任务（订单号 + 商品序号 + 商品名），是处理器的最小处理单元。
 * 角色：小消息（ItemMessage）——拆分器的输出、处理器的输入、聚合器的聚合依据。
 * 类结构：被 Splitter 从 OrderMessage 拆出，被 ItemProcessor 逐条处理，处理结果连同
 *         orderNo + index 交给 Aggregator 按订单号归拢。
 * 设计思路：index（商品序号）保证聚合器能辨认"到齐没有、缺哪条"——拆分时给每条小消息
 *         打上序号，聚合时才不会多算漏算（与现实分布式系统中消息幂等、去重同一思路）。
 * 适用场景：批量任务的最小执行单元。对照：MapReduce 的 map 任务分片、
 *         Spring Integration 拆分后的 Message 片段。
 * 通俗理解：大锅菜配餐中撕出来的单张菜品单——每张单上都写着"哪一桌、第几道、什么菜"，
 *         档口师傅只认这张小单，做完凭单上的桌号归位。
 */
public class ItemMessage {

    /** 订单号：跟大订单同源，聚合时凭它认亲 */
    private final String orderNo;
    /** 商品序号：该明细在大订单里的第几道，聚合时凭它辨认"到齐没有、缺哪条" */
    private final int index;
    /** 商品名：加工的具体内容 */
    private final String item;

    /**
     * 构造小消息
     *
     * @param orderNo 订单号
     * @param index   商品序号（从 0 开始）
     * @param item    商品名
     */
    public ItemMessage(String orderNo, int index, String item) {
        this.orderNo = orderNo;
        this.index = index;
        this.item = item;
    }

    /**
     * 获取订单号
     *
     * @return 订单号
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 获取商品序号
     *
     * @return 商品序号（从 0 开始）
     */
    public int getIndex() {
        return index;
    }

    /**
     * 获取商品名
     *
     * @return 商品名
     */
    public String getItem() {
        return item;
    }
}
