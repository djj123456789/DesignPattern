package com.example.designpattern.transactionaloutbox;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——发件箱消息：待转发消息与它的发送状态
 * <p>
 * 角色：发件箱消息（Outbox Message）——事务发件箱模式三大角色之一。
 * 类结构：OutboxMessage 持有消息 id、内容、状态三个字段：id 与内容 final（不可变），
 *         状态在"未发送 -> 已发送"之间流转（markSent 修改）；创建时状态必为未发送。
 * 设计思路：消息 id 保证投递可追踪、可去重（配合幂等消费）；状态字段让中继一眼
 *         分辨"哪条还没寄出去"；内容携带业务通知（如"订单已创建"）。
 * 适用场景：真实发件箱实现中对应数据库表 outbox 的一行记录（id、payload、status）。
 * 通俗理解：本类就是邮局的寄信回执——回执上写着信的内容摘要（内容）、
 *         唯一编号（消息 id）与"待寄/已寄出"印章（状态）；
 *         寄信（业务）和记回执（发件箱）在同一张柜台上一次办完。
 */
public class OutboxMessage {

    /** 消息 id（全局唯一，可追踪、可去重） */
    private final String messageId;

    /** 消息内容（业务通知内容，如"订单已创建"） */
    private final String content;

    /** 发送状态：未发送 -> 已发送 */
    private OutboxStatus status;

    /**
     * 构造发件箱消息（新消息状态必为"未发送"）
     * @param messageId 消息 id（全局唯一）
     * @param content   消息内容
     */
    public OutboxMessage(String messageId, String content) {
        this.messageId = messageId;
        this.content = content;
        this.status = OutboxStatus.UNSENT;
    }

    /**
     * 获取消息 id
     * @return 消息 id
     */
    public String getMessageId() {
        return messageId;
    }

    /**
     * 获取消息内容
     * @return 消息内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 获取发送状态
     * @return 发送状态（未发送/已发送）
     */
    public OutboxStatus getStatus() {
        return status;
    }

    /**
     * 标记为已发送（中继投递成功后由发件箱表调用）
     */
    public void markSent() {
        this.status = OutboxStatus.SENT;
    }

    /**
     * 打印消息全貌
     * @return 消息的字符串表示
     */
    @Override
    public String toString() {
        return "OutboxMessage{id='" + messageId + "', 内容='" + content + "', 状态=" + status.getLabel() + "}";
    }
}
