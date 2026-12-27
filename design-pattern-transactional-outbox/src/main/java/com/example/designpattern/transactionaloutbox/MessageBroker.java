package com.example.designpattern.transactionaloutbox;

import java.util.ArrayList;
import java.util.List;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——外部消息系统（模拟）：接收消息，可配置第一次故障
 * <p>
 * 角色：外部消息系统（External Message Broker，模拟 Kafka/RabbitMQ）——发件箱消息的最终目的地，
 *         不是模式主角，但"它可能挂"正是发件箱模式要防的风险。
 * 类结构：MessageBroker 持有已接收消息 id 列表与两个故障开关，send 模拟消息中间件的
 *         接收行为：failFirstSend 为 true 时第一次 send 必失败（模拟网络抖动），
 *         之后恢复；全部方法 synchronized（同步锁），保证与中继线程并发交互时状态一致。
 * 设计思路：真实消息中间件随时可能故障——若业务在事务外直接同步调它，中间件一挂
 *         消息就丢（反例 OrderServiceDirectSend 演示）；发件箱模式把消息先落到
 *         发件箱表，再由中继后台慢慢投递，中间件故障只影响"何时送到"，不影响"消息在不在"。
 * 适用场景：模拟生产环境中的 Kafka/RabbitMQ 等消息中间件。
 * 通俗理解：本类就是邮局外面的"目的地收件箱"——平时正常收信，偶尔打烊（第一次故障）；
 *         邮递员（中继）打烊时就把回执留在登记簿上（保持未发送），下趟再来投。
 */
public class MessageBroker {

    /** 已接收的消息 id 列表（模拟消息中间件的存储） */
    private final List<String> received = new ArrayList<String>();

    /** 是否模拟第一次发送故障（确定性演示"中间件暂时不可用"） */
    private final boolean failFirstSend;

    /** 是否已完成第一次发送尝试（配合 failFirstSend 使用） */
    private boolean firstAttemptDone;

    /**
     * 构造消息中间件（默认不故障）
     */
    public MessageBroker() {
        this(false);
    }

    /**
     * 构造消息中间件（可指定第一次发送是否故障）
     * @param failFirstSend true 表示第一次发送必失败（模拟网络抖动），之后恢复
     */
    public MessageBroker(boolean failFirstSend) {
        this.failFirstSend = failFirstSend;
    }

    /**
     * 向消息中间件发送一条消息
     * @param message 待发送的消息
     * @return true 发送成功；false 发送失败（由调用方决定重试策略）
     */
    public synchronized boolean send(OutboxMessage message) {
        if (failFirstSend && !firstAttemptDone) {
            firstAttemptDone = true;
            System.out.println("【消息中间件】故障！接收失败（模拟网络抖动），消息 "
                    + message.getMessageId() + " 未被接收");
            return false;
        }
        received.add(message.getMessageId());
        System.out.println("【消息中间件】成功接收消息：" + message.getMessageId()
                + "（" + message.getContent() + "）");
        return true;
    }

    /**
     * 查询已成功接收的消息数量（演示"消息最终全部送达"时用）
     * @return 已接收消息数量
     */
    public synchronized int receivedCount() {
        return received.size();
    }
}
