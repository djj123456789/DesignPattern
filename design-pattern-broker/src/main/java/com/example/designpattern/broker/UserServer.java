package com.example.designpattern.broker;

/**
 * 【代理架构模式】（Broker，架构类）——用户服务：具体服务提供者，只认识代理 Broker，不认识任何客户端
 * <p>
 * 意图：服务端与客户端解耦（白话：两边拆开、谁也不依赖谁）——用户服务不知道
 *      客户端是谁、在哪，它只负责"有人把请求转过来，我就处理并给出答复"。
 * 角色：具体服务提供者（Concrete Service Provider）——代理架构中真正干业务活的服务端。
 * 类结构：实现 ServiceProvider 契约，被注册进 Broker 的注册表；
 *         Broker.forward() 会把以 "user" 为服务名的请求路由到本类 execute() 处理。
 * 设计思路：服务端完全不持有客户端引用，也不持有 Broker 引用之外的任何通信对象——
 *         它只对外暴露 execute() 一个入口，由 Broker 统一"牵线"。
 *         服务端只关心业务本身，谁来调用、怎么找到自己，一概不操心。
 * 适用场景：消息队列中的消费者（只处理队列送来的消息，不知道生产者是谁）、
 *          微服务中的下游服务（只处理上游经网关/总线转发来的请求）。
 * 通俗理解：本类就是中介挂牌的一位"卖房房东"——他不见买房人，也不问谁来看房；
 *         中介带话（转发请求）过来，他按约接待、给个答复（返回响应）就行。
 */
public class UserServer implements ServiceProvider {

    /**
     * 处理用户服务请求（客户端经由 Broker 转发而来）
     * @param request 请求内容，如 "查询用户 uid=1001"
     * @return 用户服务的处理结果：模拟查询数据库后返回一条用户信息
     */
    @Override
    public String execute(String request) {
        System.out.println("        [UserServer] 收到转发的请求：" + request + "，正在查询用户表...");
        return "用户信息：uid=1001，姓名=张三，等级=VIP3（由 UserServer 提供）";
    }
}
