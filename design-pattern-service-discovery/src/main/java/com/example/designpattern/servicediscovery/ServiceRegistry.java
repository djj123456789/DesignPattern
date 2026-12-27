package com.example.designpattern.servicediscovery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——注册中心：全系统的"黄页"，登记所有在线服务实例并对外提供查号（发现）
 * <p>
 * 意图：把"服务实例在哪"这个易变信息从消费者代码里抽出来，集中登记到注册中心——
 *      服务实例上线下线只改黄页，消费者每次调服务前查号，永远拿到最新地址。
 * 角色：注册中心（Service Registry）——服务注册发现模式的核心角色。
 * 类结构：持有登记表 Map&lt;String, List&lt;ServiceInstance&gt;&gt;（服务名 → 该服务的实例列表）；
 *         register() 登记实例、unregister() 摘除实例（支持按实例、按地址两种方式）、
 *         getInstances() 查号返回实例列表；被 ServiceProvider 与 ServiceConsumer 协作使用。
 * 设计思路：登记表用"服务名 → 列表"结构，天然支持一个服务同时有多个实例（扩容/多副本）；
 *         消费者只按服务名查号，不用知道具体地址，实例增删对消费者透明；
 *         单机演示用 HashMap 即可，真实注册中心（Eureka/Nacos/Consul）还会加心跳续约、集群同步等机制。
 * 适用场景：微服务架构的服务治理枢纽——Eureka（Netflix 开源的注册中心）、
 *         Nacos（阿里开源，注册中心 + 配置中心一体）、Consul、K8s 的 Service/Endpoints 机制。
 * 通俗理解：本类就是 114 查号台——商户开张先来登记号码（register），歇业来销号（unregister），
 *         顾客打电话来查号（getInstances）；号码簿始终是最新状态，顾客永远打不错电话。
 */
public class ServiceRegistry {

    /** 登记表：服务名 → 该服务所有在线实例的名片列表（同一服务可以有多个实例，列表即"扩容后的全部地址"） */
    private final Map<String, List<ServiceInstance>> instancesByName = new HashMap<String, List<ServiceInstance>>();

    /**
     * 登记实例：服务进程上线时把实例名片登记进黄页（注册）
     * @param instance 要登记的服务实例
     */
    public void register(ServiceInstance instance) {
        List<ServiceInstance> list = instancesByName.get(instance.getName());
        if (list == null) {
            // 该服务名下还没有实例：新开一页号码簿
            list = new ArrayList<ServiceInstance>();
            instancesByName.put(instance.getName(), list);
        }
        list.add(instance);
        System.out.println("  [注册中心] 登记实例：" + instance + "（" + instance.getName() + " 现有 " + list.size() + " 个实例）");
    }

    /**
     * 摘除实例：把实例名片从黄页中移除（下线）
     * @param instance 要摘除的服务实例（按对象身份移除）
     */
    public void unregister(ServiceInstance instance) {
        List<ServiceInstance> list = instancesByName.get(instance.getName());
        if (list != null && list.remove(instance)) {
            System.out.println("  [注册中心] 摘除实例：" + instance + "（" + instance.getName() + " 剩余 " + list.size() + " 个实例）");
            if (list.isEmpty()) {
                instancesByName.remove(instance.getName()); // 该服务已无实例：整页撕掉，保持黄页干净
            }
        } else {
            System.out.println("  [注册中心] 摘除失败：" + instance + " 未登记在册");
        }
    }

    /**
     * 按地址摘除实例：模拟"某台机器故障，运维凭地址从黄页中移除"的下线方式（按地址移除）
     * @param name    服务名
     * @param address 地址串，形如 "127.0.0.1:8081"（与 getAddressPort() 的格式一致）
     */
    public void unregisterByNameAddress(String name, String address) {
        List<ServiceInstance> list = instancesByName.get(name);
        if (list == null) {
            System.out.println("  [注册中心] 摘除失败：服务 [" + name + "] 未登记在册");
            return;
        }
        Iterator<ServiceInstance> it = list.iterator();
        while (it.hasNext()) {
            ServiceInstance instance = it.next();
            if (instance.getAddressPort().equals(address)) {
                it.remove();
                System.out.println("  [注册中心] 按地址摘除实例：" + instance + "（" + name + " 剩余 " + list.size() + " 个实例）");
                if (list.isEmpty()) {
                    instancesByName.remove(name);
                }
                return;
            }
        }
        System.out.println("  [注册中心] 摘除失败：服务 [" + name + "] 下没有地址为 " + address + " 的实例");
    }

    /**
     * 查号（发现）：按服务名返回当前所有在线实例的名片列表
     * @param name 服务名
     * @return 该服务当前在线实例的列表（复制一份返回，防止外部修改黄页原件；无实例时返回空列表而非 null）
     */
    public List<ServiceInstance> getInstances(String name) {
        List<ServiceInstance> list = instancesByName.get(name);
        if (list == null || list.isEmpty()) {
            return new ArrayList<ServiceInstance>(); // 返回空列表而非 null，调用方无需判空
        }
        return new ArrayList<ServiceInstance>(list); // 返回副本：消费者拿到的是一份快照，改它不影响黄页
    }
}
