package com.example.designpattern.servicediscovery;

import java.util.List;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——负载均衡策略契约：从多个在线实例中挑一个来服务本次请求
 * <p>
 * 意图：同一服务常有多个实例在线（扩容/多副本），每次调用挑哪个？
 *      把这个"挑选算法"抽象成接口，消费者可以随时更换挑选策略（策略可变、调用方式不变）。
 * 角色：负载均衡策略契约（Load Balancing Strategy）——注册发现模式的选路环节。
 * 类结构：被 RoundRobinLoadBalancer（变体一：轮询）与 RandomLoadBalancer（变体二：随机）实现；
 *         被 ServiceConsumer 持有并调用 select()。
 * 设计思路：把"挑实例"从消费者中抽出来独立成策略——消费者只负责"查号 + 按策略挑号 + 打电话"，
 *         挑号算法换起来一行 set 即可，消费者代码不用改（与策略模式思想相通：算法族可互换）。
 * 适用场景：客户端负载均衡——Spring Cloud LoadBalancer（Spring Cloud 的负载均衡器）、
 *         Ribbon（Netflix 的老牌客户端负载均衡）、Dubbo 的多种负载均衡策略（随机/轮询/加权等）。
 * 通俗理解：本接口就是"今天去哪家分店"的挑店规则——同一品牌开了好几家分店（多个实例），
 *         可以轮流去（轮询），也可以抽签去（随机）；规则随便换，顾客去消费的动作不变。
 */
public interface LoadBalancer {

    /**
     * 从实例列表中挑出一个实例来服务本次请求
     * @param instances 当前在线的实例列表（非空，由调用方保证）
     * @return 被选中的实例
     */
    ServiceInstance select(List<ServiceInstance> instances);
}
