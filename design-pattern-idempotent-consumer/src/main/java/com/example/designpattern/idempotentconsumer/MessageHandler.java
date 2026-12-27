package com.example.designpattern.idempotentconsumer;

/**
 * 【幂等消费模式】(Idempotent Consumer，工程架构类)——消息处理器：真正执行消息业务的单元
 * <p>
 * 角色：消息处理器（Message Handler）——幂等消费模式三大角色之一。
 * 类结构：MessageHandler 只有一个 handle 方法，收到消息执行真实业务（演示中以打印代替
 *         扣库存/发货等动作）；它不管消息是第几次到达，来一条办一条。
 * 设计思路：处理器只负责"办这件事"（处理），"这条事办没办过"（去重）交给幂等消费者把关——
 *         职责单一：处理器若自己既办事又记重，逻辑会搅在一起且难以复用。
 * 适用场景：真实项目中处理订单消息、支付回调、库存扣减等业务逻辑的组件。
 * 通俗理解：本类就是小区物业办事窗口——短信（消息）拿来了就办事（处理），
 *         办没办过由门卫登记簿（幂等消费者的去重集合）把关，窗口本身只管办事。
 */
public class MessageHandler {

    /**
     * 处理消息：执行真实业务（演示中以打印代替真实动作）
     * @param message 待处理的消息
     */
    public void handle(Message message) {
        System.out.println("【业务处理】处理消息 " + message.getMessageId() + "：" + message.getContent()
                + " -> 执行真实业务（如：扣减库存、发货、记账）");
    }
}
