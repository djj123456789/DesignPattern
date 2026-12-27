package com.example.designpattern.transactionaloutbox;

import java.util.List;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——消息中继：后台线程轮询发件箱，把未发送消息投递给消息系统
 * <p>
 * 角色：消息中继（Message Relay）——事务发件箱模式三大角色之一（核心角色）。
 * 类结构：MessageRelay 实现 Runnable（可交给线程执行的任务），持有发件箱表、
 *         消息中间件、轮询间隔与投递计数；run 循环轮询未发送消息并逐条投递，
 *         成功才标记已发送，失败保持未发送等下轮重试；stop 用 volatile
 *         （易变关键字：保证变量修改对所有线程立即可见）停止标志温和停机。
 * 设计思路：中继把"转发消息"从下单流程里彻底剥出来，放到后台异步做——
 *         业务线程下单只跟发件箱表打交道（同事务，快且可靠），
 *         投递的成败、重试、节奏全由中继承担；消息只要进了发件箱就丢不了，
 *         中继会一直轮询到投递成功为止。
 * 适用场景：微服务可靠消息投递的后台任务；对照 Debezium 的变更捕获 + Kafka Connect 转发。
 * 通俗理解：本类就是邮递员——按登记簿（发件箱表）上的回执逐封投递（轮询），
 *         投成后盖"已寄出"章（标记已发送）；对方打烊（消息系统故障）就下趟再来，
 *         回执还在簿子上，信丢不了。
 */
public class MessageRelay implements Runnable {

    /** 发件箱表（轮询对象） */
    private final OutboxTable outbox;

    /** 外部消息系统（投递目的地） */
    private final MessageBroker broker;

    /** 轮询间隔（毫秒） */
    private final long pollIntervalMillis;

    /** 停止标志：volatile（易变关键字）保证主线程置停后，中继线程立刻可见 */
    private volatile boolean running = true;

    /** 已成功投递的消息计数 */
    private int deliveredCount;

    /**
     * 构造消息中继
     * @param outbox             发件箱表
     * @param broker             外部消息系统
     * @param pollIntervalMillis 轮询间隔（毫秒）
     */
    public MessageRelay(OutboxTable outbox, MessageBroker broker, long pollIntervalMillis) {
        this.outbox = outbox;
        this.broker = broker;
        this.pollIntervalMillis = pollIntervalMillis;
    }

    /**
     * 中继主循环：轮询发件箱 -> 投递未发送消息 -> 成功才标记已发送，失败等下轮重试
     */
    @Override
    public void run() {
        System.out.println("【中继】后台线程启动，每 " + pollIntervalMillis + " ms 轮询一次发件箱");
        while (running) {
            List<OutboxMessage> unsent = outbox.findUnsent();
            if (unsent.isEmpty()) {
                System.out.println("【中继】轮询：发件箱暂无未发送消息");
            } else {
                System.out.println("【中继】轮询：发现 " + unsent.size() + " 条未发送消息，开始投递");
                for (OutboxMessage message : unsent) {
                    boolean ok = broker.send(message);
                    if (ok) {
                        outbox.markSent(message.getMessageId());
                        deliveredCount++;
                    } else {
                        System.out.println("【中继】消息 " + message.getMessageId()
                                + " 投递失败，保持未发送状态，下次轮询自动重试（消息不会丢）");
                    }
                }
            }
            sleep(pollIntervalMillis);
        }
        System.out.println("【中继】后台线程已停止");
    }

    /**
     * 停止中继（温和停机）：置停标志后，当前轮询跑完线程自然退出
     */
    public void stop() {
        running = false;
    }

    /**
     * 查询已成功投递的消息数量
     * @return 已成功投递的消息数量
     */
    public int getDeliveredCount() {
        return deliveredCount;
    }

    /**
     * 睡轮询间隔（被中断说明要停机了，恢复中断标记并结束循环）
     * @param millis 睡眠时长（毫秒）
     */
    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running = false;
        }
    }
}
