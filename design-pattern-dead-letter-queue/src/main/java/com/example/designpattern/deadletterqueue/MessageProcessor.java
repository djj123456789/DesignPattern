package com.example.designpattern.deadletterqueue;

/**
 * 【死信队列模式】(Dead Letter Queue，EIP 企业集成模式)——消息处理器：处理消息，内容含"错误"即失败
 * 职责：process() 正常处理消息（打印投递成功）；模拟规则：内容包含"错误"字样的消息
 *      处理失败并抛出异常（相当于"地址不存在""信封破损"等投递失败原因）。
 * 角色：消息处理器（MessageProcessor）——模式中"干活的人"，失败由它抛出来。
 * 类结构：被 MessageBroker 调用，异常被 MessageBroker 捕获后转投死信队列；
 *         本模块中用"内容含【错误】即抛异常"的简单规则模拟真实投递失败。
 * 设计思路：处理器只负责干活与抛失败（不自己处理失败），"失败怎么办"交给中转方与死信队列——
 *         职责单一，处理器无需知道死信队列的存在。
 * 适用场景：任何可能失败的消费逻辑（下游接口超时、数据校验不通过、业务规则拒绝）。
 *         对照：Spring Cloud Stream 中 @StreamListener 消费方法抛异常、RabbitMQ 消费者
 *         basic.nack（拒绝确认：告诉中间件这条消息没处理成功）拒绝消息，
 *         都是"处理器抛失败"的现实版本。
 * 通俗理解：邮递员——正常投递到户；遇到"查无此人"（内容含错误）的信，投不下去就退件，
 *         至于退件去哪，不归他管。
 */
public class MessageProcessor {

    /**
     * 处理消息：内容含"错误"即模拟失败抛异常
     * 职责：处理器的唯一动作——要么成功（打印），要么失败（抛异常），失败处理不归它管。
     *
     * @param message 待处理的消息
     * @throws RuntimeException 消息内容包含"错误"时，模拟处理失败
     */
    public void process(Message message) {
        if (message.getContent().contains("错误")) {
            throw new RuntimeException("投递失败: 内容异常, 无法处理 [" + message.getContent() + "]");
        }
        System.out.println("    [处理器] 成功处理消息: " + message.getContent());
    }
}
