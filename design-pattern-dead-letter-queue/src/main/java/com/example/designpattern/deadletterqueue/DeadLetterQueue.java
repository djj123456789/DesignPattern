package com.example.designpattern.deadletterqueue;

import java.util.ArrayList;
import java.util.List;

/**
 * 【死信队列模式】(Dead Letter Queue，EIP 企业集成模式)——死信队列：收容处理失败的消息
 * 职责：收容失败消息（List 暂存），提供查看死信与取出死信的入口，供运维人工介入；
 *      队列本身只"存放"，不"处理"——处理（修复重投）由人（或定时任务）决定。
 * 角色：死信队列（DeadLetterQueue）——模式的"隔离病房"：失败消息集中于此，与正常流彻底分开。
 * 类结构：被 MessageBroker 在捕获处理异常时写入；本模块演示中由 DeadLetterQueueDemo
 *         调用 viewDeadLetters() 查看、takeDeadLetter() 取出修复后重投。
 * 设计思路：失败消息如果不隔离，要么被反复重试堵死正常流，要么被悄悄丢弃无人知晓；
 *         死信队列把"失败"变成一个显式可见的集合——可审计、可统计、可人工补救，
 *         这就是"邮政死信处"的思路：投不出去的信集中放一处，专人慢慢处理。
 * 适用场景：消息中间件的失败兜底。对照：RabbitMQ 的 DLX（Dead Letter Exchange，
 *         死信交换机：失败/超时/被拒消息按规则转发到死信队列）、Spring Cloud Stream
 *         配置 dlqName 后自动把消费失败的消息转入死信主题。
 * 通俗理解：邮政死信处——投递失败的信集中堆在死信处的架子上，不跟正常信件混流；
 *         工作人员定期来翻架子（查看死信），能补救的补救（修复重投），实在不行的归档。
 */
public class DeadLetterQueue {

    /** 死信暂存：失败消息的集中收容处 */
    private final List<Message> deadLetters = new ArrayList<Message>();

    /**
     * 收容一条死信
     *
     * @param message 处理失败的消息
     */
    public synchronized void add(Message message) {
        deadLetters.add(message);
        System.out.println("    [死信队列] 收容死信: " + message + "（当前死信 " + deadLetters.size() + " 封）");
    }

    /**
     * 查看全部死信（返回副本，外部修改不影响队列内部状态）
     *
     * @return 当前死信列表的副本
     */
    public synchronized List<Message> viewDeadLetters() {
        return new ArrayList<Message>(deadLetters);
    }

    /**
     * 取出指定下标的死信（人工修复用：取出 → 修复 → 重投）
     *
     * @param index 死信在队列中的下标
     * @return 取出的死信；下标越界返回 null
     */
    public synchronized Message takeDeadLetter(int index) {
        if (index < 0 || index >= deadLetters.size()) {
            return null;
        }
        return deadLetters.remove(index);
    }

    /**
     * 当前死信数量
     *
     * @return 死信数量
     */
    public synchronized int size() {
        return deadLetters.size();
    }
}
