package com.example.designpattern.serviceactivator;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）——订单处理器：处理订单类消息的具体业务逻辑
 * <p>
 * 职责：收到订单消息后执行"订单处理"业务（打印处理动作与当前线程名，
 * 证明处理发生在激活器后台线程上，而不是投递方的主线程上）。
 * <p>
 * 角色：具体处理器（Concrete Processor）——Processor 契约的实现之一。
 * <p>
 * 类结构：实现 Processor 接口，被 ServiceActivator 注册（作为默认处理器或 ORDER 类型处理器）后自动调用。
 * <p>
 * 设计思路：业务细节封闭在本类内，通道与激活器完全不知道"订单"是什么；
 * 打印线程名是为了直观演示"消息一到就被后台线程自动处理，投递方主线程不受影响"。
 * <p>
 * 适用场景：对照实际项目里 Spring Integration 配置的订单服务端点。
 * <p>
 * 通俗理解：快递分拣场里负责"生鲜区"的分拣员——生鲜包裹滑到手边就按流程处理，
 * 别的区（其他类型消息）的包裹不归他管。
 */
public class OrderProcessor implements Processor {

    /**
     * 处理订单消息：打印处理动作与执行线程名
     * @param message 订单消息
     */
    @Override
    public void process(Message message) {
        System.out.println("    [订单处理器] 处理订单消息：" + message.getContent()
                + "（在后台线程 " + Thread.currentThread().getName() + " 上执行）");
    }
}
