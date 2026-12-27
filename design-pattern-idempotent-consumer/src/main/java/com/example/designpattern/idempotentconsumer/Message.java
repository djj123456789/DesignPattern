package com.example.designpattern.idempotentconsumer;

/**
 * 【幂等消费模式】(Idempotent Consumer，工程架构类)——消息：带唯一 id 的业务消息
 * <p>
 * 角色：消息（Message）——幂等消费模式处理的对象，本身不是模式主角，
 *         但"消息 id 全局唯一"是幂等去重能够成立的前提。
 * 类结构：Message 持有消息 id 与内容两个 final 字段（不可变），只提供 getter。
 * 设计思路：消息系统（RabbitMQ/Kafka 等）在网络重投、消费超时重试时，同一条业务消息
 *         会重复到达多次；只有消息带全局唯一 id，消费端才能识别"这条我办过了"。
 * 适用场景：真实项目中消息队列投递的业务消息（订单消息、支付回调报文等）。
 * 通俗理解：本类就是快递的"到件短信"——每条短信都有唯一单号（消息 id），
 *         短信（消息）可能因为信号不好被重发好几遍，但单号不变，收件人凭单号识别重复。
 */
public class Message {

    /** 消息 id（全局唯一，幂等去重的依据） */
    private final String messageId;

    /** 消息内容（业务数据） */
    private final String content;

    /**
     * 构造一条消息
     * @param messageId 消息 id（全局唯一）
     * @param content   消息内容
     */
    public Message(String messageId, String content) {
        this.messageId = messageId;
        this.content = content;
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
     * 打印消息全貌
     * @return 消息的字符串表示
     */
    @Override
    public String toString() {
        return "Message{id='" + messageId + "', 内容='" + content + "'}";
    }
}
