package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——消息：被路由的对象，带类型标签与内容
 * 职责：消息的载体——type 字段是"路由依据"（相当于快递面单上的目的地类型），content 是业务数据。
 * 角色：消息（Message）——路由的数据对象，模式各角色都围绕它协作。
 * 类结构：被 MessageRouter 读取 type 决定去向，被 MessageHandler 的实现类消费；本模块中由
 *         MessageRouterDemo 构造订单、支付、未知三类消息演示路由。
 * 设计思路：把"路由依据"做成消息自身的显式字段（type），路由器只需读标签查表分发，
 *         不必解析消息内容——这与现实消息中间件在消息头（Header）里放路由键的做法一致。
 * 适用场景：消息队列、事件总线、企业集成（EAI：把企业内部多套系统打通的技术）中的消息载体。
 *         对照：Spring Integration 的 Message&lt;T&gt; 泛型消息（T 为载荷、头信息携带路由键）、
 *         Kafka 消息的 key（用于分区路由）、JMS（Java 消息服务规范）消息的 JMSType 属性。
 * 通俗理解：快递包裹上的面单——面单上的"目的地类型"（路由依据）决定包裹滑向哪个格口，
 *         包裹里装什么（内容）分拣机根本不拆开看。
 */
public class Message {

    /** 消息类型：路由的依据（快递面单上的目的地类型） */
    private final String type;
    /** 消息内容：业务数据（包裹里装的东西） */
    private final String content;

    /**
     * 构造消息
     *
     * @param type    消息类型（路由依据）
     * @param content 消息内容（业务数据）
     */
    public Message(String type, String content) {
        this.type = type;
        this.content = content;
    }

    /**
     * 获取消息类型（路由器读它查表分发）
     *
     * @return 消息类型
     */
    public String getType() {
        return type;
    }

    /**
     * 获取消息内容（目的地处理器读它干活）
     *
     * @return 消息内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 可读形式：演示打印用
     *
     * @return "类型=xx, 内容=xx" 形式的字符串
     */
    @Override
    public String toString() {
        return "类型=" + type + ", 内容=" + content;
    }
}
