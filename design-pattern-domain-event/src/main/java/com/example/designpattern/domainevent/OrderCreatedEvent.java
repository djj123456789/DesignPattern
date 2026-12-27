package com.example.designpattern.domainevent;

import java.time.LocalDateTime;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——订单已创建事件：一个不可变的"已发生的事实"
 * <p>
 * 角色：领域事件（Domain Event）——领域事件模式三大角色之一。
 * 类结构：OrderCreatedEvent 持有订单 id、金额、发生时间三个字段，全部 final（不可变），
 *         只提供 getter，没有 setter——事件一旦发生就成历史，谁也不能篡改。
 * 设计思路：领域事件 = 领域内"已经发生的事实"，命名用业务语言（订单已创建，而不是
 *         "数据被插入"）；事实不可变是硬约束，订阅者只能读不能改，
 *         这样每个订阅者看到的事件都是同一份真相。事件对象本身只描述事实，
 *         不包含"要做什么"——做什么由各订阅者自己决定。
 * 适用场景：DDD 事件驱动设计中的事件载体；对照 Spring 的 ApplicationEvent
 *         （Spring 事件也是"已发生的事"，如 ContextRefreshedEvent，本模块代码只用 JDK）。
 * 通俗理解：本类就是公司内网那张"公告"——订单成立（事实发生）自动贴出公告，
 *         公告内容一旦贴出就成定局，各订阅部门（邮件/日志）各自按公告办事。
 */
public class OrderCreatedEvent {

    /** 订单 id（事件描述的事实主体） */
    private final long orderId;

    /** 订单金额（元） */
    private final double amount;

    /** 事件发生时间（事实发生的那一刻） */
    private final LocalDateTime occurredAt;

    /**
     * 构造领域事件（三个字段一次给齐，创建后不可修改）
     * @param orderId    订单 id
     * @param amount     订单金额（元）
     * @param occurredAt 事件发生时间
     */
    public OrderCreatedEvent(long orderId, double amount, LocalDateTime occurredAt) {
        this.orderId = orderId;
        this.amount = amount;
        this.occurredAt = occurredAt;
    }

    /**
     * 获取订单 id
     * @return 订单 id
     */
    public long getOrderId() {
        return orderId;
    }

    /**
     * 获取订单金额（元）
     * @return 订单金额（元）
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 获取事件发生时间
     * @return 事件发生时间
     */
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    /**
     * 打印事件全貌（证明它只描述事实、字段不可变）
     * @return 事件的字符串表示
     */
    @Override
    public String toString() {
        return "OrderCreatedEvent{订单号=" + orderId + ", 金额=" + amount + " 元, 发生时间=" + occurredAt + "}";
    }
}
