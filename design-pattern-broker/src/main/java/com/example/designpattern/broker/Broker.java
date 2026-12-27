package com.example.designpattern.broker;

import java.util.HashMap;
import java.util.Map;

/**
 * 【代理架构模式】（Broker，架构类）——代理：全系统的消息中转站，持有服务注册表并按服务名路由转发请求
 * <p>
 * 意图：让客户端与服务端彼此不认识——服务端到 Broker 登记（注册），客户端把请求交给
 *      Broker 并指明服务名，Broker 查注册表（登记簿：记录了"哪个名字对应哪个服务"的表）
 *      找到对应服务后转发请求、回传响应。
 * 角色：代理（Broker）——代理架构的核心角色，也是模式名本身。
 * 类结构：持有注册表 Map&lt;String, ServiceProvider&gt;（服务名 → 服务提供者）；
 *         register() 供服务端登记，forward() 供客户端调服务；
 *         被客户端 Client 与各服务端协作使用，自身不产生业务数据。
 * 设计思路：把"服务在哪、谁在提供服务"的知识集中到 Broker 一处——
 *         客户端只认识 Broker 和服务名，服务端只认识 Broker，双方彻底解耦（谁也看不见谁）；
 *         转发前后各打印一行日志，模拟消息中转站"收到消息 → 分派 → 收回执"的完整过程；
 *         注册表让新增服务变成"注册一行"，Broker 代码零修改。
 * 与代理模式（Proxy，对象级）对比：代理模式是一个"替身对象"，客户端以为自己在跟真身说话，
 *         替身控制对单个真身的访问（如延迟加载、权限校验）；
 *         而 Broker 是架构级中转站，面向多个服务做按名路由与消息中转，客户端明确知道自己在跟"中介"说话。
 * 适用场景：消息中间件（RabbitMQ 的 Exchange 按路由键分派、Kafka 的 Broker 按 Topic 分派）、
 *          RPC 注册中心 + 总线、CORBA 的对象请求代理（ORB：老牌分布式标准里的"万能中介"）。
 * 通俗理解：本类就是房产中介——买卖双方不直接见面，卖房的把房源登记给中介（register），
 *         买房的报个需求给中介（forward 带上服务名），中介翻登记簿牵线、来回传话（转发请求与响应），
 *         成交后双方甚至不知道对方姓甚名谁。
 */
public class Broker {

    /** 注册表：服务名 → 服务提供者（服务端上线时到此登记，客户端调服务时按名字来查） */
    private final Map<String, ServiceProvider> registry = new HashMap<String, ServiceProvider>();

    /**
     * 注册服务：服务端上线时把自己的名字与实现登记进注册表
     * @param name     服务名（客户端调用时使用的名字，如 "user"）
     * @param provider 服务提供者实现（如 UserServer 实例）
     */
    public void register(String name, ServiceProvider provider) {
        registry.put(name, provider);
        System.out.println("[Broker] 注册服务：" + name + " → " + provider.getClass().getSimpleName());
    }

    /**
     * 转发请求：代理架构的核心动作——按服务名查注册表，把请求转给对应服务并把响应回传给调用方
     * <p>
     * 转发前后各打印一行日志，模拟消息中转站完整的一次"收消息 → 分派 → 收回执"过程；
     * 若服务名未注册，则返回未命中的提示（模拟中转站查无此人）。
     *
     * @param name    目标服务名（如 "user"）
     * @param request 客户端请求内容（原样转交给服务端）
     * @return 服务端的响应；服务名未注册时返回 Broker 的"查无此服务"提示
     */
    public String forward(String name, String request) {
        System.out.println("[Broker] 转发前：收到客户端请求（服务名=" + name + "，请求=" + request + "）");
        // 查注册表：按服务名找对应服务提供者（白话——翻登记簿找人）
        ServiceProvider provider = registry.get(name);
        if (provider == null) {
            return "服务 [" + name + "] 未在 Broker 注册，转发失败（登记簿里查无此服务）";
        }
        // 中转：把请求交给找到的服务处理——Broker 不产业务数据，只做"牵线传话"
        System.out.println("[Broker] 转发中：路由到 " + provider.getClass().getSimpleName() + " 处理...");
        String response = provider.execute(request);
        // 回传：把服务端的响应带回给调用方（白话——把话原样捎回去）
        System.out.println("[Broker] 转发后：收到响应，回传给客户端...");
        return response;
    }
}
