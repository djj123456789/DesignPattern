package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——支付处理器：处理支付类消息的目的地
 * 职责：handle() 处理支付类消息（打印支付处理动作），只认支付语义，不关心消息是怎么被分到这里的。
 * 角色：目的地处理器（MessageHandler 的具体实现）——"支付城市格口"。
 * 类结构：实现 MessageHandler 接口，被 MessageRouter 经路由表在类型为 PAYMENT 时调用；
 *         与订单处理器互不感知。
 * 设计思路：支付的细节封闭在本类内（现实里这里是调支付网关扣款、记账等动作），
 *         与订单处理器平行存在——它们都是路由表里地位平等的目的地。
 * 适用场景：按消息类型分派的业务处理。对照：Spring Integration 中 @ServiceActivator
 *         标注的支付处理 Bean、Kafka 支付 topic 的消费者。
 * 通俗理解：快递分拣线上"支付城"格口——支付包裹滑进来，格口后的支付组只按支付规矩处理，
 *         包裹怎么滑进来的他们不管。
 */
public class PaymentHandler implements MessageHandler {

    /**
     * 处理支付消息
     *
     * @param message 支付类型的消息
     */
    @Override
    public void handle(Message message) {
        System.out.println("    [支付处理器] 处理支付: " + message.getContent() + " → 调支付网关扣款、记账");
    }
}
