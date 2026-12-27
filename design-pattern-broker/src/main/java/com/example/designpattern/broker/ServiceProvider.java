package com.example.designpattern.broker;

/**
 * 【代理架构模式】（Broker，架构类）——服务提供者契约：凡是能提供服务的组件，都必须实现"执行请求并返回响应"这一个动作
 * <p>
 * 意图：客户端与服务端彼此不认识，双方都只与中央代理（Broker，白话：中介/经纪人）通信，
 *      由代理负责按服务名路由（白话：按名字分派，把请求送到对应的服务手里）并转发请求与响应。
 * 角色：服务提供者契约（Service Provider Interface）——代理架构的通信标准，所有服务端都按它说话。
 * 类结构：被 UserServer/OrderServer/PayServer 三个具体服务实现；
 *         它们统一注册进 Broker 的注册表（Map&lt;String, ServiceProvider&gt;），
 *         由 Broker 调用 execute() 完成请求转发。
 * 设计思路：把"提供服务"抽象成一个接口（约定类必须提供哪些方法的合同），
 *         这样 Broker 的注册表只需要面向接口编程（只依赖接口类型，不依赖任何具体服务类），
 *         无论以后新增多少个服务，Broker 转发代码一行都不用改。
 * 适用场景：消息中间件的服务契约（RabbitMQ 的消费者、Kafka 的 Handler 都实现统一的处理接口）、
 *          RPC 框架（远程调用框架：像调用本地方法一样调用别的机器上的方法）的服务端暴露、
 *          CORBA（老牌分布式对象标准）中的对象请求代理体系。
 * 通俗理解：本接口就是"中介挂牌登记表"上的那一栏——不管你是卖房、租房还是卖车位，
 *         只要想通过中介做生意，就必须承诺"客户来了我能接待并给出答复"（execute）。
 *         中介不需要懂你具体怎么服务，只要按同一个标准喊一声就行。
 */
public interface ServiceProvider {

    /**
     * 执行服务请求并返回响应（代理架构中服务端对外的唯一动作）
     * @param request 客户端发来的请求内容（由 Broker 原样转发过来）
     * @return 服务的处理结果字符串（由 Broker 原样回传给客户端）
     */
    String execute(String request);
}
