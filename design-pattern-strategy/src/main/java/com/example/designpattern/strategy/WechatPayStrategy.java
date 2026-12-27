package com.example.designpattern.strategy;

/**
 * 【策略模式】（Strategy，行为型）——具体策略：微信支付，封装微信渠道的计价规则
 * <p>
 * 意图：定义算法族分别封装起来，让它们之间可以互相替换，使算法的变化独立于使用它的客户。
 * 角色：具体策略（ConcreteStrategy），策略模式三大角色之一。
 * 类结构：实现 PaymentStrategy 接口，被 PaymentContext 通过 executePay() 委托调用；
 *         与支付宝策略互不感知，可在运行时通过 setStrategy() 互相替换。
 * 设计思路：微信的费率差异只存在于本类内部，替换支付渠道对上下文与客户端透明
 *         （透明：调用方完全感觉不到背后换了实现），
 *         体现"算法族可互换、变化独立于使用它的客户"。
 * 适用场景：需要按微信规则结算订单的场景，与支付宝等策略组成可互换的算法族。
 * <p>
 * 通俗理解：微信策略是"通用刷卡口"上插着的另一张卡——与支付宝卡并列，顾客想用哪张，
 *         收银员（PaymentContext）就刷哪张；两张卡"路线"（费率规则 0.38%）不同，
 *         但目的地（完成支付）相同，随时可换，收银动作完全不变。
 */
public class WechatPayStrategy implements PaymentStrategy {

    /**
     * 按微信计价规则支付：收取 0.38% 手续费
     * @param amount 支付金额（元）
     */
    @Override
    public void pay(double amount) {
        // 微信计价规则：收取 0.38% 手续费——算法细节封闭在本策略类内，外部不可见
        double fee = amount * 0.0038;
        System.out.printf("  微信支付 %.2f 元（手续费 %.2f 元）%n", amount, fee);
    }
}
