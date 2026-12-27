package com.example.designpattern.servicediscovery;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——服务提供方：一个服务进程的生命周期模拟（启动登记 → 运行供调 → 关闭注销）
 * <p>
 * 意图：模拟一个真实服务进程的完整生命周期——启动时到注册中心登记（注册），
 *      运行期间响应消费者的直连调用，关闭时从注册中心摘除自己（注销/下线）。
 * 角色：服务提供方（Service Provider）——提供业务能力、主动注册注销的服务进程。
 * 类结构：持有自己的实例名片（ServiceInstance）与注册中心引用；
 *         start() 创建名片并登记，serve() 模拟业务处理，stop() 优雅下线；
 *         被 ServiceDiscoveryDemo 编排，与 ServiceRegistry/ServiceConsumer 协作。
 * 设计思路：把"上线下线"做成显式动作——注册与注销都发生在进程边界（启动/关闭），
 *         这正是注册发现模式的关键：地址不再写死在消费者代码里，而是随进程生死动态进出黄页。
 * 适用场景：微服务进程的启动注册/优雅下线（Eureka 的 register/deregister、Nacos 的心跳续约与注销）、
 *         K8s Pod 的 Readiness 探针通过后加入 Endpoints。
 * 通俗理解：本类就是一位商家——开门营业先去 114 登记号码（start/register），
 *         营业中顾客打电话来就接单（serve），打烊时去 114 销号（stop/unregister）；
 *         销号之后顾客再打这个号就查不到了。
 */
public class ServiceProvider {

    /** 服务名：本进程所属的服务（同服务的多个进程共用一名，扩容时每个新进程都是新的 ServiceProvider） */
    private final String serviceName;

    /** 本进程所在地址（IP 或主机名） */
    private final String address;

    /** 本进程对外服务端口 */
    private final int port;

    /** 注册中心引用：启动时去登记、关闭时去注销，都找它 */
    private final ServiceRegistry registry;

    /** 本进程的实例名片：start() 时创建，登记进注册中心的就是它 */
    private ServiceInstance instance;

    /**
     * 构造一个服务进程（此时进程还没启动，不能对外服务）
     * @param serviceName 服务名（如 "user-service"）
     * @param address     本进程地址（如 "127.0.0.1"）
     * @param port        本进程端口（如 8081）
     * @param registry    要登记到的注册中心
     */
    public ServiceProvider(String serviceName, String address, int port, ServiceRegistry registry) {
        this.serviceName = serviceName;
        this.address = address;
        this.port = port;
        this.registry = registry;
    }

    /**
     * 启动进程：创建实例名片并到注册中心登记（注册）
     * @return 本进程（便于链式调用，如演示中直接 new 完就 start）
     */
    public ServiceProvider start() {
        System.out.println("  [" + serviceName + "@" + address + ":" + port + "] 进程启动，向注册中心登记...");
        instance = new ServiceInstance(serviceName, address, port, this);
        registry.register(instance); // 注册：上线必先登记，消费者才能查得到
        return this;
    }

    /**
     * 提供服务：运行期间响应消费者的直连调用（模拟真实业务处理）
     * @param request 消费者发来的请求内容
     * @return 本进程的处理结果（带上自身地址，让调用者看清是谁在响应）
     */
    public String serve(String request) {
        return "[" + serviceName + "@" + address + ":" + port + "] 已处理请求 \"" + request
                + "\" → 处理成功（由 " + getAddressPort() + " 响应）";
    }

    /**
     * 优雅关闭：从注册中心摘除自己（注销/下线），此后消费者不再查得到本进程
     */
    public void stop() {
        if (instance != null) {
            System.out.println("  [" + instance + "] 进程关闭，向注册中心注销...");
            registry.unregister(instance); // 注销：下线必先摘除，消费者才不会打到已死的地址
            instance = null;
        }
    }

    /**
     * 获取本进程的实例名片（未启动时为 null）
     * @return 实例名片
     */
    public ServiceInstance getInstance() {
        return instance;
    }

    /**
     * 获取本进程地址端口串
     * @return 形如 "127.0.0.1:8081" 的地址串
     */
    public String getAddressPort() {
        return address + ":" + port;
    }
}
