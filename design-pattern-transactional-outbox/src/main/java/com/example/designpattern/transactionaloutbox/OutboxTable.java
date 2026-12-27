package com.example.designpattern.transactionaloutbox;

import java.util.ArrayList;
import java.util.List;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——发件箱表：存待发消息、标记已发送、供中继轮询
 * <p>
 * 角色：发件箱表（Outbox Table）——事务发件箱模式三大角色之一（核心角色）。
 * 类结构：OutboxTable 用 List 模拟数据库里的 outbox 表，提供 insert（写入）、
 *         markSent（标记已发送）、findUnsent（查询未发送快照）、unsentCount（计数）四个方法，
 *         全部 synchronized（同步锁：同一时刻只允许一个线程进入）——
 *         因为业务线程写入与中继线程轮询会并发访问，必须正确同步共享状态。
 * 设计思路：发件箱表是"消息不丢"的物理保证——业务数据与待发消息在同一事务里
 *         一起落进数据库（演示中以同一列表 + 同步写入模拟原子性），
 *         即使进程在两者之间崩溃，消息也已持久化在表里，中继醒来接着投递。
 * 适用场景：真实发件箱实现中对应数据库的 outbox 表（MySQL/PG 的一张普通表）。
 * 通俗理解：本类就是邮局的"寄信回执登记簿"——寄信（业务）和记回执（写发件箱）
 *         在同一张柜台上一次办完（同一事务）；邮递员（中继）按回执逐封投递，
 *         投成后把回执上的章改成"已寄出"。
 */
public class OutboxTable {

    /** 发件箱消息列表（模拟数据库 outbox 表的存储） */
    private final List<OutboxMessage> messages = new ArrayList<OutboxMessage>();

    /**
     * 写入一条发件箱消息（与业务数据在同一事务内完成，见 OrderService.placeOrder）
     * @param message 待写入的发件箱消息
     */
    public synchronized void insert(OutboxMessage message) {
        messages.add(message);
        System.out.println("【发件箱】写入消息：" + message);
    }

    /**
     * 把指定消息标记为已发送（中继投递成功后调用）
     * @param messageId 消息 id
     */
    public synchronized void markSent(String messageId) {
        for (OutboxMessage message : messages) {
            if (message.getMessageId().equals(messageId)) {
                message.markSent();
                System.out.println("【发件箱】消息 " + messageId + " 已标记为已发送");
                return;
            }
        }
    }

    /**
     * 查询所有未发送消息（返回快照副本，避免遍历期间被并发修改）
     * @return 未发送消息列表（无则返回空列表）
     */
    public synchronized List<OutboxMessage> findUnsent() {
        List<OutboxMessage> unsent = new ArrayList<OutboxMessage>();
        for (OutboxMessage message : messages) {
            if (message.getStatus() == OutboxStatus.UNSENT) {
                unsent.add(message);
            }
        }
        return unsent;
    }

    /**
     * 统计未发送消息数量（演示"发件箱被清空"时用）
     * @return 未发送消息数量
     */
    public synchronized int unsentCount() {
        int count = 0;
        for (OutboxMessage message : messages) {
            if (message.getStatus() == OutboxStatus.UNSENT) {
                count++;
            }
        }
        return count;
    }
}
