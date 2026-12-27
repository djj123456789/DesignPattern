package com.example.designpattern.idempotentconsumer;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【幂等消费模式】(Idempotent Consumer，工程架构类)——幂等消费者：靠消息 id 去重，同一消息只处理一次
 * <p>
 * 角色：幂等消费者（Idempotent Consumer）——幂等消费模式三大角色之一（核心角色）。
 * 类结构：IdempotentConsumer 持有消息处理器、已处理消息 id 集合与已处理计数；
 *         consume 用集合的 add（先检查后登记，一步原子完成）判断消息是否首次到达——
 *         首次则处理并计数，重复则打印"重复消息，跳过"。
 * 设计思路：网络重投/重试必然产生重复消息（at-least-once，白话：消息至少送一次，
 *         可能送多次），消费端靠消息 id 幂等去重：add 返回 false 说明 id 已登记过，
 *         "检查 + 登记"合在一步原子操作（不可再分割的动作）里，天然并发安全。
 *         实现变体：本类登记集合常驻内存（简化演示）；生产上可换成"幂等表 + 定期清理"
 *         （RabbitMQ 手动 ack + 幂等表、支付回调幂等的做法，见 Demo 对照讲解）。
 * 适用场景：消息队列消费者（订单消息、库存扣减）、支付回调处理等一切"可能重复到达"的消费端。
 * 通俗理解：本类就是快递站门口登记簿——同一包裹的多条到件短信（重复消息），
 *         门卫翻登记簿：单号记过（已处理）就只回一句"重复短信，跳过"；
 *         没记过才放进去办事，办完立刻在登记簿上记一笔，后面再来重复的直接拦下。
 */
public class IdempotentConsumer {

    /** 消息处理器（真正办事的人） */
    private final MessageHandler handler;

    /** 已处理消息 id 集合：并发安全容器，add 一步完成"检查 + 登记"（原子操作） */
    private final Set<String> processedIds = ConcurrentHashMap.newKeySet();

    /** 已处理计数（用原子计数器，多线程并发下统计也准确） */
    private final AtomicInteger handledCount = new AtomicInteger();

    /**
     * 构造幂等消费者
     * @param handler 消息处理器
     */
    public IdempotentConsumer(MessageHandler handler) {
        this.handler = handler;
    }

    /**
     * 幂等消费：同一消息 id 只处理一次，重复到达直接跳过
     * <p>
     * 判重原理：processedIds.add(id) 首次插入返回 true（第一次见到，处理），
     * 再次插入返回 false（id 已登记过，跳过）——"检查 + 登记"一步完成，
     * 多个线程并发投递同一条消息时也只会有一个线程拿到 true。
     * @param message 待消费的消息
     */
    public void consume(Message message) {
        boolean firstTime = processedIds.add(message.getMessageId());
        if (firstTime) {
            handler.handle(message);
            handledCount.incrementAndGet();
        } else {
            System.out.println("【幂等消费者】重复消息，跳过：" + message.getMessageId()
                    + "（" + message.getContent() + "）——同一消息只处理一次");
        }
    }

    /**
     * 查询已处理次数（实际办过几件事，重复到达不计入）
     * @return 已处理次数
     */
    public int getHandledCount() {
        return handledCount.get();
    }
}
