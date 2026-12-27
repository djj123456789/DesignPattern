package com.example.designpattern.domainevent;

import java.time.LocalDateTime;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——订单聚合：下单成功后发布"订单已创建"领域事件
 * <p>
 * 角色：聚合（Aggregate）——领域事件模式的"事实制造者"，三大角色之一。
 * 类结构：Order 是订单聚合（白话：领域里一组数据的"话事人"，所有改动都从它发起），
 *         构造器私有，只能通过静态工厂 create 创建；create 内部先完成下单业务，
 *         再把"订单已创建"这一事实封装成事件交给发布器广播，并把事件挂在本订单上供查询。
 * 设计思路：领域事件的正确姿势是"事实发生即发布"——聚合自己完成业务后顺手宣布事实，
 *         至于谁在听（发邮件、记日志还是别的）聚合一概不知；
 *         这样副作用逻辑（邮件、日志）与领域核心彻底解耦，加新订阅者不用改聚合。
 * 适用场景：DDD 中订单、账户等聚合的下单/开户场景；对照 Spring Data 的领域事件发布机制。
 * 通俗理解：本类就是公司里"下订单的部门"——订单成立后，它只负责往公告栏贴一张
 *         "订单已创建"的公告（发布事件），然后继续干活；哪些部门看到公告后做什么，
 *         它既不知道也不关心。
 */
public class Order {

    /** 订单 id */
    private final long orderId;

    /** 订单金额（元） */
    private final double amount;

    /** 本订单创建时发布的领域事件（挂在聚合上，供事后查询事实） */
    private final OrderCreatedEvent createdEvent;

    /**
     * 私有构造：订单只能通过静态工厂 create 创建（保证"下单必发事件"）
     * @param orderId      订单 id
     * @param amount       订单金额（元）
     * @param createdEvent 创建时发布的领域事件
     */
    private Order(long orderId, double amount, OrderCreatedEvent createdEvent) {
        this.orderId = orderId;
        this.amount = amount;
        this.createdEvent = createdEvent;
    }

    /**
     * 静态工厂：创建订单并发布"订单已创建"领域事件
     * <p>
     * 职责分两步：先完成下单业务（校验、保存），再把事实封装成事件交给发布器广播——
     * 事件里只装事实（订单 id、金额、时间），不含"要做什么"。
     * @param orderId   订单 id
     * @param amount    订单金额（元）
     * @param publisher 领域事件发布器（聚合只认识发布器，不认识任何订阅者）
     * @return 创建好的订单
     */
    public static Order create(long orderId, double amount, DomainEventPublisher publisher) {
        System.out.println("【订单聚合】下单业务：校验参数 -> 计算金额 -> 保存订单 " + orderId + "（金额 " + amount + " 元）");
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, amount, LocalDateTime.now());
        publisher.publish(event);
        return new Order(orderId, amount, event);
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
     * 获取本订单创建时发布的领域事件（不可变事实，仅供查询）
     * @return 订单创建事件
     */
    public OrderCreatedEvent getCreatedEvent() {
        return createdEvent;
    }
}
