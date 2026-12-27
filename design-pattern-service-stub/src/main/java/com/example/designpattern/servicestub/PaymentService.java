package com.example.designpattern.servicestub;

/**
 * 【服务桩模式】(Service Stub,架构类)——支付服务契约:真实实现与桩实现共同遵守的接口
 * 角色:服务契约(Service Contract)——本模式三大角色之一,真实服务与桩服务都是它的实现。
 * 类结构:声明 pay(amount) 返回交易结果描述;被 RealPaymentService(真实实现)、
 *         StubPaymentService(固定桩)、ConfigurableStubPaymentService(可配置桩)实现,
 *         被 Client 以接口类型持有(面向接口编程,白话:代码只依赖接口不依赖具体类,具体类可随意换)。
 * 设计思路:外部依赖(支付网关)往往是开发进度中最不可控的一环——未部署、要收费、可能慢;
 *         先把"支付"抽象成接口,联调阶段用桩顶替,业务代码照常开发;
 *         网关上线后换回真实实现,客户端零改动(依赖倒置:高层业务不依赖低层网关,都依赖接口)。
 * 适用场景:Dubbo 的本地存根(stub 属性:远程服务未就绪时本地拦截)、
 *         WireMock(起一个假 HTTP 服务返回预设响应)、Mockito(单测里模拟接口)都是"替身"思想的不同形态。
 * 通俗理解:工地验收用样板间——购房合同(接口)只写"三室两厅"(pay 方法),
 *         真楼(真实网关)还没盖好前,先拿样板间(桩)让客户看效果(联调),
 *         真楼交付后无缝替换,客户签的合同一个字不用改。
 */
public interface PaymentService {

    /**
     * 执行支付:统一的服务契约,真实实现与桩实现都必须遵守
     * @param amount 支付金额(元)
     * @return 支付结果描述(真实实现返回网关流水号,桩返回固定预置结果)
     */
    String pay(int amount);
}
