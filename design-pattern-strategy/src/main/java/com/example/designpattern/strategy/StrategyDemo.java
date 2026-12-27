package com.example.designpattern.strategy;

/**
 * 【策略模式】演示：同一笔 100 元订单，运行时切换支付宝/微信结算；
 * 信用卡以独立策略类 CreditCardStrategy 动态扩展新策略，不改动任何已有策略类。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 PaymentContext（环境类 Context）
 *         与 AlipayStrategy/WechatPayStrategy/CreditCardStrategy/UnionPayStrategy（具体策略）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景：支付渠道运行时切换，算法族互相替换——同一上下文对象先后使用
 *          支付宝、微信、信用卡、余额四种策略，验证算法的可替换性。
 * 类结构：本类为演示入口（客户端 Client），直接使用环境类 PaymentContext 与
 *         各具体策略（AlipayStrategy/WechatPayStrategy/CreditCardStrategy）协作，
 *         并通过独立策略类、lambda 演示可动态扩展算法族而无需修改环境类。
 * 设计思路：把验证要点拆成"默认策略→运行时切换→独立策略类扩展→lambda 扩展→策略随意互换"逐步演示，
 *         每一步打印一行输出并配行注释，让学习者对照输出理解"算法族可替换、调用方式始终不变、扩展不修改已有类"。
 * 适用场景：学习策略模式时直接运行本类 main 方法，对照输出与注释理解运行时切换策略，
 *         以及独立策略类/lambda 两种动态扩展算法族的方式。
 * 通俗理解：支付就像"同一个收银台，换不同的付款方式"——收银台（环境类）不变，
 *         付款方式（策略）随顾客随意换。
 * 运行方式：java com.example.designpattern.strategy.StrategyDemo
 */
public class StrategyDemo {

    /**
     * 程序入口：演示策略模式——同一环境类通过替换策略对象切换不同支付算法
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 策略模式（Strategy）演示 ==========");

        // 1. 同一笔订单：金额 100 元（固定输入，凸显"算法可变、调用方式不变"）
        double orderAmount = 100.0;
        System.out.println("订单金额：" + orderAmount + " 元\n");

        // 2. 构造注入支付宝策略（构造注入方式绑定初始策略）
        PaymentContext context = new PaymentContext(new AlipayStrategy());
        System.out.println("--- 默认使用支付宝结算 ---");
        // 环境类执行支付：内部委托给支付宝策略——演示"算法被封装并独立于使用它的客户"
        context.executePay(orderAmount);

        // 3. setStrategy 运行时切换为微信：同一环境类零修改，仅替换策略对象——演示"算法族可互换"
        System.out.println("--- 切换为微信支付结算 ---");
        context.setStrategy(new WechatPayStrategy());
        context.executePay(orderAmount);

        // 4. 动态扩展：新增"信用卡"策略类 CreditCardStrategy，已有策略类一行未改——演示开闭原则（扩展开放、修改关闭）。
        //    把新算法做成独立策略类（而非写进环境类的 if-else），正是策略模式推荐的做法
        System.out.println("--- 新增信用卡支付（独立策略类动态扩展） ---");
        PaymentStrategy creditCardStrategy = new CreditCardStrategy();
        PaymentContext creditContext = new PaymentContext(creditCardStrategy);
        creditContext.executePay(orderAmount);

        // 5. 策略即函数：JDK 8 下还可以直接用 lambda（可写成匿名函数的表达式）表达一个新策略——
        //    函数式接口（只有一个抽象方法的接口，因此可以直接用 lambda 实现）让策略更轻量；
        //    演示：不新建策略类、环境类一行不改，也能给算法族加新成员（动态扩展）。
        //    lambda 本质也是"没有名字的策略实现"，适合只在一处使用的简单策略；
        //    复杂或需要复用的策略，仍应像 CreditCardStrategy 那样拆成独立具名类
        System.out.println("--- 余额支付（lambda 表达式动态扩展） ---");
        creditContext.setStrategy(amount -> System.out.printf("  余额支付 %.2f 元（无手续费）%n", amount));
        creditContext.executePay(orderAmount);

        // 6. 新增演示：算法族再加一员——新增"银联支付"策略类 UnionPayStrategy
        // 演示特征：新增支付渠道只需新增一个独立策略类，环境类 PaymentContext 与
        //         支付宝/微信/信用卡等既有策略一行不改，运行时即可无缝替换
        System.out.println("--- 新增银联支付（算法族再加一员） ---");
        context.setStrategy(new UnionPayStrategy());
        context.executePay(orderAmount);

        // 7. 新增演示：同一环境类在银联与既有策略之间来回切换
        // 演示特征：算法族内任意成员地位平等、可互相替换，调用方式始终不变——
        //         这正是"算法的变化独立于使用它的客户"
        System.out.println("--- 从银联切回支付宝结算（策略随意互换） ---");
        context.setStrategy(new AlipayStrategy());
        context.executePay(orderAmount);

        System.out.println("==================================================");
    }
}
