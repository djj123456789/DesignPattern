package com.example.designpattern.eventbus;

/**
 * 【事件总线模式】（Event Bus，架构类）——事件：一个主题+一段内容的消息载体，在总线上流动
 * 意图：发布者按主题（频道）发布事件，总线把事件只分发给订阅了该主题的订阅者，发布者与订阅者互相不认识。
 * 角色：事件（Event）——总线上流动的“消息包裹”，包裹上贴着主题标签（像快递单上的“发往哪个区”）。
 * 类结构：不可变对象（创建后内容不变），只提供 getTopic/getContent 两个读取方法；
 *         由 EventBus.publish(topic, content) 内部创建，被 Subscriber.onEvent 接收。
 * 设计思路：事件只携带“主题+内容”，主题是分发的唯一依据（按标签投递），内容对总线透明（总线不拆包、不关心内容）；
 *         不可变设计让同一个事件可以安全地分发给多个订阅者，谁也无法篡改（天然线程安全）。
 * 适用场景：订单事件、用户注册事件等所有需要在系统内按主题广播的消息。
 * Spring 对照：Spring 的 ApplicationEvent 就是本类的工业实现（Spring 事件机制：容器内发布/监听事件，
 *             @EventListener 按事件类型分发）。
 * 通俗理解：公司广播系统里的一张“广播稿”——稿子分两个部分：主题（哪个频道）和内容（广播说什么）。
 */
public class Event {

    /** 主题：事件的“频道”，决定事件分发给哪些订阅者（如 "user" 用户频道、"order" 订单频道） */
    private final String topic;
    /** 内容：事件携带的业务数据 */
    private final String content;

    /**
     * 创建事件
     * @param topic   主题（频道），分发依据
     * @param content 事件内容（业务数据）
     */
    public Event(String topic, String content) {
        this.topic = topic;
        this.content = content;
    }

    /**
     * 获取事件主题
     * @return 主题字符串
     */
    public String getTopic() {
        return topic;
    }

    /**
     * 获取事件内容
     * @return 内容字符串
     */
    public String getContent() {
        return content;
    }
}
