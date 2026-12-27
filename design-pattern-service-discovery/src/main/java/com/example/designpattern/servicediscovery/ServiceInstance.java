package com.example.designpattern.servicediscovery;

/**
 * 【服务注册发现模式】（Service Discovery，云原生架构类）——服务实例：一个服务进程在网络中的"名片"（名称 + 地址 + 端口）
 * <p>
 * 意图：把"一个正在运行的服务"抽象成一张名片——消费者拿到名片（地址 + 端口）
 *      就能按图索骥找到服务进程；注册中心登记的、消费者发现的，都是这张名片。
 * 角色：服务实例（Service Instance）——注册中心登记表中的一条记录，模式的"货物"。
 * 类结构：不可变对象（所有字段 final，创建后不能改），字段为服务名、地址、端口，
 *         另持 owner（该实例背后真实运行的服务进程，仅用于模拟"按地址直连调用"）；
 *         被 ServiceProvider 启动时创建并注册进 ServiceRegistry，被 ServiceConsumer 发现并 invoke()。
 * 设计思路：实例与进程分离——实例是"元数据"（描述数据的数据，这里指描述服务在哪的信息），
 *         进程是"干活的人"；注册中心只存元数据，消费者拿元数据去直连进程。
 *         owner 字段是教学模拟：真实世界里消费者凭 IP:端口走网络调用远程进程，
 *         本演示进程都在一个 JVM 里，就用 owner 引用扮演"拨号直连"。
 * 适用场景：Eureka/Nacos/Consul 注册中心里登记的每一条服务信息（服务名 + IP + 端口）、
 *         K8s 中 Service 背后的每个 Pod 地址（Endpoints）。
 * 通俗理解：本类就是 114 查号台登记的那条"商户名片"——名称（user-service）、
 *         地址（127.0.0.1）、电话分机（8081），查号人拿到名片就能直接打过去。
 */
public class ServiceInstance {

    /** 服务名：同一服务的多个实例共用同一个名字（如 user-service 扩容出两个实例） */
    private final String name;

    /** 地址：实例所在机器的 IP 或主机名 */
    private final String address;

    /** 端口：实例对外提供服务的端口号 */
    private final int port;

    /** 实例背后真实运行的服务进程（教学模拟：扮演"按地址拨号直连到的那台进程"） */
    private final ServiceProvider owner;

    /**
     * 构造一张服务实例名片
     * @param name    服务名
     * @param address 服务地址（IP 或主机名）
     * @param port    服务端口
     * @param owner   该实例背后的服务进程（用于模拟消费者直连调用）
     */
    public ServiceInstance(String name, String address, int port, ServiceProvider owner) {
        this.name = name;
        this.address = address;
        this.port = port;
        this.owner = owner;
    }

    /**
     * 获取服务名
     * @return 服务名（如 "user-service"）
     */
    public String getName() {
        return name;
    }

    /**
     * 获取地址
     * @return 地址（如 "127.0.0.1"）
     */
    public String getAddress() {
        return address;
    }

    /**
     * 获取端口
     * @return 端口号（如 8081）
     */
    public int getPort() {
        return port;
    }

    /**
     * 拼接"地址:端口"，注册中心"按地址移除"与日志打印统一用它标识一个实例
     * @return 形如 "127.0.0.1:8081" 的地址串
     */
    public String getAddressPort() {
        return address + ":" + port;
    }

    /**
     * 调用本实例：模拟消费者"按地址拨号直连"到该实例所在的服务进程并发出请求
     * @param request 消费者发来的请求内容
     * @return 该实例背后服务进程的处理结果
     */
    public String invoke(String request) {
        // 委托：实例只是"名片"，真正干活的是名片背后 owner 指向的服务进程
        return owner.serve(request);
    }

    /**
     * 名片式字符串表示
     * @return 形如 "user-service@127.0.0.1:8081" 的实例描述
     */
    @Override
    public String toString() {
        return name + "@" + getAddressPort();
    }
}
