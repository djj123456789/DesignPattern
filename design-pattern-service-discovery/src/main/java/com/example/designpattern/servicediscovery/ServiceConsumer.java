package com.example.designpattern.servicediscovery;

import java.util.List;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——消费者：只认识注册中心，查号（发现）→ 按策略挑号（负载均衡）→ 直连调用
 * <p>
 * 意图：消费者代码里不硬编码任何服务地址——每次调用前先到注册中心查号（发现），
 *      从在线实例列表里按负载均衡策略挑一个，再凭地址直连调用；
 *      实例怎么变（上线/下线/扩容），消费者代码都不用改。
 * 角色：服务消费者（Service Consumer）——发现并调用服务的一方。
 * 类结构：只持有注册中心引用与一个负载均衡策略（默认轮询，可用 setLoadBalancer 切换）；
 *         callService() 完成"发现 → 挑选 → 直连"三步；被 ServiceDiscoveryDemo 编排演示。
 * 设计思路：消费流程固定三步走，其中"挑号算法"可插拔（变体一：轮询；变体二：随机）；
 *         消费者面向 ServiceInstance 名片与 LoadBalancer 接口编程，
 *         服务实例增删由注册中心吸收，消费者完全无感知（动态上线下线）。
 * 适用场景：微服务间调用——Feign + 负载均衡的消费方（Spring Cloud 中 Feign 客户端
 *         每次调用都先从注册中心拉取实例列表再挑一个发起调用）、Dubbo 的消费者。
 * 通俗理解：本类就是那位"每次去消费前都打 114 查号"的顾客——先查号（发现），
 *         再按自己的习惯（轮询/随机）挑一家分店（负载均衡），然后直接打过去（直连调用）；
 *         分店开张关张他都不用记号码本，每次现查，永远打得通活着的分店。
 */
public class ServiceConsumer {

    /** 注册中心引用：消费者唯一认识的"查号台"（消费者不记任何服务地址） */
    private final ServiceRegistry registry;

    /** 当前负载均衡策略：默认轮询，运行时可切换（可插拔） */
    private LoadBalancer loadBalancer;

    /**
     * 构造消费者：绑定注册中心，默认使用轮询负载均衡
     * @param registry 消费者要使用的注册中心（查号台）
     */
    public ServiceConsumer(ServiceRegistry registry) {
        this.registry = registry;
        this.loadBalancer = new RoundRobinLoadBalancer(); // 默认轮询：请求均匀轮流打到各实例
    }

    /**
     * 切换负载均衡策略（可插拔：换"挑号算法"不动消费流程）
     * @param loadBalancer 新的负载均衡策略（如 RandomLoadBalancer）
     */
    public void setLoadBalancer(LoadBalancer loadBalancer) {
        this.loadBalancer = loadBalancer;
        System.out.println("  [消费者] 切换负载均衡策略为：" + loadBalancer.getClass().getSimpleName());
    }

    /**
     * 调用服务：发现（查号）→ 负载均衡（挑号）→ 直连调用（打电话），三步一气呵成
     * @param serviceName 要调用的服务名（如 "user-service"）
     * @param request     请求内容
     * @return 被选中实例的处理结果；当前无在线实例时返回调用失败的提示
     */
    public String callService(String serviceName, String request) {
        // 第一步：发现——到注册中心查号，拿当前在线的实例列表（动态上线下线都在这里被吸收）
        List<ServiceInstance> instances = registry.getInstances(serviceName);
        System.out.println("  [消费者] 查号（发现）：" + serviceName + " 当前在线实例 → " + instances);
        if (instances.isEmpty()) {
            // 兜底：所有实例都已下线时给出明确提示，消费者不会拿到空结果而不知所措
            return "[消费者] 调用失败：服务 [" + serviceName + "] 当前无可用实例（注册中心里已查无此号）";
        }
        // 第二步：负载均衡——按当前策略从列表里挑一个实例（轮询/随机可切换）
        ServiceInstance chosen = loadBalancer.select(instances);
        System.out.println("  [消费者] 负载均衡（" + loadBalancer.getClass().getSimpleName()
                + "）选中实例：" + chosen + "，发起直连调用...");
        // 第三步：直连调用——凭名片地址"拨号"到实例背后的进程（地址从注册中心现拿，代码里没写死）
        String response = chosen.invoke(request);
        System.out.println("  [消费者] 收到响应：" + response);
        return response;
    }
}
