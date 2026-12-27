package com.example.designpattern.domainevent;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——邮件订阅者：收到"订单已创建"事件就发通知邮件
 * <p>
 * 角色：订阅者（Subscriber）——领域事件模式三大角色之一（具体订阅者）。
 * 类结构：EmailListener 实现 DomainEventListener 接口，onOrderCreated 里模拟
 *         "发邮件通知用户"这个副作用动作（打印代替真实发信）。
 * 设计思路：发邮件是典型的副作用逻辑（业务之外的附加动作）——把它做成独立订阅者，
 *         领域核心（订单聚合）不用在保存订单的代码里夹带"顺带发封邮件"；
 *         邮件模板哪天要改、甚至整个邮件订阅者被替换，订单聚合零改动。
 * 适用场景：DDD 事件驱动中的通知类副作用（邮件、短信、推送）；对照 Spring 中
 *         用 @EventListener 注解标注的事件监听方法。
 * 通俗理解：本类就是公司内网公告的"邮件订阅部门"——一看到"订单已创建"公告，
 *         立刻按自己的职责给用户发一封邮件；它只对公告负责，从不干涉下单流程。
 */
public class EmailListener implements DomainEventListener {

    /**
     * 收到领域事件后的动作：发邮件通知用户（模拟）
     * @param event 已发生的订单创建事件（只读事实）
     */
    @Override
    public void onOrderCreated(OrderCreatedEvent event) {
        System.out.println("【邮件订阅者】收到领域事件 -> 发送邮件：亲爱的用户，您的订单 "
                + event.getOrderId() + "（金额 " + event.getAmount() + " 元）已创建成功！");
    }
}
