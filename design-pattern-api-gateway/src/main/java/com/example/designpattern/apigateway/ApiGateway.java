package com.example.designpattern.apigateway;

import java.util.HashMap;
import java.util.Map;

/**
 * 【API 网关模式】（API Gateway，架构类）——网关：所有客户端请求的统一入口，集中做认证、限流、路由转发与结果聚合
 * 意图：为所有客户端请求提供唯一入口，由网关统一完成认证、限流、路由、聚合等公共职责，
 *      客户端只认识网关，后端服务对客户端隐身。
 * 角色：网关（Gateway）——整个系统的“唯一大门”，API 网关模式的核心角色。
 * 类结构：持路由表 Map&lt;String, MicroService&gt;（请求路径前缀 → 后端微服务），registerRoute() 注册路由；
 *         handle() 严格按“认证 → 限流 → 路由转发”三步处理每条请求；aggregateUserOrders() 完成多服务结果聚合；
 *         被客户端 ApiGatewayDemo 调用，内部把请求转发给 UserService/OrderService 两个后端微服务。
 * 设计思路：把“每个请求都要做的公共逻辑”（认证、限流）从各个后端服务中抽出来，只写在网关一处——
 *         后端服务专注业务，网关专注治理，职责各归其位（关注点分离：各管各的，谁也别操心谁）；
 *         路由表让“路径 → 服务”的对应关系集中可配置，新增后端服务只需注册一条路由，网关代码零修改（开闭原则）；
 *         聚合把客户端“查用户再查订单”的多次往返压缩成一次调用，减少网络开销与客户端复杂度。
 * 适用场景：微服务架构的统一入口；任何“对外一个门面、对内多个服务”的系统。
 * Spring 对照：Spring Cloud Gateway（Spring 官方网关，基于 WebFlux 响应式）、Netflix Zuul（老牌网关）、
 *             Kong/Nginx 等网关产品做的是同一件事：统一入口 + 路由转发 + 过滤器链（认证、限流、日志都做成过滤器）。
 * 通俗理解：商场总服务台——所有顾客先到总台（网关），总台先验会员卡（认证）、控制排队人数（限流），
 *         再按需求分派到各柜台（路由），还能顺路把几个柜台的结果合并答复（聚合）；
 *         顾客只认识总台，柜台在哪、谁在值班，顾客一概不知。
 */
public class ApiGateway {

    /** 路由表：请求路径前缀 → 后端服务（路径以 /user 开头转给用户服务，/order 开头转给订单服务） */
    private final Map<String, MicroService> routes = new HashMap<String, MicroService>();

    /** 限流计数器：模拟“每个请求计数、超过阈值拒绝”的最简单限流（限流：限制请求量，保护后端不被冲垮） */
    private int requestCount = 0;

    /** 限流阈值：超过该次数的请求会被网关直接拒绝（生产中用令牌桶/滑动窗口等算法，这里用计数器演示思想） */
    private static final int MAX_REQUESTS = 3;

    /**
     * 注册一条路由：把请求路径前缀与后端服务绑定（路由表是网关的“分派指南”）
     * @param path    请求路径前缀，如 "/user"（以该前缀开头的请求都转给对应服务）
     * @param service 后端微服务，如 UserService
     */
    public void registerRoute(String path, MicroService service) {
        routes.put(path, service);
        System.out.println("【网关】注册路由：" + path + "/** → " + service.getClass().getSimpleName());
    }

    /**
     * 处理一条客户端请求：严格按“认证 → 限流 → 路由转发”三步执行（网关职责的集中体现）
     * 认证与限流都在路由之前——不合法、超量的请求根本到不了后端服务，后端得到天然保护。
     *
     * @param request 客户端请求字符串，格式 "token=ok;/user/1001"：
     *                ";" 前模拟请求头中的访问令牌（令牌：证明“我是合法用户”的凭证），
     *                含 "token=ok" 表示带合法令牌，否则视为未带令牌；";" 后为请求路径（路由的依据）
     * @return 处理结果：认证失败/被限流/路由未命中时返回网关的拒绝信息，否则返回后端服务的业务结果
     */
    public String handle(String request) {
        // 第一步：统一认证（白话——先验明正身，再放行）：所有请求都要过这一关，后端服务不用各自再查一遍
        if (!request.contains("token=ok")) {
            return "【网关】认证失败：请求未携带合法令牌，已拦截（认证统一在网关做，请求未到达后端）";
        }
        // 第二步：统一限流（白话——控制同时进店的人数，防止柜台被冲垮）：用计数器模拟最简单的限流算法
        requestCount++;
        if (requestCount > MAX_REQUESTS) {
            return "【网关】触发限流：请求量已达上限 " + MAX_REQUESTS + " 次，本请求被拒绝（保护后端不被过量请求压垮）";
        }
        // 第三步：路由转发（白话——按需求分派到对应柜台）：从请求中取出路径，到路由表里找对应服务
        String path = request.substring(request.indexOf(';') + 1);
        for (Map.Entry<String, MicroService> entry : routes.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                System.out.println("【网关】路由转发：路径 " + path + " → " + entry.getValue().getClass().getSimpleName());
                // 委托：网关自己不产业务数据，把请求转发给后端服务并原样带回结果
                return entry.getValue().handle(path);
            }
        }
        return "【网关】404：路径 " + path + " 没有匹配的后端服务（路由表中无此路径）";
    }

    /**
     * 聚合请求：一次调用同时请求用户服务与订单服务，并把两个结果合并返回
     * 意义：没有聚合时，客户端要“查用户、再查订单”发两次请求；聚合后客户端只发一次请求，
     *      网关在服务端内部调多个服务、合并结果（聚合：把多个后端服务的多次调用合并成一次），减少网络往返次数。
     *
     * @param userId 用户 id（聚合时把它同时传给用户服务与订单服务）
     * @return 聚合后的结果字符串，包含用户信息与订单信息两部分
     */
    public String aggregateUserOrders(String userId) {
        System.out.println("【网关】聚合请求：一次调用同时请求用户服务与订单服务...");
        MicroService userService = routes.get("/user");
        MicroService orderService = routes.get("/order");
        if (userService == null || orderService == null) {
            return "【网关】聚合失败：路由表中缺少 /user 或 /order 服务，请先注册路由";
        }
        String userInfo = userService.handle("id=" + userId);
        String orderInfo = orderService.handle("userId=" + userId);
        return "【网关】聚合结果合并：\n  " + userInfo + "\n  " + orderInfo;
    }
}
