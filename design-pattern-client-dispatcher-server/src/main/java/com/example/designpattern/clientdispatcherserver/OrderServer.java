package com.example.designpattern.clientdispatcherserver;

/**
 * 【客户端-分派器-服务器模式】（Client-Dispatcher-Server，架构类）——订单服务器：具体服务器，专门处理订单类业务（下单/取消）
 * <p>
 * 意图：在客户端与具体服务器之间插入一个分派器（dispatcher），客户端只认识分派器，
 *      由分派器按服务名定位具体服务器、转发请求并回传结果，客户端与服务器彻底解耦。
 * 角色：具体服务器（Concrete Server）——订单业务的具体实现。
 * 类结构：实现抽象服务器 Server 接口；被分派器 Dispatcher 注册并按 "order" 服务名分发；
 *         与用户服务器 UserServer 并列，证明"新增一类服务"只需新增一个实现类。
 * 设计思路：与 UserServer 结构完全对称——同样的接口、同样的"不认识客户端"，
 *         这是本模式的关键价值：客户端与分派器看到的永远是统一的 Server 契约，
 *         服务类型可以不断扩充（这就是开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：系统中的某一类业务服务。
 * 网关对照：微服务架构里"订单服务"（order-service）就是本类角色的工业实现——
 *         网关把 /order/** 的请求路由给它，与用户服务并行存在、互不感知。
 * 通俗理解：114 总机背后的"订单部门"——只接跟订单相关的电话，客户的事归客户部门。
 */
public class OrderServer implements Server {

    /** 实例名：区分同一服务的多台实例 */
    private final String instanceName;

    /**
     * 创建订单服务器
     * @param instanceName 实例名，如 "订单服务器-1"
     */
    public OrderServer(String instanceName) {
        this.instanceName = instanceName;
    }

    /**
     * 创建订单服务器（默认实例名）
     */
    public OrderServer() {
        this("订单服务器-默认");
    }

    /**
     * 处理订单类请求：支持下单（create）与取消（cancel）两种业务，其余请求返回不支持提示
     * @param request 客户端发来的请求内容
     * @return 处理结果
     */
    @Override
    public String handle(String request) {
        System.out.println("    [" + instanceName + "] 开始处理订单类请求：" + request);
        String result;
        if (request.startsWith("create")) {
            result = "下单成功：" + request.substring("create".length()).trim();
        } else if (request.startsWith("cancel")) {
            result = "取消成功：" + request.substring("cancel".length()).trim();
        } else {
            result = "订单服务不支持该请求：" + request;
        }
        System.out.println("    [" + instanceName + "] 处理完毕，结果：" + result);
        return result;
    }
}
