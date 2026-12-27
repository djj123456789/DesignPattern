package com.example.designpattern.servicestub;

/**
 * 【服务桩模式】(Service Stub,架构类)——演示客户端:桩联调 → 失败分支演练 → 真实服务无缝替换
 * 角色:客户端装配者(Assembler)——负责把真实/桩实现注入 Client,演示替换点只在装配处。
 * 类结构:创建 StubPaymentService(固定桩)、RealPaymentService(真实服务)、
 *         ConfigurableStubPaymentService(可配置桩)与 Client(面向接口的客户端),
 *         依次演示:桩联调跑通、真实服务未部署报错、可配置桩演练失败分支、真实服务上线后无缝替换、桩与 Mock 对比。
 * 设计思路:演示主线是"外部依赖未就绪时用桩联调,上线后无缝替换"——
 *         全程只改 setPaymentService 的注入对象,Client 业务代码一行不动,
 *         用"样板间换真楼、合同不变"讲清服务桩模式的精髓。
 * 适用场景:教学演示,直观观察固定桩与可配置桩两种变体及替换流程。
 * 运行方式:java com.example.designpattern.servicestub.ServiceStubDemo
 * 通俗理解:工地验收用样板间——真楼(真实网关)还没盖好,先拿样板间(桩)让客户看效果(联调),
 *         真楼交付后无缝替换。
 */
public class ServiceStubDemo {

    /**
     * 程序入口:分 5 步演示服务桩模式的联调流程与两种桩变体
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 服务桩模式（Service Stub）演示 ==========");
        System.out.println("场景:工地验收用样板间——真楼(真实网关)未盖好,先看样板间(桩)联调,交付后无缝替换\n");

        // 1. 联调阶段:真实网关未部署,注入固定桩让业务代码先跑起来
        //    演示特征:外部依赖未就绪时用桩联调——桩响应快且可预期,客户端业务代码照常开发
        System.out.println("[1. 联调阶段:注入固定服务桩,客户端正常跑通]");
        Client client = new Client(new StubPaymentService());
        String r1 = client.payForOrder(100);
        String r2 = client.payForOrder(250);
        System.out.println("  两次结果完全一致且瞬间返回:" + r1 + " / " + r2 + "——固定、可预期,断言才能成立");

        // 2. 若此时误接真实服务:未部署直接抛异常
        //    演示特征:真实服务未上线时调用即失败——若没有桩,联调只能干等网关上线
        System.out.println("\n[2. 真实网关未部署:直接注入会怎样?]");
        RealPaymentService real = new RealPaymentService();
        client.setPaymentService(real); // 客户端代码零改动,只是装配处换成真实服务
        try {
            client.payForOrder(100);
        } catch (IllegalStateException e) {
            System.out.println("  【客户端】捕获异常:" + e.getMessage() + "——这就是必须先造桩的原因");
        }

        // 3. 演练失败分支:可配置桩预设"支付失败",业务代码的补偿逻辑提前演练
        //    演示特征(变体对比):固定桩只覆盖成功路径;可配置桩能预设抛异常,成功/失败两条分支都能演
        System.out.println("\n[3. 变体对比:固定桩 vs 可配置桩(演练失败分支)]");
        ConfigurableStubPaymentService failStub = new ConfigurableStubPaymentService(
                "桩支付成功,交易号 STUB-002",
                new IllegalStateException("模拟:银行卡余额不足"));
        client.setPaymentService(failStub);
        try {
            client.payForOrder(500);
        } catch (IllegalStateException e) {
            System.out.println("  【客户端】捕获失败:" + e.getMessage() + ",走退款/补偿流程(真实网关未上线也能演练)");
        }
        // 同一个可配置桩,不预设异常就是成功桩——演示"可配置"的含义
        ConfigurableStubPaymentService okStub = new ConfigurableStubPaymentService("桩支付成功,交易号 STUB-002");
        client.setPaymentService(okStub);
        client.payForOrder(500);

        // 4. 真实网关部署上线:切换回真实服务,客户端业务代码零改动
        //    演示特征:上线后注入真实服务,客户端代码一行未改——样板间换真楼,合同(接口)不变
        System.out.println("\n[4. 真实网关部署上线:无缝替换回真实服务]");
        real.deploy();
        client.setPaymentService(real); // 切换点只在这一行(装配处)
        client.payForOrder(100);
        System.out.println("  注意:客户端 Client 类全程零改动,替换只发生在装配处(setter 注入)");

        // 5. 总结:桩(Stub)与 Mock(模拟对象)的区别
        //    演示特征:收束全篇——桩是固定返回值、可预期,不关心被怎么调用;Mock 还能断言交互
        System.out.println("\n[5. 总结:桩(Stub)与 Mock(模拟对象)的区别]");
        System.out.println("  桩:返回固定预置数据,响应快、可预期,不关心被怎么调用(本模块演示内容);");
        System.out.println("  Mock:还能断言交互——'pay 被调用了几次、参数对不对'(Mockito 的 verify 风格),常用于单元测试;");
        System.out.println("  真实框架对照:Dubbo 本地存根(stub)、WireMock(假 HTTP 服务)、Mockito 都是替身思想的不同形态。");
        System.out.println("\n==================================================");
    }
}
