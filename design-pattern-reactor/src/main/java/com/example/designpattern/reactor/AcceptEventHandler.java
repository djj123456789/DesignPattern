package com.example.designpattern.reactor;

/**
 * 【反应器模式】(Reactor，并发模式)——接入事件处理器（AcceptEventHandler）：处理"连接接入"事件
 * 职责：处理 CONNECT 类型事件——打印接入信息（相当于新连接建立成功），并在处理结束后
 *       派发一条后续 READ 事件（相当于"接入后马上读取对方发来的第一段数据"）。
 * 角色：具体处理器（ConcreteHandler）——只认 CONNECT 这一类事件的"前台接待员"。
 * 类结构：实现 EventHandler，持有名字与一个"后续事件派发目标"（Reactor）；
 *         handle() 打印接入信息后，构造一条 READ 事件调 target.dispatch() 重新投递。
 * 设计思路：事件处理中派发新事件是反应器模式的关键能力——处理器自己不做整条业务链，
 *         而是把"下一步"再次丢进队列，事件循环像接力赛一样一棒接一棒地转起来；
 *         这对应 Netty 中 channelActive（接入）回调里主动发起 channel.read()（读取）。
 * 适用场景：TCP 连接接入后自动读取首包、HTTP 握手成功后升级协议等"接入 → 后续动作"链路。
 * 通俗理解：酒店前台接待员——客人（连接）进门，接待员登记好（打印接入），
 *         顺手把"请核对客人证件"的下一张单子（READ 事件）投回前台的单据筐；
 *         他自己不跑腿，办完手上这一单就回岗位等下一位。
 */
public class AcceptEventHandler implements EventHandler {

    /** 处理器名字：打印输出时表明是谁在处理 */
    private final String name;

    /** 后续事件的派发目标：处理完接入后，把"读取"事件投递到这个反应器 */
    private final Reactor target;

    /**
     * 构造接入事件处理器
     *
     * @param name   处理器名字（用于输出）
     * @param target 后续事件要派发到的反应器（单 Reactor 变体里就是它自己，主从变体里是从反应器）
     */
    public AcceptEventHandler(String name, Reactor target) {
        this.name = name;
        this.target = target;
    }

    /**
     * 处理接入事件：打印接入信息，并派发一条后续 READ 事件
     * 演示要点：dispatch 只入队、立即返回，处理器不会被"下一步"卡住——
     *         事件循环转一圈，业务就往前推一步。
     *
     * @param event 接入事件（数据部分为连接标识，如"连接1001-客人张三"）
     */
    @Override
    public void handle(Event event) {
        System.out.println("    [" + name + "] 接入新连接：" + event.getData());
        // 演示特征：事件处理中派发新事件——接入完成后主动发起"读取"，事件循环继续接力
        target.dispatch(new Event(Event.TYPE_READ,
                event.getData() + " 发来问候：你好，我要办理入住"));
    }
}
