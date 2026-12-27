package com.example.designpattern.apigateway;

/**
 * 【API 网关模式】（API Gateway，架构类）——后端微服务：订单服务，负责按用户 id 查询订单信息
 * 意图：为所有客户端请求提供统一入口，后端服务只干自己的业务，认证、限流等公共逻辑全收敛在网关。
 * 角色：后端微服务（MicroService）的具体实现——订单服务。
 * 类结构：实现 MicroService 接口，由 ApiGateway 通过 registerRoute("/order", ...) 注册进路由表，
 *         被网关 handle() 路由转发调用；与 UserService 互不感知（微服务独立部署、独立演进）。
 * 设计思路：订单服务只实现“查订单”这一件业务；它与用户服务的异同点（都实现 MicroService 契约、
 *         各干各的活）正是微服务“独立小服务、统一契约”的缩影——网关眼里它们没有区别，
 *         都是路由表里的一个条目（统一对待：网关用同一套逻辑管理所有后端服务）。
 * 适用场景：微服务架构中的订单域服务；单体架构里订单模块的查询逻辑本质相同。
 * 通俗理解：商场的“订单柜台”——只负责查订单；柜台之间互不打扰，都由总服务台（网关）统一分派。
 */
public class OrderService implements MicroService {

    /**
     * 查询订单信息（网关转发来的请求在这里被真正处理）
     * @param request 请求参数，如 "userId=1001"
     * @return 订单信息字符串
     */
    @Override
    public String handle(String request) {
        return "【订单服务】按 " + request + " 查询 → 命中订单：NO.20260823001（华为手机 × 1，已发货）";
    }
}
