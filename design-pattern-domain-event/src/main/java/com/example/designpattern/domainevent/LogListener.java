package com.example.designpattern.domainevent;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——日志订阅者：收到"订单已创建"事件就记录审计日志
 * <p>
 * 角色：订阅者（Subscriber）——领域事件模式三大角色之一（具体订阅者）。
 * 类结构：LogListener 实现 DomainEventListener 接口，onOrderCreated 里模拟
 *         "记录审计日志"这个副作用动作（打印代替真实写日志文件）。
 * 设计思路：审计日志与邮件一样是副作用逻辑——做成独立订阅者后，下单流程不必关心
 *         "要记哪些日志"；多个订阅者各管各的副作用（邮件管通知、日志管审计），
 *         互不干扰、各自独立演化，这正是"解耦领域与副作用逻辑"的直观体现。
 * 适用场景：DDD 事件驱动中的审计、统计类副作用；对照 Spring 事件体系里
 *         多个监听器对同一事件的并行处理。
 * 通俗理解：本类就是公司内网公告的"日志订阅部门"——一看到"订单已创建"公告，
 *         立刻记一笔审计台账；它和邮件部门各干各的，谁也不影响谁。
 */
public class LogListener implements DomainEventListener {

    /**
     * 收到领域事件后的动作：记录审计日志（模拟）
     * @param event 已发生的订单创建事件（只读事实）
     */
    @Override
    public void onOrderCreated(OrderCreatedEvent event) {
        System.out.println("【日志订阅者】收到领域事件 -> 记录审计日志：ORDER_CREATED 订单号="
                + event.getOrderId() + "，金额=" + event.getAmount()
                + " 元，时间=" + event.getOccurredAt());
    }
}
