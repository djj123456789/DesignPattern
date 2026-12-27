package com.example.designpattern.serviceactivator;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）——消息：组件之间传递的唯一载体
 * <p>
 * 职责：把"要办的事"打包成一条消息（类型 + 内容），组件之间不直接互相调用，
 * 只通过消息通道传递消息——这是消息驱动架构的起点。
 * <p>
 * 角色：消息（Message）——模式的数据载体。
 * <p>
 * 类结构：两个字段：type（消息类型，如 ORDER 订单 / NOTIFICATION 通知 / STOP 停止哨兵）
 * 与 content（消息内容）；提供 isStop 判断与 stop 静态工厂。
 * <p>
 * 设计思路：消息带"类型"标签，激活器才能按类型分发（对照消息中间件里的 topic/header）；
 * "停止"也被建模成一条消息（STOP 哨兵），连生命周期控制都走消息通道，组件间始终不直接调用。
 * <p>
 * 适用场景：对照 Spring Integration 的 Message、RabbitMQ/Kafka 的消息体。
 * <p>
 * 通俗理解：消息就是快递包裹——上面贴着面单（类型 + 内容），
 * 寄件人（投递者）只负责把包裹放上分拣线（通道），谁来处理、什么时候处理一概不管。
 */
public class Message {

    /** 消息类型：激活器按它决定交给哪个处理器 */
    private final String type;

    /** 消息内容：业务数据本体 */
    private final String content;

    /**
     * 构造一条消息
     * @param type 消息类型（如 ORDER / NOTIFICATION / STOP）
     * @param content 消息内容
     */
    public Message(String type, String content) {
        this.type = type;
        this.content = content;
    }

    /**
     * 判断是否为停止哨兵消息（激活器收到后结束监听）
     * @return 类型为 STOP 返回 true
     */
    public boolean isStop() {
        return "STOP".equals(type);
    }

    /**
     * 静态工厂：造一条停止哨兵消息
     * @return 停止消息
     */
    public static Message stop() {
        return new Message("STOP", "停止信号");
    }

    /**
     * 获取消息类型
     * @return 类型标签
     */
    public String getType() {
        return type;
    }

    /**
     * 获取消息内容
     * @return 内容
     */
    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "Message{类型=" + type + ", 内容=" + content + "}";
    }
}
