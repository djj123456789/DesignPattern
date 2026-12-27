package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——订单处理器：处理订单类消息的目的地
 * 职责：handle() 处理订单类消息（打印订单处理动作），只认订单语义，不关心消息是怎么被分到这里的。
 * 角色：目的地处理器（MessageHandler 的具体实现）——"订单城市格口"。
 * 类结构：实现 MessageHandler 接口，被 MessageRouter 经路由表在类型为 ORDER 时调用；
 *         与支付处理器互不感知。
 * 设计思路：订单的处理细节封闭在本类内（现实里这里是调订单系统落库、发短信等动作），
 *         路由器与发送方都不需要知道细节——目的地各自独立演化。
 * 适用场景：按消息类型分派的业务处理。对照：Spring Integration 中 @ServiceActivator
 *         标注的订单处理 Bean、Kafka 订单 topic 的消费者。
 * 通俗理解：快递分拣线上"订单城"格口——订单包裹滑进来，格口后的订单组只按订单规矩处理，
 *         包裹怎么滑进来的他们不管。
 */
public class OrderHandler implements MessageHandler {

    /**
     * 处理订单消息
     *
     * @param message 订单类型的消息
     */
    @Override
    public void handle(Message message) {
        System.out.println("    [订单处理器] 处理订单: " + message.getContent() + " → 订单系统落库、安排出票");
    }
}
