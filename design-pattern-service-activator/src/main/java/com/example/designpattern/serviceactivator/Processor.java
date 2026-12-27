package com.example.designpattern.serviceactivator;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）——处理器契约：被激活器自动触发的业务处理逻辑
 * <p>
 * 职责：声明"处理一条消息"的统一契约；处理器不主动去"取"消息，
 * 而是被激活器在消息到达时自动调用（这就是"服务激活"二字的含义——服务由消息自动激活）。
 * <p>
 * 角色：处理器（Processor / Service）——真正干活的业务逻辑。
 * <p>
 * 类结构：被 OrderProcessor / NotificationProcessor 实现，由 ServiceActivator 注册并自动调用。
 * <p>
 * 设计思路：处理器只关心"拿到消息怎么处理"，不关心消息从哪来、何时来——
 * 激活器负责"触发"、处理器负责"干活"，职责分离；
 * 新增业务只需新增处理器并注册，通道与激活器零改动。
 * <p>
 * 适用场景：对照 Spring Integration 的 service-activator 端点、消息中间件的消费者。
 * <p>
 * 通俗理解：处理器就是分拣场里的分拣员——不用自己盯着传送带，
 * 包裹滑到手边（被激活器自动调用）就动手处理，干完继续等下一个。
 */
public interface Processor {

    /**
     * 处理一条消息：由激活器在消息到达时自动调用
     * @param message 待处理的消息
     */
    void process(Message message);
}
