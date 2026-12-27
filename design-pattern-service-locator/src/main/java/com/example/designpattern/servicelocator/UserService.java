package com.example.designpattern.servicelocator;

/**
 * 【服务定位器模式】（Service Locator，J2EE 模式）——用户服务：提供用户相关的具体业务能力
 * 意图：提供用户相关的具体业务能力。
 * 角色：具体服务（Concrete Service）/业务对象——定位器管理的可执行组件。
 *
 * 类结构：
 * - 实现 Service 接口，由服务定位器 ServiceLocator 在缓存未命中时创建并缓存；
 * - 客户端经定位器按名获取本类实例后调用，从不直接 new UserService()；
 *   位于分层架构中的业务服务层。
 *
 * 设计思路：把具体业务能力封装成独立服务组件，通过定位器统一注册与发现，
 * 解决"客户端直接依赖具体实现、服务分散各处难以统一管理"的痛点。
 *
 * 适用场景：用户模块的业务服务；
 * 类似 Spring 容器中注册的 @Service Bean、JNDI 中注册的远程 EJB。
 *
 * 通俗理解:把本模式比作"114 查号台"——本类就是在查号台登记过的一家"搬家公司":
 * getName() 是它报给查号台的登记名"UserService"(好比"搬家公司"这个名号),
 * execute() 则是真的上门干活(处理用户业务)。
 * 客户要搬家时不自己满大街找,而是打 114 问"搬家公司"的号码,由查号台(ServiceLocator)
 * 按登记名把本类找出来;同一个登记名查多少次,联系上的都是同一家搬家公司。
 */
public class UserService implements Service {

    /**
     * 返回服务名称：服务定位器以它作为缓存键与查找名
     * @return 本服务在定位器中的注册名 "UserService"
     */
    @Override
    public String getName() {
        return "UserService";
    }

    /**
     * 执行用户服务：模拟处理用户业务
     */
    @Override
    public void execute() {
        System.out.println("执行 UserService：处理用户业务");
    }
}
