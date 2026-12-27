package com.example.designpattern.broker;

/**
 * 【代理架构模式】（Broker，架构类）——支付服务：演示"新增服务只需注册、不改任何既有代码"而加入的具体服务提供者
 * <p>
 * 意图：证明代理架构的扩展性——系统要新增一个"支付服务"时，只需新写本类并到
 *      Broker 注册一条记录，Broker 与 Client（客户端）的代码一行都不用改（开闭原则：扩展开放、修改关闭）。
 * 角色：具体服务提供者（Concrete Service Provider）——代理架构中后加入的服务端。
 * 类结构：实现 ServiceProvider 契约；在 BrokerDemo 的演示后期被注册进 Broker 注册表，
 *         随即就能被客户端调用——与 UserServer/OrderServer 完全平等。
 * 设计思路：让"新增服务"变成"新增一个类 + 注册一行"的纯增量操作：
 *         不修改 Broker（转发逻辑面向接口编程）、不修改 Client（只认服务名）、
 *         不修改已有服务——这是代理架构相比"客户端直连服务"的直观优势。
 * 适用场景：平台类系统持续接入新业务方、消息中间件接入新消费者组等"常加服务"的场景。
 * 通俗理解：本类就是中介那里"后挂牌"的新房东——别的房东不用搬家、中介不用换门面、
 *         看房人不用换中介，新房东照样通过同一个中介正常交易。
 */
public class PayServer implements ServiceProvider {

    /**
     * 处理支付服务请求（客户端经由 Broker 转发而来）
     * @param request 请求内容，如 "支付订单 orderId=9001"
     * @return 支付服务的处理结果：模拟扣款成功后返回支付凭证
     */
    @Override
    public String execute(String request) {
        System.out.println("        [PayServer] 收到转发的请求：" + request + "，正在调用支付渠道扣款...");
        return "支付成功：交易号 TXN20260823，已扣款 99.9 元（由 PayServer 提供）";
    }
}
