package com.example.designpattern.sessionfacade;

/**
 * 【会话外观】(Session Facade,J2EE 模式)模式演示:直接调用子系统(零散)与经外观一次调用对比。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 OrderService/PaymentService/InventoryService（子系统）、
 *         OrderFacade（会话外观）与 Client（客户端）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景:电商下单——同一次"买商品"的需求,分别用两种方式完成:
 *           方式一:客户端自己 new 三个子系统并自己排顺序(耦合高、易错);
 *           方式二:客户端只经会话外观一行调用(推荐)。
 * 类结构:本类为演示入口,同时扮演"绕过外观的零散调用者"与 Client 的调用者;
 *         协作对象为 OrderService/PaymentService/InventoryService、OrderFacade、Client。
 * 设计思路:先演示反例(直接调用子系统)再演示正例(外观调用),对比出外观的三大收益:
 *         降低客户端与子系统的耦合度、减少网络往返次数、统一事务边界。
 * 适用场景:对照真实项目里"业务入口层聚合服务"的写法,理解外观模式与普通封装的区别。
 * 通俗理解:办婚礼的两条路——自己挨个跑花店酒店车队(累、易漏、讲不下价),
 *         或委托一站式管家(省心,出了问题也只找管家)。
 * 运行方式:java com.example.designpattern.sessionfacade.SessionFacadeDemo
 */
public class SessionFacadeDemo {

    /**
     * 程序入口:对比"直接调用子系统"与"经会话外观调用"两种方式。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 会话外观（Session Facade）演示 ==========");

        // 1. 反例对比:客户端直接调用三个子系统
        //    演示特征:客户端必须自己创建三个服务对象、自己记"扣库存→支付→下单"的顺序,
        //    与子系统强耦合(改动子系统,客户端就要跟着改)
        System.out.println("--- 1. 反例:客户端直接调用子系统（零散、耦合高） ---");
        OrderService orderService = new OrderService();
        PaymentService paymentService = new PaymentService();
        InventoryService inventoryService = new InventoryService();
        inventoryService.deductStock("机械键盘", 1);      // 客户端自己编排第 1 步
        paymentService.pay(399.0);                         // 客户端自己编排第 2 步
        orderService.createOrder("机械键盘", 1);           // 客户端自己编排第 3 步

        // 2. 正例:通过会话外观一次调用
        //    演示特征:客户端只依赖 OrderFacade,一行 placeOrder 完成全部流程,
        //    子系统有几个、顺序怎样完全不用关心(耦合度大幅降低)
        System.out.println("--- 2. 正例:经会话外观一次调用 ---");
        Client client = new Client();
        String orderId = client.buy("机械键盘", 1, 399.0);
        System.out.println("  客户端只拿到订单号:" + orderId + "——过程细节全部被外观屏蔽");

        // 3. 外观收益总结
        //    演示特征辨析:降低耦合(客户端从依赖 3 个类变成依赖 1 个类);
        //    减少网络往返(远程调用时 3 次请求合并成 1 次,编排在服务端本地完成);
        //    统一事务边界(三步要么全成功要么全回滚,边界就画在外观方法上)
        System.out.println("--- 3. 会话外观的三大收益 ---");
        System.out.println("  1) 降低客户端与子系统的耦合度:客户端由依赖 3 个类变为依赖 1 个类;");
        System.out.println("  2) 减少网络往返次数:3 次远程调用合并为 1 次,编排在服务端本地完成;");
        System.out.println("  3) 统一事务边界:三步操作的事务范围收敛到外观方法一处,便于整体回滚。");

        System.out.println("==================================================");
    }
}
