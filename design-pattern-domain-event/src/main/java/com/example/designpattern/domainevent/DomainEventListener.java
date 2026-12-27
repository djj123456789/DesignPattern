package com.example.designpattern.domainevent;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——领域事件订阅者接口：统一"收到事件后干什么"的契约
 * <p>
 * 角色：订阅者抽象（Subscriber）——领域事件模式三大角色之一。
 * 类结构：DomainEventListener 只有一个方法 onOrderCreated，由 EmailListener
 *         （发邮件）与 LogListener（记日志）两个具体订阅者实现；
 *         发布器 DomainEventPublisher 面向本接口编程，不感知具体订阅者。
 * 设计思路：把"收到事件后做什么"抽象成接口（约定类必须提供哪些方法的合同），
 *         发布器与订阅者完全解耦——今天加一个短信订阅者、明天删一个日志订阅者，
 *         发布器与订单聚合一行代码都不用改。
 * 适用场景：DDD 事件驱动中订阅端的统一契约；对照 Spring 的 ApplicationListener
 *         接口（Spring 事件订阅者实现的正是类似的监听接口）。
 * 通俗理解：本接口就是公司公告栏旁的"意见登记表格式"——每个订阅部门（邮件/日志/短信）
 *         必须按同一格式登记"收到公告后要干什么"，公告员（发布器）只认这张表，
 *         不管具体是谁来登记。
 */
public interface DomainEventListener {

    /**
     * 收到"订单已创建"领域事件时的处理动作（由各订阅者自行决定做什么）
     * @param event 已发生的订单创建事件（只读事实）
     */
    void onOrderCreated(OrderCreatedEvent event);
}
