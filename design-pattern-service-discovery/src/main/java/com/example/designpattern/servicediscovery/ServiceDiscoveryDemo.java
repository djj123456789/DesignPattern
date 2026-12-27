package com.example.designpattern.servicediscovery;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——演示客户端：两个实例注册 → 轮询/随机两种负载均衡 → 实例动态上下线
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ServiceRegistry（注册中心）、ServiceProvider（服务提供者实例）、ServiceConsumer（消费者）、RoundRobinLoadBalancer/RandomLoadBalancer（负载均衡策略）等模式角色组装起来跑一遍
 * <p>
 * 意图：完整演一遍"注册 → 发现 → 负载均衡 → 直连"的服务调用链路，
 *      并演示实例动态上下线时消费者零感知、零修改。
 * 类结构：ServiceDiscoveryDemo 扮演编排者（相当于真实系统中的部署平台）：
 *         创建注册中心，启动 user-service 的两个实例进程（8081/8082 各一个），
 *         创建消费者依次用轮询/随机两种负载均衡调用，
 *         再分别演示"按地址摘除"与"进程优雅注销"两种下线方式。
 * 设计思路：演示按"正常扩容 → 两种策略对比 → 故障下线 → 全部下线"组织——
 *         轮询变体输出交替命中（严格轮流），随机变体用固定种子让输出可复现；
 *         最后证明消费者从头到尾只认服务名，地址变化全由注册中心吸收。
 * 适用场景：教学演示，直观感受微服务"动态上线下线、消费者无感知"的核心价值。
 * 运行方式：java com.example.designpattern.servicediscovery.ServiceDiscoveryDemo
 * 通俗理解：看一家连锁店的完整营业故事——两家分店开张先去 114 登记，
 *         顾客按"轮流/抽签"两种习惯挑店消费；一号店突然关门被 114 销号，
 *         顾客照常查号，自然只去还开着的二号店；最后二号店打烊，114 也查无此号了。
 */
public class ServiceDiscoveryDemo {

    /**
     * 程序入口：演示注册、发现、轮询/随机负载均衡、实例动态上线与下线
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 服务注册发现模式（Service Discovery）演示 ==========");
        System.out.println("核心思想：服务实例动态上线下线登记在注册中心（黄页），消费者只认服务名、每次现查现调，无需硬编码地址\n");

        // ---- 场景一：创建注册中心（黄页） ----
        // 演示特征：注册中心是唯一"权威黄页"，服务实例的地址只登记在这里，不进任何消费者代码
        System.out.println("【场景一】创建注册中心（黄页）...");
        ServiceRegistry registry = new ServiceRegistry();

        // ---- 场景二：两个实例进程启动并注册（同一服务扩容成两个实例） ----
        // 演示特征：user-service 启动两个进程（8081、8082），各自 start() 时把名片登记进注册中心——
        //          同一服务名下有多个实例，正是"扩容/多副本"在黄页上的样子
        System.out.println("\n【场景二】启动 user-service 两个实例进程并注册（模拟扩容）...");
        ServiceProvider user8081 = new ServiceProvider("user-service", "127.0.0.1", 8081, registry).start();
        ServiceProvider user8082 = new ServiceProvider("user-service", "127.0.0.1", 8082, registry).start();

        // ---- 场景三：消费者按服务名发现实例列表 ----
        // 演示特征：消费者只报服务名查号（发现），拿到两个实例的名片；地址是"现查"的，代码里没写死
        System.out.println("\n【场景三】消费者（只认注册中心）查号发现 user-service 的实例列表...");
        ServiceConsumer consumer = new ServiceConsumer(registry);
        System.out.println("  [消费者] 发现结果：" + registry.getInstances("user-service"));

        // ---- 场景四：变体一——轮询负载均衡，连调 4 次 ----
        // 演示特征：轮询策略让请求严格轮流命中 8081 → 8082 → 8081 → 8082（均匀分配）
        System.out.println("\n【场景四】变体一（轮询负载均衡）：连调 4 次，请求应交替命中两个实例...");
        for (int i = 1; i <= 4; i++) {
            consumer.callService("user-service", "查询用户第 " + i + " 次");
        }

        // ---- 场景五：变体二——切换随机负载均衡，再调 4 次 ----
        // 演示特征：换"挑号算法"只需 setLoadBalancer 一行，消费流程零改动（策略可插拔）；
        //          随机策略（固定种子）的命中序列没有固定规律，与轮询的严格交替形成对比
        System.out.println("\n【场景五】变体二（随机负载均衡，固定种子可复现）：切换策略后再调 4 次...");
        consumer.setLoadBalancer(new RandomLoadBalancer());
        for (int i = 5; i <= 8; i++) {
            consumer.callService("user-service", "查询用户第 " + i + " 次");
        }

        // ---- 场景六：实例 8081 按地址下线（模拟故障被运维摘除） ----
        // 演示特征：注册中心支持"按地址移除"——运维凭地址直接把故障实例从黄页摘掉，
        //          消费者毫不知情，也不需要任何代码改动
        System.out.println("\n【场景六】实例 8081 故障，按地址从注册中心摘除（下线）...");
        registry.unregisterByNameAddress("user-service", "127.0.0.1:8081");

        // ---- 场景七：消费者再调用（切回轮询），只命中存活实例 ----
        // 演示特征：实例动态下线后，消费者照常查号调用，自动只命中还活着的 8082——
        //          这正是"动态上线下线、消费者无需硬编码地址"的核心价值
        System.out.println("\n【场景七】消费者（切回轮询）再调 2 次，应只命中存活的 8082 实例...");
        consumer.setLoadBalancer(new RoundRobinLoadBalancer());
        consumer.callService("user-service", "查询用户第 9 次");
        consumer.callService("user-service", "查询用户第 10 次");

        // ---- 场景八：最后一个实例优雅下线（进程自己注销） ----
        // 演示特征：进程关闭时 stop() 主动注销（优雅下线）——注册中心黄页清空；
        //          真实框架对照：Eureka 的 deregister、Nacos 的注销、K8s Pod 删除后移出 Endpoints
        System.out.println("\n【场景八】实例 8082 优雅关闭，主动注销（下线）...");
        user8082.stop();

        // ---- 场景九：全部实例下线后消费者调用——得到明确兜底提示 ----
        // 演示特征：黄页查无此号时消费者得到"无可用实例"的明确提示，而不是拿空地址盲目调用
        System.out.println("\n【场景九】全部实例下线后消费者再调用（查无此号的兜底）...");
        System.out.println("  " + consumer.callService("user-service", "查询用户第 11 次"));

        System.out.println("\n==================================================");
        System.out.println("总结：服务实例动态上线下线（注册中心黄页实时更新）；消费者只认服务名，每次现查（发现）");
        System.out.println("      现挑（负载均衡：轮询/随机）现调（直连），代码里没有一个写死的服务地址");
        System.out.println("真实框架对照：Eureka / Nacos / Consul（注册中心）、K8s Service/Endpoints（服务发现与选路）");
    }
}
