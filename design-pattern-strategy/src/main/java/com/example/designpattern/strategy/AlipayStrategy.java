package com.example.designpattern.strategy;

/**
 * 【策略模式】（Strategy，行为型）——具体策略：支付宝支付，封装支付宝渠道的计价规则
 * <p>
 * 意图：定义算法族分别封装起来，让它们之间可以互相替换，使算法的变化独立于使用它的客户。
 * 角色：具体策略（ConcreteStrategy），策略模式三大角色之一。
 * 类结构：实现 PaymentStrategy 接口，被 PaymentContext 通过 executePay() 委托调用；
 *         与其他具体策略（如 WechatPayStrategy）互不感知、可互相替换。
 * 设计思路：每个支付渠道的差异逻辑（费率、校验、调用）被封装在独立类中，
 *         新增渠道不影响已有策略与上下文，符合开闭原则。
 * 适用场景：需要按支付宝规则结算订单的场景，运行时可被微信等其他策略无缝替换
 *         （无缝替换：不中断、不报错，直接换用新实现）。
 * <p>
 * 通俗理解：支付宝策略就是"通用刷卡口"上插着的那张支付宝卡——顾客（客户端）选了
 *         这种付款方式，收银员（PaymentContext）就按支付宝的规矩（收 0.6% 手续费）
 *         收钱；它与其他"卡"（微信、信用卡等策略）目的地相同（都能完成支付）、
 *         任选其一，付款前想换就换。
 */
public class AlipayStrategy implements PaymentStrategy {

    /**
     * 按支付宝计价规则支付：收取 0.6% 手续费
     * @param amount 支付金额（元）
     */
    @Override
    public void pay(double amount) {
        // 支付宝计价规则：收取 0.6% 手续费——算法细节封闭在本策略类内，外部不可见
        double fee = amount * 0.006;
        System.out.printf("  支付宝支付 %.2f 元（手续费 %.2f 元）%n", amount, fee);
    }
}
