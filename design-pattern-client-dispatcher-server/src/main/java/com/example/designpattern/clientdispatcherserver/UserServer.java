package com.example.designpattern.clientdispatcherserver;

/**
 * 【客户端-分派器-服务器模式】（Client-Dispatcher-Server，架构类）——用户服务器：具体服务器，专门处理用户类业务（注册/查询）
 * <p>
 * 意图：在客户端与具体服务器之间插入一个分派器（dispatcher），客户端只认识分派器，
 *      由分派器按服务名定位具体服务器、转发请求并回传结果，客户端与服务器彻底解耦。
 * 角色：具体服务器（Concrete Server）——用户业务的具体实现。
 * 类结构：实现抽象服务器 Server 接口；被分派器 Dispatcher 注册并按 "user" 服务名分发；
 *         自身不认识客户端（客户端只跟分派器说话）。
 * 设计思路：用户业务的所有细节（注册、查询的规则与输出）都封闭在本类，
 *         分派器与客户端只看到统一的 handle()；实例名使同一类可部署多台（变体二集群演示用）。
 * 适用场景：系统中的某一类业务服务。
 * 网关对照：微服务架构里"用户服务"（user-service）就是本类角色的工业实现——
 *         网关把 /user/** 的请求路由给它，服务内部逻辑对网关不可见。
 * 通俗理解：114 总机背后的"客户部门"——只接跟用户相关的电话，别的业务不归它管。
 */
public class UserServer implements Server {

    /** 实例名：区分同一服务的多台实例（集群部署时每台一个名字） */
    private final String instanceName;

    /**
     * 创建用户服务器
     * @param instanceName 实例名，如 "用户服务器-1"（单实例时也可不传，使用默认名）
     */
    public UserServer(String instanceName) {
        this.instanceName = instanceName;
    }

    /**
     * 创建用户服务器（默认实例名）
     */
    public UserServer() {
        this("用户服务器-默认");
    }

    /**
     * 处理用户类请求：支持注册（register）与查询（query）两种业务，其余请求返回不支持提示
     * @param request 客户端发来的请求内容
     * @return 处理结果
     */
    @Override
    public String handle(String request) {
        System.out.println("    [" + instanceName + "] 开始处理用户类请求：" + request);
        String result;
        if (request.startsWith("register")) {
            result = "注册成功：" + request.substring("register".length()).trim();
        } else if (request.startsWith("query")) {
            result = "查询结果：用户「" + request.substring("query".length()).trim() + "」状态正常";
        } else {
            result = "用户服务不支持该请求：" + request;
        }
        System.out.println("    [" + instanceName + "] 处理完毕，结果：" + result);
        return result;
    }
}
