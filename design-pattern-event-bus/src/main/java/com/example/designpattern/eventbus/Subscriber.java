package com.example.designpattern.eventbus;

/**
 * 【事件总线模式】（Event Bus，架构类）——订阅者契约：登记自己关心的频道，由总线把事件推过来
 * 意图：发布者按主题发布事件，总线按主题路由分发给登记的订阅者，发布者与订阅者互相不认识（彻底解耦）。
 * 角色：订阅者（Subscriber）——收听广播的部门。
 * 类结构：被 EmailSubscriber/SmsSubscriber 实现；实现类先通过 EventBus.register(topic, subscriber)
 *         登记“我关心哪个频道”，之后该频道的事件由总线逐个推送 onEvent()。
 * 设计思路：订阅者只声明“收到事件后做什么”（onEvent），不关心事件是谁发的、还有谁收到——
 *         与观察者模式（观察者：订阅者直连被观察者，一对多直接通知）的关键区别：
 *         事件总线多了一层“主题路由 + 中心化转发”，发布者与订阅者完全解耦（解耦：两边互不依赖、互不认识）。
 * 适用场景：跨模块解耦通知（注册成功发邮件/短信、订单状态变更通知）。
 * Spring 对照：Spring 事件机制中 @EventListener 标注的方法就相当于本接口的实现（按事件类型订阅）。
 * 通俗理解：公司里登记收听某个频道的部门——把“我订哪个频道”登记给广播站（register），
 *         频道一响，广播站就把广播稿送到你桌上（onEvent）。
 */
public interface Subscriber {

    /**
     * 接收并处理事件（总线推送过来的、且本订阅者已登记的频道事件）
     * @param event 事件（含主题与内容）
     */
    void onEvent(Event event);
}
