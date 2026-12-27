package com.example.designpattern.servicediscovery;

import java.util.List;
import java.util.Random;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——负载均衡变体二：随机（Random，白话：抽签，抽到谁就是谁）
 * <p>
 * 意图：每次调用从在线实例中随机挑一个——与轮询的"严格轮流"不同，随机策略的
 *      命中序列没有固定规律，单个请求落在哪个实例上不可预测。
 * 角色：具体负载均衡策略（随机）——本模块的负载均衡变体二。
 * 类结构：持有一个 java.util.Random，select() 用 nextInt() 在实例下标范围内抽签；
 *         被 ServiceConsumer 通过 setLoadBalancer() 装配使用。
 * 设计思路：用 JDK 的 Random 生成 [0, 个数) 的随机下标完成挑选；
 *         演示用固定种子（42）初始化——同一段随机序列每次运行都相同，
 *         便于初学者复现观察输出（生产环境请用无参构造，让序列真正随机）。
 * 适用场景：实例性能不一致、希望打散请求分布的场景；
 *         真实框架对照：Ribbon 的 RandomRule、Dubbo 的 RandomLoadBalance（带权重的随机）。
 * 通俗理解：本策略就是"抽签去分店"——把几家分店写成纸条扔进罐子里，每次去之前抽一张，
 *         抽到哪家去哪家；连续两次抽到同一家也完全可能，不像轮询那样死板地轮流。
 */
public class RandomLoadBalancer implements LoadBalancer {

    /** 随机数发生器：固定种子 42，让演示输出每次运行都一致、可复现 */
    private final Random random = new Random(42L);

    /**
     * 随机挑选：在实例下标范围内抽签
     * @param instances 当前在线的实例列表（非空，由调用方保证）
     * @return 被抽中的实例（序列由固定种子决定，同一次演示可复现）
     */
    @Override
    public ServiceInstance select(List<ServiceInstance> instances) {
        // nextInt(个数) 生成 [0, 个数) 的随机下标：抽到几就是第几个实例
        int index = random.nextInt(instances.size());
        return instances.get(index);
    }
}
