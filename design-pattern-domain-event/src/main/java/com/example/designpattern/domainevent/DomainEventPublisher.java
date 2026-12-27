package com.example.designpattern.domainevent;

import java.util.ArrayList;
import java.util.List;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——领域事件发布器：登记订阅者，事件一来逐个通知
 * <p>
 * 角色：发布器（Publisher）——领域事件模式三大角色之一（核心角色）。
 * 类结构：DomainEventPublisher 持有订阅者列表，提供 register（登记）、unregister（注销）、
 *         publish（发布并逐个通知）三个方法；publish 收到事件后遍历列表逐一回调，
 *         不关心每个订阅者具体做什么。
 * 设计思路：发布器是"订阅关系"的唯一中枢——谁想听事件先来登记，不想听就注销；
 *         发布器与订阅者之间只隔着 DomainEventListener 接口（面向接口编程），
 *         订阅者增删不改发布器一行代码，领域核心（订单聚合）也只认识发布器这一个出口。
 * 适用场景：DDD 事件驱动中的事件总线雏形；对照 Spring 的 ApplicationEventPublisher
 *         （Spring 里 publishEvent 后所有匹配的 ApplicationListener 会被容器逐一回调）。
 * 通俗理解：本类就是公司内网公告栏管理员——各部门（订阅者）先登记"我要看公告"，
 *         公告（事件）一贴出，管理员逐个通知登记过的部门；哪个部门退订、新部门加入，
 *         都不影响管理员的工作流程。
 */
public class DomainEventPublisher {

    /** 已登记的订阅者列表（发布器只面向接口，不认识任何具体订阅者） */
    private final List<DomainEventListener> listeners = new ArrayList<DomainEventListener>();

    /**
     * 登记一个订阅者（谁想听事件，先来报名）
     * @param listener 订阅者
     */
    public void register(DomainEventListener listener) {
        listeners.add(listener);
        System.out.println("【发布器】登记订阅者：" + listener.getClass().getSimpleName());
    }

    /**
     * 注销一个订阅者（不想听了随时退出，发布器与订单聚合零改动）
     * @param listener 订阅者
     */
    public void unregister(DomainEventListener listener) {
        listeners.remove(listener);
        System.out.println("【发布器】注销订阅者：" + listener.getClass().getSimpleName());
    }

    /**
     * 发布领域事件：把"已发生的事实"逐一通知所有登记过的订阅者
     * @param event 已发生的领域事件（只读事实）
     */
    public void publish(OrderCreatedEvent event) {
        System.out.println("【发布器】发布领域事件：" + event);
        for (DomainEventListener listener : listeners) {
            listener.onOrderCreated(event);
        }
    }
}
