package com.example.designpattern.splitteraggregator;

import java.util.List;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——大订单消息：需要被拆分的"大消息"
 * 职责：承载一整笔订单（订单号 + 多条商品明细），是拆分器的输入；订单号是拆分后"拼回"的凭证。
 * 角色：大消息（OrderMessage）——模式的输入，先被拆分、最后被聚合还原。
 * 类结构：被 Splitter.split() 拆成多条 ItemMessage；本模块中由 SplitterAggregatorDemo
 *         构造一笔 3 道菜的订单演示完整链路。
 * 设计思路：大消息"多条明细"天然是并行处理的障碍（一条条顺序做太慢），拆开后每条明细
 *         可以独立并行处理，再由订单号（关联键：拆分后依然认亲的凭证）把结果拼回——
 *         与 MapReduce（大数据经典计算框架：map 把大任务拆小并行算，reduce 把结果合并）同思路。
 * 适用场景：批量订单、批量导入、文件分片处理等"大任务可拆小"的场景。
 *         对照：Spring Integration 的 Splitter 组件、MapReduce 的 map 阶段输入。
 * 通俗理解：大锅菜配餐的大订单——一桌人点了一桌菜（大消息），总厨先把订单撕成一张张
 *         菜品单（拆分），每张单上有订单号，菜做好后凭订单号归拢到同一桌（聚合）。
 */
public class OrderMessage {

    /** 订单号：拆分的"认亲凭证"，聚合时靠它把结果拼回同一笔订单 */
    private final String orderNo;
    /** 商品明细：大消息里捆绑在一起的多条内容（拆分的对象） */
    private final List<String> items;

    /**
     * 构造大订单消息
     *
     * @param orderNo 订单号
     * @param items   商品明细列表
     */
    public OrderMessage(String orderNo, List<String> items) {
        this.orderNo = orderNo;
        this.items = items;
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
     * 获取商品明细列表
     *
     * @return 商品明细列表
     */
    public List<String> getItems() {
        return items;
    }
}
