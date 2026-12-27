package com.example.designpattern.servicelocator;

/**
 * 【服务定位器模式】（Service Locator，J2EE 模式）——支付服务：提供支付相关的具体业务能力
 * 意图：提供支付相关的具体业务能力。
 * 角色：具体服务（Concrete Service）/业务对象——定位器管理的可执行组件。
 *
 * 类结构：
 * - 实现 Service 接口，与 UserService/OrderService 同构；由演示类在 main 中先经
 *   ServiceLocator.register 注册（放入缓存），之后客户端再按名定位获取；
 *   客户端从不直接 new PaymentService()，位于分层架构中的业务服务层。
 *
 * 设计思路：把具体业务能力封装成独立服务组件，通过定位器统一注册与发现——服务多一个
 * 支付服务，Service 接口与 ServiceLocator 的查找结构（先查缓存、未命中才创建）完全
 * 不变，只需新增本类并注册，验证"服务多一个，定位器结构不变"（开闭原则：对扩展开放、
 * 对修改关闭）。
 *
 * 适用场景：支付模块的业务服务；
 * 类似 Spring 容器中注册的 @Service Bean、JNDI 中注册的远程 EJB。
 *
 * 通俗理解:把本模式比作"114 查号台"——本类就是新到查号台登记的一家"支付公司":
 * getName() 是它报给查号台的登记名"PaymentService"(好比"支付公司"这个名号),
 * execute() 则是真的受理转账付款(处理支付业务)。
 * 查号台(ServiceLocator)本本上多记一行就行,接线流程、查号规矩一个字都不用改。
 */
public class PaymentService implements Service {

    /**
     * 返回服务名称：服务定位器以它作为缓存键与查找名
     * @return 本服务在定位器中的注册名 "PaymentService"
     */
    @Override
    public String getName() {
        return "PaymentService";
    }

    /**
     * 执行支付服务：模拟处理支付业务
     */
    @Override
    public void execute() {
        System.out.println("执行 PaymentService：处理支付业务");
    }
}
