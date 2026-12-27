package com.example.designpattern.servicelocator;

/**
 * 【服务定位器模式】（Service Locator，J2EE 模式）模式演示：按名取服务两次，验证缓存命中返回同实例
 * 意图：演示"首次查找创建并缓存、二次查找命中缓存返回同一实例"的完整过程。
 *
 * 类结构：
 * - 角色：客户端 Client（演示入口）——只依赖服务接口 Service 与服务定位器 ServiceLocator，
 *   全程不 new 具体服务、不关心服务在何处创建，体现服务发现的透明性。
 *
 * 设计思路：用两次同名查找对比实例引用（==），直观验证缓存的单例复用效果；
 * 模拟真实场景中"每次业务请求都通过定位器获取服务"的调用方式。
 *
 * 适用场景：理解 JNDI、Spring 容器等服务发现与缓存机制的入门演示。
 * 运行方式：java com.example.designpattern.servicelocator.ServiceLocatorDemo
 *
 * 通俗理解:把本模式比作"114 查号台"——本类演示"两次拨打查号台问同一个单位"的全过程:
 * 第一次问"搬家公司"的号码,接线员现查现登记(创建并放入缓存);
 * 第二次再问同一个号码,接线员直接翻小本本(命中缓存),报出的号码和第一次完全相同——
 * 因为两次联系上的是同一个单位(同一个实例,代码里用 == 验证)。
 * 演示结论:查过的号码记在小本本(缓存)上,下次直接翻本子,不用再打一次查号电话。
 */
public class ServiceLocatorDemo {

    /**
     * 程序入口：演示服务定位器"首次创建缓存、二次命中复用同一实例"的核心机制
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 服务定位器（Service Locator）演示 ==========");

        // 1. 首次查找 UserService：缓存未命中，定位器创建实例并放入缓存（模拟首次 JNDI 查找）
        System.out.println("[第一次获取 UserService]");
        Service userService = ServiceLocator.getService("UserService");
        // 按统一接口调用:客户端只依赖 Service 接口,不关心背后是哪个具体实现类
        userService.execute();

        // 2. 二次查找 UserService：命中缓存返回同一实例，用 == 验证单例复用效果
        System.out.println("[第二次获取 UserService]");
        Service userServiceAgain = ServiceLocator.getService("UserService");
        System.out.println("两次获取是同一实例？" + (userService == userServiceAgain));

        // 3. 首次查找 OrderService：缓存未命中，创建并缓存（不同服务各自独立缓存）
        System.out.println("[第一次获取 OrderService]");
        Service orderService = ServiceLocator.getService("OrderService");
        orderService.execute();

        // 4. 二次查找 OrderService：命中缓存，验证每个服务都只创建一次
        System.out.println("[第二次获取 OrderService]");
        Service orderServiceAgain = ServiceLocator.getService("OrderService");
        System.out.println("两次获取是同一实例？" + (orderService == orderServiceAgain));

        // 5. 新增第三个服务：支付服务——先注册，再按名定位两次验证缓存复用
        // 演示特征：服务多一个（PaymentService），Service 接口与 ServiceLocator 的
        //    查找结构（先查缓存、未命中才创建）完全不变——新服务只需实现 Service
        //    接口并注册即可加入定位体系，定位器本身零改动
        ServiceLocator.register("PaymentService", new PaymentService());
        System.out.println("[第一次获取 PaymentService]");
        Service paymentService = ServiceLocator.getService("PaymentService");
        // 按统一接口调用:与 UserService/OrderService 完全相同的调用方式,客户端不感知具体实现
        paymentService.execute();
        System.out.println("[第二次获取 PaymentService]");
        Service paymentServiceAgain = ServiceLocator.getService("PaymentService");
        System.out.println("两次获取是同一实例？" + (paymentService == paymentServiceAgain));

        // 演示总结:同一服务名查两次,拿到的是同一个实例——缓存让每个服务只创建一次
        System.out.println("==================================================");
    }
}
