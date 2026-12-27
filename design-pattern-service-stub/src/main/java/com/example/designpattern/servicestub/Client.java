package com.example.designpattern.servicestub;

/**
 * 【服务桩模式】(Service Stub,架构类)——客户端:面向接口编程的支付调用方,业务逻辑不感知真实/桩
 * 角色:客户端(Client)——本模式三大角色之一,通过构造/setter 注入获得服务实现。
 * 类结构:持有 PaymentService 接口引用(构造注入 + setter 注入两种方式);
 *         payForOrder(amount) 是业务方法:调用 service.pay 并格式化输出结果与耗时,
 *         内部不含任何"真实 or 桩"的判断。
 * 设计思路:客户端把"支付怎么做"完全委托给注入进来的服务,自己只写业务流程;
 *         这正是依赖注入(白话:依赖对象由外部传进来,不由自己 new)的收益——
 *         联调时传桩、上线时传真身,替换点只在装配处(本演示的 main),业务逻辑零改动。
 * 适用场景:Spring 中 @Autowired 注入 PaymentService 接口的写法——容器里放的是真实实现还是测试替身,
 *         业务类(@Service)完全无感知;这正是服务桩模式在 Spring 项目里的日常形态。
 * 通俗理解:收银员(客户端)只认 POS 机插口(接口)——插的是真刷卡机(真实服务)还是
 *         演示用样机(桩),收银员的收银动作(业务逻辑)一模一样。
 */
public class Client {

    /** 支付服务:声明为接口类型——面向接口编程,具体是真实服务还是桩由外部注入决定 */
    private PaymentService paymentService;

    /**
     * 构造注入:创建客户端时确定支付服务实现
     * @param paymentService 支付服务(真实实现或桩实现均可,客户端不关心)
     */
    public Client(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * setter 注入:运行时替换支付服务——"桩换真实"的无缝切换点
     * @param paymentService 要切换到的支付服务实现
     */
    public void setPaymentService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * 业务方法:处理一笔支付订单(业务逻辑不感知背后的服务是真实还是桩)
     * @param amount 支付金额(元)
     * @return 支付结果描述
     */
    public String payForOrder(int amount) {
        long start = System.currentTimeMillis();
        String result = paymentService.pay(amount); // 客户端只认接口契约:背后是谁、多慢、是否联网,一概不知
        long cost = System.currentTimeMillis() - start;
        System.out.println("  【客户端】订单支付完成,耗时 " + cost + " ms,结果:" + result);
        return result;
    }
}
