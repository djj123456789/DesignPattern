package com.example.designpattern.apigateway;

/**
 * 【API 网关模式】（API Gateway，架构类）——后端微服务：用户服务，负责按 id 查询用户信息
 * 意图：为所有客户端请求提供统一入口，后端服务只干自己的业务，认证、限流等公共逻辑全收敛在网关。
 * 角色：后端微服务（MicroService）的具体实现——用户服务。
 * 类结构：实现 MicroService 接口，由 ApiGateway 通过 registerRoute("/user", ...) 注册进路由表，
 *         被网关 handle() 路由转发调用；本服务不感知调用方是客户端还是网关——统一入口带来的解耦。
 * 设计思路：服务里只有“查用户”这一件业务，不含任何认证、限流代码——横切逻辑（每个服务都要做的通用逻辑，
 *         如安全检查、流量控制）全部收敛到网关，服务保持单一职责（一个类只干一件事）；
 *         服务的部署地址、内部实现等细节对客户端完全不可见（服务隔离）。
 * 适用场景：微服务架构中的用户域服务；单体架构（一个大系统不分拆、所有功能一个应用）里用户模块的
 *         Controller 做的事本质上一样，只是网关模式下它躲到了统一入口之后。
 * 通俗理解：商场的“用户柜台”——只负责查用户资料；顾客从哪个门进来、验没验会员卡，
 *         那是总服务台（网关）的事，柜台不操心。
 */
public class UserService implements MicroService {

    /**
     * 查询用户信息（网关转发来的请求在这里被真正处理）
     * @param request 请求参数，如 "id=1001"
     * @return 用户信息字符串
     */
    @Override
    public String handle(String request) {
        return "【用户服务】按 " + request + " 查询 → 命中用户：张三（金牌会员，余额 5200 元）";
    }
}
