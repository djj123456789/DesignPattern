package com.example.designpattern.registry;

/**
 * 【注册表模式】（Registry，架构/持久层常用模式）——用户服务：可被注册的具体服务实现之一
 * <p>
 * 职责：提供"用户相关业务"的具体实现，作为注册表中可登记的对象。
 * <p>
 * 角色：具体服务（Concrete Service）——Service 接口的一个实现类。
 * <p>
 * 类结构：实现 Service 接口，由 Registry 统一登记与持有；
 * 客户端通常不直接 new 本类，而是从注册表按名查找获得，
 * 体现了注册表对"服务在哪创建、何时创建"等细节的隐藏。
 * <p>
 * 设计思路：把具体业务封装成独立类并实现统一接口，
 * 注册表登记的是接口类型；将来想换成"从数据库读用户的实现"时，
 * 只需改注册表登记的那一行代码，客户端代码完全不受影响。
 * <p>
 * 适用场景：企业应用中某一类业务能力的封装；
 * 对应 Spring 中 @Service 注解的 Bean、微服务体系中某个具体的微服务。
 * <p>
 * 通俗理解：小区登记本上登记的"快递员小李"——他具体干什么（送快递）由他自己完成，
 * 门卫只按"快递员"这栏记下他；你报"小李"，门卫就能把他叫来。
 */
public class UserService implements Service {

    /**
     * 获取服务名称：返回本服务的登记名，供注册表作为键使用
     * @return 服务名称，固定为 "UserService"
     */
    @Override
    public String getName() {
        return "UserService";
    }

    /**
     * 执行用户业务：打印一行提示，模拟真实的业务处理过程
     */
    @Override
    public void execute() {
        System.out.println("  [UserService] 正在执行用户业务：查询用户列表...");
    }
}
