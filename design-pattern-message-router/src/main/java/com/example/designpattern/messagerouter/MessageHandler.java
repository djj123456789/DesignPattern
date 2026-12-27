package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——消息处理器（抽象契约）：所有目的地的统一处理入口
 * 职责：定义消息处理的统一契约 handle(Message)，路由器面向本接口分发，不关心具体目的地怎么干活。
 * 角色：消息处理器（MessageHandler）——路由的目的地抽象，路由器分发时只认这个接口。
 * 类结构：被 OrderHandler（订单处理）、PaymentHandler（支付处理）、DefaultHandler（默认通道）实现；
 *         被 MessageRouter 通过路由表持有并按消息类型调用。
 * 设计思路：把"目的地"抽象成统一接口，路由器与处理器解耦——新增一个目的地只需新增一个实现类
 *         并注册一条路由规则，路由器代码一行不改（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：任何"按类型分派到不同处理逻辑"的场景。对照：Spring Integration 的
 *         MessageHandler 接口（@ServiceActivator 注解的方法）、Spring MVC 的
 *         HandlerMethod 映射、Kafka 消费者的消息监听器，都是同一抽象思路。
 * 通俗理解：快递各城市格口的标准开口——不管哪个城市的格口，开口规格统一，
 *         分拣机（路由器）只按面单把包裹推给对应格口，不关心格口后面是卡车还是传送带。
 */
public interface MessageHandler {

    /**
     * 处理一条消息
     *
     * @param message 待处理的消息
     */
    void handle(Message message);
}
