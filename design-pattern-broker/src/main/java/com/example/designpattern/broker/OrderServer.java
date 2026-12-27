package com.example.designpattern.broker;

/**
 * 【代理架构模式】（Broker，架构类）——订单服务：具体服务提供者，只认识代理 Broker，不认识任何客户端
 * <p>
 * 意图：与 UserServer 同理——订单服务与客户端彻底解耦，只负责处理 Broker 转发来的订单请求。
 * 角色：具体服务提供者（Concrete Service Provider）——代理架构中另一个干业务活的服务端。
 * 类结构：实现 ServiceProvider 契约，被注册进 Broker 的注册表；
 *         Broker.forward() 会把以 "order" 为服务名的请求路由到本类 execute() 处理。
 * 设计思路：多个具体服务（UserServer/OrderServer/PayServer）地位平等、互不相识，
 *         都挂在 Broker 名下等活——这正是代理架构"服务即插即用"的基础：
 *         每新增一个服务，只多一个实现类 + 一次注册，不牵连任何已有代码。
 * 适用场景：电商系统中订单、库存、物流等多服务之间的异步解耦通信（经消息中间件中转）。
 * 通俗理解：本类就是中介挂牌的另一位"卖房房东"（卖的是商铺）——同样不见买家，
 *         中介带话过来就接待，带话回去就答复，自己只管商铺那摊业务。
 */
public class OrderServer implements ServiceProvider {

    /**
     * 处理订单服务请求（客户端经由 Broker 转发而来）
     * @param request 请求内容，如 "创建订单 orderId=9001"
     * @return 订单服务的处理结果：模拟写入订单库后返回订单受理信息
     */
    @Override
    public String execute(String request) {
        System.out.println("        [OrderServer] 收到转发的请求：" + request + "，正在写入订单表...");
        return "订单已受理：orderId=9001，金额=99.9 元，状态=待支付（由 OrderServer 提供）";
    }
}
