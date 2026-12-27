package com.example.designpattern.serviceactivator;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）——通知处理器：处理通知类消息的具体业务逻辑
 * <p>
 * 职责：收到通知消息后执行"发送通知"业务（打印发送动作与当前线程名）；
 * 与订单处理器配合演示"按消息类型路由到不同处理器"的变体。
 * <p>
 * 角色：具体处理器（Concrete Processor）——Processor 契约的实现之二。
 * <p>
 * 类结构：实现 Processor 接口，被 ServiceActivator 注册为 NOTIFICATION 类型处理器后自动调用；
 * 与 OrderProcessor 互不感知，各自处理各自类型的消息。
 * <p>
 * 设计思路：不同类型消息配不同处理器——激活器只按"类型 → 处理器"的注册表分发，
 * 不关心每个处理器具体做什么；新增消息类型 = 新增处理器 + 注册一行，激活器零改动。
 * <p>
 * 适用场景：对照 Spring Integration 的 router 端点（按消息头路由到不同服务）。
 * <p>
 * 通俗理解：分拣场里负责"易碎品区"的分拣员——和生鲜区的分拣员各管一摊，
 * 传送带旁的感应器按面单上的"类型"把包裹自动推到对应的人手边。
 */
public class NotificationProcessor implements Processor {

    /**
     * 处理通知消息：打印发送动作与执行线程名
     * @param message 通知消息
     */
    @Override
    public void process(Message message) {
        System.out.println("    [通知处理器] 发送通知：" + message.getContent()
                + "（在后台线程 " + Thread.currentThread().getName() + " 上执行）");
    }
}
