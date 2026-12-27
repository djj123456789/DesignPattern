package com.example.designpattern.deadletterqueue;

import java.util.ArrayList;
import java.util.List;

/**
 * 【死信队列模式】(Dead Letter Queue，EIP 企业集成模式)——消息中转：成功进正常队列，失败投递死信队列
 * 职责：send() 统一接收消息，交给 MessageProcessor 处理；处理成功放入正常队列，
 *      抛异常则捕获并把消息（重试次数 +1）投递到死信队列，正常流不受影响；
 *      同时提供 recover() 人工修复重投入口。
 * 角色：消息中转（MessageBroker）——模式的核心分流点：正常/失败两条路在此分开。
 * 类结构：持有 MessageProcessor（干活）、DeadLetterQueue（失败收容）、normalQueue（成功留存）；
 *         被 DeadLetterQueueDemo 调用 send() 与 recover()。
 * 设计思路：用 try/catch 把"失败"转成"投递死信"这个显式动作——异常不再向上冒泡打断整批
 *         处理，正常消息与坏消息互不连累；这是"故障隔离"（一处出错不拖垮全局）在
 *         消息处理中的落地。修复重投走同一条 send() 通道，天然支持"人工介入"。
 * 适用场景：消息消费者的兜底逻辑。对照：RabbitMQ 消费者捕获异常后 nack（拒绝确认：
 *         告诉中间件这条消息没处理成功）+ DLX 配置、Spring Retry 重试若干次仍失败
 *         才进死信队列的组合用法。
 * 通俗理解：邮政中转站——分拣员（处理器）投递，投得出去的信进"已送达"柜（正常队列），
 *         投不出去的信顺手扔进死信处（死信队列）并盖个邮戳（重试次数+1），
 *         转头继续投下一封，绝不被一封死信卡住整条投递线。
 */
public class MessageBroker {

    /** 干活的人：处理消息，失败抛异常 */
    private final MessageProcessor processor;
    /** 失败收容处：死信队列 */
    private final DeadLetterQueue deadLetterQueue;
    /** 成功留存：正常队列（演示用，只记录不消费） */
    private final List<Message> normalQueue = new ArrayList<Message>();

    /**
     * 构造中转站
     *
     * @param processor       消息处理器
     * @param deadLetterQueue 死信队列
     */
    public MessageBroker(MessageProcessor processor, DeadLetterQueue deadLetterQueue) {
        this.processor = processor;
        this.deadLetterQueue = deadLetterQueue;
    }

    /**
     * 发送消息：正常成功进正常队列；失败捕获异常转投死信队列
     * 职责：中转站的核心分流动作——失败被隔离到死信队列，绝不影响后续正常消息。
     *
     * @param message 待发送的消息
     */
    public void send(Message message) {
        System.out.println("    [中转站] 收到消息: " + message.getContent());
        try {
            processor.process(message);
            normalQueue.add(message);
            System.out.println("    [中转站] 投递成功 → 进入正常队列（已送达 " + normalQueue.size() + " 封）");
        } catch (RuntimeException e) {
            // 关键动作：失败不向上抛、不中断，而是投递死信队列——失败消息被隔离，正常流继续
            System.out.println("    [中转站] 投递失败(" + e.getMessage() + ") → 转投死信队列");
            deadLetterQueue.add(new Message(message.getContent(), message.getRetryCount() + 1));
        }
    }

    /**
     * 人工修复后重投：修复过的消息重新走正常流程
     * 职责：人工介入的入口——死信处拿出来的消息修好后，从这里回到正常投递线。
     *
     * @param repairedMessage 人工修复后的消息
     */
    public void recover(Message repairedMessage) {
        System.out.println("    [中转站] 人工修复后重投: " + repairedMessage.getContent());
        send(repairedMessage); // 修复后的消息重新走正常流程；若仍有问题会再次进死信队列
    }
}
