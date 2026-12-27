package com.example.designpattern.sidecar;

/**
 * 【边车模式】（Sidecar，云原生架构类）——主应用服务：只干业务（处理订单），不感知任何边车
 * <p>
 * 意图：主应用保持纯粹——业务代码里没有一行日志、监控等横切关注点
 *      （横切关注点：每个功能都要沾一点、却跟核心业务没直接关系的活，如日志/监控/限流）代码，
 *      那些活全部交给挂在旁边的边车（Sidecar，白话：摩托车旁边的边斗）去做。
 * 角色：主应用（Main Application / App Service）——边车模式的业务核心，模式里的"摩托车"。
 * 类结构：只暴露 handleOrder() 一个业务方法，内部只打印业务过程并模拟业务耗时；
 *         被 SidecarContainer 调用，对 LogSidecar/MetricSidecar 的存在一无所知。
 * 设计思路：业务与横切分离——传统做法把"记日志、算耗时"直接写进业务方法，
 *         导致业务代码与治理代码缠绕（你中有我、我中有你，改谁都怕碰坏谁）；
 *         边车模式让主应用连一行横切代码都不含，纯粹、好测试、好替换。
 * 适用场景：微服务中拆出来的纯业务服务（订单/支付等核心服务），治理能力全部交给边车；
 *         真实框架对照：K8s Pod 里主容器跑业务，Envoy/Istio 边车容器代理流量。
 * 通俗理解：本类就是摩托车——只管往前跑（处理订单），后视镜、里程表、行车记录仪
 *         全装在边斗里，驾驶员（业务代码）从头到尾不操心那些装备。
 */
public class AppService {

    /**
     * 处理订单：主应用唯一的业务动作（不含任何日志/监控等横切代码）
     * @param request 订单请求内容，如 "订单 1001（金额 99.9 元）"
     * @return 订单处理结果
     */
    public String handleOrder(String request) {
        System.out.println("    [主应用 AppService] 处理业务：" + request + " ...");
        try {
            Thread.sleep(100); // 模拟真实业务耗时（如查库、调支付），让监控边车的耗时统计有内容可记
        } catch (InterruptedException e) {
            // 教学演示不涉及中断场景；恢复中断标记是处理 InterruptedException 的标准姿势
            Thread.currentThread().interrupt();
        }
        return "订单已受理：" + request;
    }
}
