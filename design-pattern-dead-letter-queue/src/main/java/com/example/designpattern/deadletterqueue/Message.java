package com.example.designpattern.deadletterqueue;

/**
 * 【死信队列模式】(Dead Letter Queue，EIP 企业集成模式)——消息：带重试次数的消息载体
 * 职责：携带业务内容与已重试次数（retryCount），是正常队列、死信队列、重投流程共同的数据对象。
 * 角色：消息（Message）——模式的流转对象：正常时进正常队列，失败时进死信队列，修复后重投。
 * 类结构：被 MessageProcessor 处理，被 MessageBroker 正常/失败分流，被 DeadLetterQueue 收容；
 *         本模块中由 DeadLetterQueueDemo 构造正常、坏、可修复三类消息演示全流程。
 * 设计思路：retryCount 字段模拟"重试次数"这一真实中间件属性——现实中的死信消息通常
 *         带着重试次数、失败原因等"病历"，人工介入时正是依据这些信息决定怎么修。
 * 适用场景：消息队列中的消息载体。对照：RabbitMQ 消息的 x-death 头（记录重试与失败历史）、
 *         Kafka 消息的 key/value 结构。
 * 通俗理解：邮局里的信——信封上除了地址（内容），还盖着"投递第几次"的邮戳（重试次数），
 *         投不出去的信连同邮戳一起进死信处。
 */
public class Message {

    /** 消息内容：业务数据（信的地址与内容） */
    private final String content;
    /** 已重试次数：进死信队列时由中转站 +1，相当于盖一次"投递失败"邮戳 */
    private final int retryCount;

    /**
     * 构造消息（重试次数默认 0）
     *
     * @param content 消息内容
     */
    public Message(String content) {
        this(content, 0);
    }

    /**
     * 构造消息（指定重试次数）
     *
     * @param content    消息内容
     * @param retryCount 已重试次数
     */
    public Message(String content, int retryCount) {
        this.content = content;
        this.retryCount = retryCount;
    }

    /**
     * 获取消息内容
     *
     * @return 消息内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 获取已重试次数
     *
     * @return 已重试次数
     */
    public int getRetryCount() {
        return retryCount;
    }

    /**
     * 可读形式：演示打印用
     *
     * @return "内容(已重试x次)" 形式的字符串
     */
    @Override
    public String toString() {
        return content + "(已重试 " + retryCount + " 次)";
    }
}
