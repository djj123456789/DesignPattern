package com.example.designpattern.strategy;

/**
 * 【策略模式】（Strategy，行为型）——具体策略：银联支付，封装银联渠道的计价规则
 * <p>
 * 意图：定义算法族分别封装起来，让它们之间可以互相替换，使算法的变化独立于使用它的客户。
 * 角色：具体策略（ConcreteStrategy），策略模式三大角色之一——本示例中作为"后加入"
 *        的第四个算法族成员，演示算法族的持续扩展。
 * 类结构：实现 PaymentStrategy 接口，被 PaymentContext 通过 executePay() 委托调用；
 *         与 AlipayStrategy/WechatPayStrategy/CreditCardStrategy 并列，互不感知、
 *         可互相替换。
 * 设计思路：本类是"后加入"的策略，专门演示开闭原则——新增银联支付渠道只需新增
 *         一个独立策略类，环境类 PaymentContext 与支付宝/微信/信用卡等既有策略
 *         一行代码都不用改；银联自己的计价规则（费率）封闭在本类内部，客户端
 *         切换渠道的动作与切换支付宝、微信完全一致，算法族多一员就像收银台
 *         多插一张卡。
 * 适用场景：需要按银联规则结算订单的场景；与其他支付策略互为参照，说明算法族
 *         可以按业务需要持续增员，而不必改动任何既有代码。
 * <p>
 * 通俗理解：银联策略就是"通用刷卡口"上新插的一张银联卡——它和支付宝卡、微信卡
 * 排在同一排，各有各的费率规矩，但都能"刷一下就把钱付掉"（都实现 pay）；
 * 顾客想刷哪张，收银员（PaymentContext）就刷哪张，收银台本身不用做任何改造。
 */
public class UnionPayStrategy implements PaymentStrategy {

    /**
     * 按银联计价规则支付：收取 0.5% 手续费。
     * 与支付宝 0.6%、微信 0.38%、信用卡固定 2 元形成差异化，体现
     * "同一接口、不同算法"的可替换性。
     *
     * @param amount 支付金额（元）
     */
    @Override
    public void pay(double amount) {
        // 银联计价规则：收取 0.5% 手续费——算法细节封闭在本策略类内，外部不可见
        double fee = amount * 0.005;
        System.out.printf("  银联支付 %.2f 元（手续费 %.2f 元）%n", amount, fee);
    }
}
