package com.example.designpattern.eventbus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【事件总线模式】（Event Bus，架构类）——事件总线：按主题登记订阅者，发布事件时只分发给该主题的订阅者
 * 意图：发布者与订阅者互相不认识，通过总线这个“中心”按主题路由事件，实现彻底解耦的广播。
 * 角色：事件总线（EventBus）——模式的“中心广播站”，核心角色。
 * 类结构：持订阅表 Map&lt;String, List&lt;Subscriber&gt;&gt;（主题 → 订阅者列表）；
 *         register/unregister 管理订阅关系，publish(topic, content) 创建事件并按主题分发给对应订阅者列表；
 *         被演示客户端 EventBusDemo 调用。
 * 设计思路：与观察者模式对比——观察者是被观察者直接持有一对多观察者列表（直连，双方互相认识）；
 *         事件总线多了“主题路由 + 中心化”：发布者只对总线说话、不认识任何订阅者，
 *         订阅者只向总线登记、不知道发布者是谁，订阅关系集中管理、可动态增删（退订）；
 *         生产中的消息队列（MQ：Message Queue，跨进程的消息中间件）就是“带持久化的事件总线”。
 * 适用场景：系统内跨模块解耦广播（订单、用户、日志主题）；跨服务场景演进为 MQ 的 topic（主题）订阅。
 * Spring 对照：Guava EventBus（Google 开源事件总线库）是本类的直接工业实现；
 *             Spring 事件机制（ApplicationEventPublisher + @EventListener）是它的框架内实现；
 *             RocketMQ/Kafka 的 topic 订阅则是分布式版本。
 * 通俗理解：公司广播站——各部门（订阅者）到广播站登记自己关心的频道（主题）；广播站按频道发广播，
 *         只有登记过该频道的部门收到；没登记的频道，再热闹也传不到你耳朵里。
 */
public class EventBus {

    /** 订阅表：主题 → 订阅者列表（一个频道可以有多个订阅者，一对多分发） */
    private final Map<String, List<Subscriber>> topicSubscribers = new HashMap<String, List<Subscriber>>();

    /**
     * 登记订阅：把订阅者挂到指定主题（频道）下，该主题发布事件时它就会收到
     * 注意：订阅者“关心哪个主题”由订阅者自己决定（其 SUBSCRIBED_TOPIC 常量），登记只是把关系告诉总线。
     *
     * @param topic      主题（频道）
     * @param subscriber 订阅者
     */
    public void register(String topic, Subscriber subscriber) {
        List<Subscriber> list = topicSubscribers.get(topic);
        if (list == null) {
            list = new ArrayList<Subscriber>();
            topicSubscribers.put(topic, list);
        }
        list.add(subscriber);
        System.out.println("  [总线] " + subscriber.getClass().getSimpleName() + " 登记订阅「" + topic + "」频道");
    }

    /**
     * 取消订阅：把订阅者从指定主题摘除（退订：此后该主题的事件不再推送给它）
     * @param topic      主题（频道）
     * @param subscriber 订阅者
     */
    public void unregister(String topic, Subscriber subscriber) {
        List<Subscriber> list = topicSubscribers.get(topic);
        if (list != null) {
            list.remove(subscriber);
            System.out.println("  [总线] " + subscriber.getClass().getSimpleName() + " 已退订「" + topic + "」频道");
        }
    }

    /**
     * 发布事件：按主题把事件分发给该主题的全部订阅者（主题路由）
     * 发布者只认识总线，不认识任何订阅者——这正是与观察者模式（直连通知）的本质区别。
     *
     * @param topic   主题（频道）
     * @param content 事件内容（业务数据）
     * @return 实际收到事件的订阅者数量
     */
    public int publish(String topic, String content) {
        Event event = new Event(topic, content);
        List<Subscriber> list = topicSubscribers.get(topic);
        if (list == null || list.isEmpty()) {
            System.out.println("  [总线] 发布「" + topic + "」频道事件（内容：" + content + "）——该频道没有订阅者，事件无人接收");
            return 0;
        }
        System.out.println("  [总线] 发布「" + topic + "」频道事件（内容：" + content + "）→ 分发给 " + list.size() + " 个订阅者...");
        for (Subscriber subscriber : list) {
            subscriber.onEvent(event); // 逐个推送：只有登记过该主题的订阅者才会收到（主题过滤）
        }
        return list.size();
    }
}
