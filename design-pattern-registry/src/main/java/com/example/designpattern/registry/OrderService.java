package com.example.designpattern.registry;

/**
 * 【注册表模式】（Registry，架构/持久层常用模式）——订单服务：可被注册的具体服务实现之一
 * <p>
 * 职责：提供"订单相关业务"的具体实现，作为注册表中可登记的另一个对象。
 * <p>
 * 角色：具体服务（Concrete Service）——Service 接口的另一个实现类。
 * <p>
 * 类结构：与 UserService 平行，实现 Service 接口，由 Registry 统一登记与持有；
 * 两个实现类对外都是 Service 类型，客户端按名区分它们。
 * <p>
 * 设计思路：与 UserService 成对出现，演示注册表可以同时管理多个不同种类的服务，
 * 且每个服务都以"名字"作为唯一区分——这正是"登记簿"能容纳多个条目的意义。
 * <p>
 * 适用场景：企业应用中与用户服务并列的另一类业务能力封装；
 * 对应 Spring 中另一个 @Service 注解的 Bean。
 * <p>
 * 通俗理解：同一个登记本上记着的"送水工小王"——和"快递员小李"各占一行，
 * 你要找谁就报谁的名字，两人互不干扰。
 */
public class OrderService implements Service {

    /**
     * 获取服务名称：返回本服务的登记名，供注册表作为键使用
     * @return 服务名称，固定为 "OrderService"
     */
    @Override
    public String getName() {
        return "OrderService";
    }

    /**
     * 执行订单业务：打印一行提示，模拟真实的业务处理过程
     */
    @Override
    public void execute() {
        System.out.println("  [OrderService] 正在执行订单业务：生成订单报表...");
    }
}
