package com.example.designpattern.broker;

/**
 * 【代理架构模式】（Broker，架构类）——客户端：只持有 Broker 一个引用，调服务一律报"服务名 + 请求"，不认识任何服务端
 * <p>
 * 意图：客户端的通信对象从"每一个服务端"收敛到"只此一个 Broker"——
 *      想调哪个服务就报哪个服务名，服务端是谁、在哪、有几个，客户端一概不知也不关心。
 * 角色：客户端（Client）——代理架构中的请求发起方。
 * 类结构：只持有 Broker 引用（构造时注入），callService() 内部仅做"报名字、交请求、收响应"；
 *         被 BrokerDemo 调用，与 UserServer/OrderServer/PayServer 零直接接触。
 * 设计思路：把"找服务"这件事外包给 Broker——客户端代码里只有服务名这种稳定信息，
 *         没有任何服务端地址、对象等易变信息；
 *         因此服务端扩容、换人、下线，客户端代码都不需要改动（解耦的直接收益）。
 * 适用场景：消息中间件的生产者（只把消息发到队列/主题，不管谁消费）、
 *          经总线/网关调下游的微服务调用方。
 * 通俗理解：本类就是"只找中介、不找房东"的买房人——想买房报"住宅"、想租铺报"商铺"，
 *         中介自然去联系对应的房东；房东换人、涨价，买房人这边一个字都不用改。
 */
public class Client {

    /** 客户端唯一认识的通信对象：Broker（服务端全躲在 Broker 身后） */
    private final Broker broker;

    /**
     * 构造客户端：注入 Broker（客户端从出生起就只依赖代理，不依赖任何具体服务）
     * @param broker 客户端要使用的中央代理
     */
    public Client(Broker broker) {
        this.broker = broker;
    }

    /**
     * 调用服务：报出服务名与请求，交给 Broker 转发，自己只等响应
     * @param serviceName 目标服务名（如 "user"）
     * @param request     请求内容（如 "查询用户 uid=1001"）
     * @return Broker 回传的服务响应
     */
    public String callService(String serviceName, String request) {
        System.out.println("[Client] 发起调用：服务名=" + serviceName + "，请求=" + request + "（服务端在哪？不关心，交给 Broker 就行）");
        // 委托：客户端不自己找服务，把请求连同服务名一起甩给 Broker 中转
        return broker.forward(serviceName, request);
    }
}
