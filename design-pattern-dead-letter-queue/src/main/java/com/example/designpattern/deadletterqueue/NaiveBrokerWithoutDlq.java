package com.example.designpattern.deadletterqueue;

import java.util.List;

/**
 * 【死信队列模式】(Dead Letter Queue，EIP 企业集成模式)——变体对比：无死信队列的中转（反例），失败即中断整批
 * 职责：演示"没有死信队列"时批量处理的坏处——processBatch() 逐条处理一批消息，
 *      遇到一条坏消息异常直接向上冒泡，循环中断，排在后面的正常消息被连累没人管。
 * 角色：反例写法——不是模式角色，是拿来与 MessageBroker（死信队列方案）对比的"反面教材"。
 * 类结构：持有 MessageProcessor，processBatch() 里 for 循环直接调用 process()，无 try/catch。
 * 设计思路：故意让异常贯穿整个批次，用来反衬死信队列的两个价值：
 *         失败隔离（一条坏消息不堵住正常投递）与失败可查（失败消息不会凭空消失）。
 * 适用场景：只用于对比演示，说明为什么真实消息系统要配死信队列兜底。
 * 通俗理解：没有死信处的老式邮局——分拣员遇到一封投不出去的信当场崩溃（异常中断），
 *         手里剩下没投的信全撂下不管了，坏信自己也下落不明。
 */
public class NaiveBrokerWithoutDlq {

    /** 干活的人：处理消息，失败抛异常 */
    private final MessageProcessor processor;

    /**
     * 构造无死信队列的中转（反例）
     *
     * @param processor 消息处理器
     */
    public NaiveBrokerWithoutDlq(MessageProcessor processor) {
        this.processor = processor;
    }

    /**
     * 批量处理：逐条调用处理器，无任何失败兜底（反例演示）
     * 职责：演示坏消息的异常如何打断整批——没有 try/catch、没有死信队列。
     *
     * @param batch 一批待处理的消息
     * @throws RuntimeException 某条消息处理失败时直接向上抛出（打断整个批次）
     */
    public void processBatch(List<Message> batch) {
        for (int i = 0; i < batch.size(); i++) {
            Message message = batch.get(i);
            System.out.println("    [无死信中转] 处理第 " + (i + 1) + " 封: " + message.getContent());
            processor.process(message); // 坏消息在这里抛异常, 直接打断整个 for 循环
        }
    }
}
