package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——默认通道：未注册类型的兜底去处
 * 职责：handle() 接收所有路由表查不到的消息（未注册类型），打印"转入人工处理"——
 *      保证任何消息都有去处，绝不卡在传送带上或凭空消失。
 * 角色：默认通道（DefaultHandler）——路由表的"兜底格口"。
 * 类结构：实现 MessageHandler 接口，被 MessageRouter 在类型未注册时调用。
 * 设计思路：兜底设计——路由规则永远不可能覆盖全部消息类型（新业务随时出现），
 *         与其让未知消息被丢弃或报错，不如统一转入默认通道人工介入，
 *         这是消息系统可靠性的重要一环。
 * 适用场景：消息路由的兜底通道。对照：Spring Integration 路由器未匹配时的
 *         default-output-channel（默认输出通道）、快递分拣机的人工处理格口。
 * 通俗理解：快递分拣机上的"人工处理"格口——面单上没见过的新类型，统一滑进去，
 *         由人工拆开看看到底该送去哪。
 */
public class DefaultHandler implements MessageHandler {

    /**
     * 兜底处理未知类型消息
     *
     * @param message 未注册类型的消息
     */
    @Override
    public void handle(Message message) {
        System.out.println("    [默认通道] 收到未注册类型的消息: " + message + " → 转入人工处理(兜底, 绝不丢弃)");
    }
}
