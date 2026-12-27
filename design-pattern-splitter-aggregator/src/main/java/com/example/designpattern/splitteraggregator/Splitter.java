package com.example.designpattern.splitteraggregator;

import java.util.ArrayList;
import java.util.List;

/**
 * 【拆分聚合模式】(Splitter-Aggregator，EIP 企业集成模式)——拆分器：把大消息拆成多条小消息
 * 职责：split() 把一笔大订单按商品明细逐条拆成 ItemMessage 列表，供后续并行处理。
 * 角色：拆分器（Splitter）——模式第一环：只负责"拆"，不负责"做"也不负责"拼"。
 * 类结构：被 SplitterAggregatorDemo 调用 split() 得到 3 条小消息；自身无状态，可安全复用。
 * 设计思路：拆分规则简单透明（每条明细一条小消息，带订单号与序号），把"并行化"的机会
 *         释放出来——拆得越细，后续可并行的度越高；订单号与序号保证了拆完还能拼回。
 * 适用场景：批量订单处理、大文件分片、日志按行拆分等。对照：Spring Integration 的
 *         &lt;splitter&gt; 组件、MapReduce 框架把大输入切分成 map 任务分片。
 * 通俗理解：大锅菜配餐里的"撕单师傅"——接到一桌的大订单，麻利地撕成一张张菜品单
 *         （每张都写着桌号和菜名），发给各个档口，撕完就没事了。
 */
public class Splitter {

    /**
     * 拆分大订单：每条商品明细拆成一条带序号的小消息
     * 职责：拆分器唯一的动作——把"大"变"小"，为并行处理创造条件。
     *
     * @param order 待拆分的大订单消息
     * @return 拆出的小消息列表（元素个数 = 商品明细条数）
     */
    public List<ItemMessage> split(OrderMessage order) {
        List<ItemMessage> itemMessages = new ArrayList<ItemMessage>();
        List<String> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            // 每条明细一条小消息：带上订单号（认亲凭证）与序号 i（辨认到齐与否）
            itemMessages.add(new ItemMessage(order.getOrderNo(), i, items.get(i)));
        }
        System.out.println("    [拆分器] 订单" + order.getOrderNo() + " 拆成 " + itemMessages.size() + " 张小单");
        return itemMessages;
    }
}
