package com.example.designpattern.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * 【观察者模式】（Observer，行为型）——具体主题：新闻社，维护订阅者列表并在发布新闻时广播通知
 * <p>
 * 意图：定义对象间一对多的依赖关系，当主题状态变化时自动通知所有观察者。
 * 角色：具体主题（ConcreteSubject），观察者模式四大角色之一。
 * 类结构：实现 Subject 接口，持有 List&lt;Observer&gt; 观察者列表（集合 List：可重复、有序的一串元素）与最新消息字段；
 *         客户端通过 attach()/detach() 增删订阅者；publishNews() 先更新自身状态，
 *         再调用 notifyObservers() 遍历列表逐个回调 observer.update(latestNews)。
 * 设计思路：把观察者的注册管理与通知广播逻辑集中在本类，
 *         业务方只负责调用 publishNews() 发布状态即自动触发一对多推送，
 *         新增订阅者类型时本类代码零改动。
 * 适用场景：新闻/公告推送、行情广播、发布订阅队列等具体的一对多通知场景。
 * Spring 对照：Spring 事件机制就是观察者模式的框架级实现——
 *            发布方持有 ApplicationEventPublisher（ApplicationContext 实现该接口），
 *            通过 publishEvent() 发布事件；监听方用 ApplicationListener 接口
 *            或 @EventListener 注解订阅；发布与广播由容器解耦完成。
 * 通俗理解：NewsAgency = 具体的新闻公众号——粉丝来来去去，公众号手里始终只维护
 *         一份关注者名单；每当写好新稿子（publishNews 发布），就照着这份名单
 *         挨个群发推送，一个都不落。
 */
public class NewsAgency implements Subject {

    /** 观察者列表：维护所有已订阅的观察者 */
    private final List<Observer> observers = new ArrayList<Observer>();

    /** 最新一条新闻：发布时广播给所有订阅者 */
    private String latestNews;

    /**
     * 订阅：把观察者加入观察者列表，之后发布新闻时会自动收到推送
     * @param observer 要订阅的观察者
     */
    @Override
    public void attach(Observer observer) {
        // 加入观察者列表：主题只面向 Observer 接口编程，不关心订阅者的具体类型
        observers.add(observer);
    }

    /**
     * 退订：把观察者从观察者列表移除，之后不再收到新闻推送
     * @param observer 要退订的观察者
     */
    @Override
    public void detach(Observer observer) {
        // 从观察者列表移除：退订后通知循环中不会再出现该观察者
        observers.remove(observer);
    }

    /**
     * 通知所有观察者：遍历观察者列表，把最新新闻逐一推送给每个订阅者
     */
    @Override
    public void notifyObservers() {
        // 遍历广播给所有订阅者（对应 Spring 中事件被广播给所有监听器）
        for (Observer observer : observers) {
            // 逐个回调推送：遍历名单挨个推送，取关的人已不在名单里，自然收不到
            observer.update(latestNews);
        }
    }

    /**
     * 发布新闻：先记录最新消息（状态变更），再通知所有订阅者（自动推送）
     * @param news 新闻内容
     */
    public void publishNews(String news) {
        // 先变更自身状态再触发通知，保证每个观察者拿到的都是最新消息
        this.latestNews = news;
        System.out.println("新闻社发布：" + news);
        // 状态变更后自动广播：这是观察者模式"一对多自动通知"的核心
        notifyObservers();
    }
}
