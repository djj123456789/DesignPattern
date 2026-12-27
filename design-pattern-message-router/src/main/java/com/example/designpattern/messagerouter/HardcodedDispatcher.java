package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——变体对比：硬编码分发器（反例），用 if-else 链分发消息
 * 职责：演示"没有路由器"时用 if-else 写死分发逻辑的坏处——每新增一类消息都要改本类的
 *      dispatch() 源码，分发规则散落在分支里，无法运行时动态增删。
 * 角色：反例写法——不是模式角色，是拿来与 MessageRouter（路由表方案）对比的"反面教材"。
 * 类结构：持有 OrderHandler 与 PaymentHandler 两个处理器，dispatch() 里 if-else 逐个判类型；
 *         未知类型只能就地打印"无人认领"（没有默认通道的兜底设计）。
 * 设计思路：故意把路由规则写成"代码"（if-else 分支）而不是"数据"（Map 路由表），用来反衬
 *         MessageRouter 的两个优点：规则可运行时注册（数据驱动）、发送方与目的地彻底解耦。
 * 适用场景：只用于对比演示，说明为什么消息类型一多 if-else 分发就会膨胀失控
 *         （每加一类消息就要动一次分发代码，违反开闭原则：对扩展开放、对修改关闭）。
 * 通俗理解：没有分拣机的老式邮局——分拣员（if-else 分支）拿着包裹挨个对照背得滚瓜烂熟的
 *         投递口诀分发；新开一个城市，分拣员就得重新背一遍口诀（改代码）。
 */
public class HardcodedDispatcher {

    /** 硬编码的订单处理器 */
    private final OrderHandler orderHandler = new OrderHandler();
    /** 硬编码的支付处理器 */
    private final PaymentHandler paymentHandler = new PaymentHandler();

    /**
     * 硬编码分发：if-else 逐个判类型（反例演示）
     * 职责：演示"规则是代码不是数据"的坏处——新增类型必须改本方法源码。
     *
     * @param message 待分发的消息
     */
    public void dispatch(Message message) {
        if ("ORDER".equals(message.getType())) {
            System.out.println("    [硬编码分发器] 看类型是 ORDER, 走订单分支...");
            orderHandler.handle(message);
        } else if ("PAYMENT".equals(message.getType())) {
            System.out.println("    [硬编码分发器] 看类型是 PAYMENT, 走支付分支...");
            paymentHandler.handle(message);
        } else {
            System.out.println("    [硬编码分发器] 不认识类型[" + message.getType() + "], 就地丢弃(没有默认通道)...");
        }
    }
}
