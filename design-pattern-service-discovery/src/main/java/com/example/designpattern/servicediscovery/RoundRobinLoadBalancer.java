package com.example.designpattern.servicediscovery;

import java.util.List;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——负载均衡变体一：轮询（Round Robin，白话：排排坐、轮流来）
 * <p>
 * 意图：让请求在多个实例之间均匀轮流分配——第一次给实例 1、第二次给实例 2……
 *      转到末尾再从实例 1 开始，每个实例被命中的机会完全均等。
 * 角色：具体负载均衡策略（轮询）——本模块的负载均衡变体一。
 * 类结构：持有一个计数器 current，select() 用取模（求余数）算法轮流取值；
 *         被 ServiceConsumer 通过 setLoadBalancer() 装配使用。
 * 设计思路：计数器 + 取模是最简单且绝对均匀的分发算法（第 n 次调用命中第 n%个数 个实例）；
 *         select() 加 synchronized（同步锁：同一时刻只允许一个线程进入）保证多线程调用时
 *         计数器读改写（读-改-写：先读出旧值、加一、再写回，中间被打断就会乱）也是原子安全的。
 * 适用场景：实例性能一致的场景（每个实例一样能干，轮流用最公平）；
 *         真实框架对照：Nginx 默认的 round-robin 策略、Ribbon 的 RoundRobinRule。
 * 通俗理解：本策略就是"轮流去分店"——今天去一号店、明天去二号店、后天再回一号店，
 *         谁都不偏袒，一年下来每家店去的次数一样多。
 */
public class RoundRobinLoadBalancer implements LoadBalancer {

    /** 轮询计数器：每选一次加一，用它除以实例个数取余，确定本次轮到谁 */
    private int current = 0;

    /**
     * 轮询挑选：按计数器取模轮流返回实例
     * @param instances 当前在线的实例列表（非空，由调用方保证）
     * @return 本次轮到的实例（多次连续调用会依次命中每个实例再从头循环）
     */
    @Override
    public synchronized ServiceInstance select(List<ServiceInstance> instances) {
        // 取模轮询：current % 个数 的结果在 0..个数-1 之间循环，实现"轮流来"
        ServiceInstance chosen = instances.get(current % instances.size());
        current++; // 计数器前进一格，下次轮到下一个实例
        return chosen;
    }
}
