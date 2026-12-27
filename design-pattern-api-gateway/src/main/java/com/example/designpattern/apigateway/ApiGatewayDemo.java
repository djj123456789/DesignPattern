package com.example.designpattern.apigateway;

/**
 * 【API 网关模式】（API Gateway，架构类）——演示客户端：对比“直连后端”与“统一走网关”，逐项演示认证、限流、路由、聚合
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 UserService/OrderService（后端服务）、ApiGateway（网关）等模式角色组装起来跑一遍
 * 类结构：ApiGatewayDemo 扮演客户端（Client）：场景一中直接创建 UserService/OrderService 并调用（无网关，变体对比），
 *         场景二起创建 ApiGateway、注册路由，所有请求改走网关 handle()/aggregateUserOrders()。
 * 设计思路：演示按“先对比、再逐特性”组织——（1）先演示没有网关时客户端直连后端的痛点（要认识每个服务、公共逻辑无处安放）；
 *         （2）再建网关注册路由；（3）依次演示网关四大职责：路由转发、统一认证、统一限流、结果聚合，
 *         每一步输出都印证“统一入口”这一核心思想。
 * 适用场景：教学演示，直观感受微服务架构中网关统一入口的价值。
 * 运行方式：java com.example.designpattern.apigateway.ApiGatewayDemo
 * 通俗理解：先体验顾客“挨个柜台直闯”的麻烦，再体验“总服务台一站搞定”的省心。
 */
public class ApiGatewayDemo {

    /**
     * 程序入口：先演示无网关直连后端的痛点，再演示网关统一入口的四大职责（路由、认证、限流、聚合）
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== API 网关模式（API Gateway）演示 ==========");
        System.out.println("核心思想：客户端只认网关一个入口，认证/限流/路由/聚合全在网关做\n");

        // ---- 场景一：变体对比——没有网关，客户端直连后端微服务 ----
        // 演示特征：无网关时客户端必须自己认识每个后端服务的地址（此处直接 new 出服务对象），
        //          认证、限流等公共逻辑要么每个服务各写一遍，要么客户端自己想办法——后端一多就失控
        System.out.println("【场景一】变体对比：没有网关，客户端直连后端微服务（自己认识每个服务的地址）...");
        UserService directUser = new UserService();
        OrderService directOrder = new OrderService();
        System.out.println("  直连用户服务 → " + directUser.handle("id=1001"));
        System.out.println("  直连订单服务 → " + directOrder.handle("userId=1001"));
        System.out.println("  痛点：客户端要记住每个服务地址；认证/限流每个服务要各写一遍（或客户端自己扛）；服务扩容后客户端全要改\n");

        // ---- 场景二：初始化网关并注册路由（路由表是网关的“分派指南”） ----
        // 演示特征：路由表把“路径前缀 → 后端服务”集中管理起来，客户端从此只认识网关这一个入口
        System.out.println("【场景二】初始化网关，注册路由表（客户端以后只认识网关）...");
        ApiGateway gateway = new ApiGateway();
        gateway.registerRoute("/user", new UserService());   // 以 /user 开头的请求 → 用户服务
        gateway.registerRoute("/order", new OrderService()); // 以 /order 开头的请求 → 订单服务

        // ---- 场景三：单服务路由——带合法令牌的请求按路径分派 ----
        // 演示特征：请求只写路径，由网关查路由表决定转给哪个后端——客户端不关心后端是谁、在哪（路由转发）
        System.out.println("\n【场景三】单服务路由：客户端请求 /user/1001，网关按路径分派...");
        System.out.println("  " + gateway.handle("token=ok;/user/1001"));

        // ---- 场景四：单服务路由——同一条请求换个路径，自动分派到另一个服务 ----
        // 演示特征：同一个入口、同样的调用方式，路径不同后端服务就不同——“一个门进，多个柜台接”
        System.out.println("\n【场景四】单服务路由：客户端请求 /order/1001，网关改派订单服务...");
        System.out.println("  " + gateway.handle("token=ok;/order/1001"));

        // ---- 场景五：统一认证——未带令牌的请求被网关直接拦截 ----
        // 演示特征：认证写在网关一处，所有后端服务天然受保护——非法请求根本没机会触达后端（统一认证）
        System.out.println("\n【场景五】统一认证：未带令牌的请求被网关拦截（后端服务根本收不到）...");
        System.out.println("  " + gateway.handle("no-token;/user/1001"));

        // ---- 场景六：统一限流——请求量超过阈值被网关拒绝 ----
        // 演示特征：网关为所有后端服务统一挡流量，超量请求在网关层就被拒绝，后端服务不会被打垮（统一限流）
        System.out.println("\n【场景六】统一限流：连续请求触发网关限流（阈值 3 次）...");
        System.out.println("  " + gateway.handle("token=ok;/user/1001"));   // 第 3 次：仍在阈值内，放行
        System.out.println("  " + gateway.handle("token=ok;/order/1001"));  // 第 4 次：超过阈值，被限流拒绝

        // ---- 场景七：结果聚合——一次调用合并两个后端服务的结果 ----
        // 演示特征：客户端只发一次请求，网关在服务端内部调用户服务+订单服务并把结果合并返回（聚合），
        //          原本“查用户再查订单”两次网络往返压缩成一次，减少客户端请求次数
        System.out.println("\n【场景七】结果聚合：一次调用同时请求用户服务+订单服务，合并答复...");
        System.out.println(gateway.aggregateUserOrders("1001"));

        System.out.println("\n==================================================");
        System.out.println("总结：客户端只认网关（一个门）；认证、限流、路由、聚合（统一治理）全在网关做；后端微服务专心干活");
    }
}
