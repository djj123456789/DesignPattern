package com.example.designpattern.strategy;

/**
 * 【策略模式】（Strategy，行为型）——具体策略：信用卡支付（由匿名内部类拆分出的独立策略类）
 * 角色：具体策略（ConcreteStrategy），策略模式三大角色之一。
 *
 * 类结构：实现抽象策略 PaymentStrategy；由演示类 StrategyDemo 创建后注入
 *         环境类 PaymentContext，在 executePay() 中被委托调用 pay() 完成结算；
 *         与 AlipayStrategy、WechatPayStrategy 并列，同属可互换的支付算法族。
 *
 * 设计思路：原演示中该策略以匿名内部类（没有名字、随用随建的一次性类）形式内嵌在 main 里，现拆分为独立具名类——
 *         策略有了名字和归属文件后，可复用、可测试、可被 IDE 定位；
 *         这也正是策略模式推荐的形态：每个算法一个类，需要新算法就新增一个类，
 *         而不是把算法写死在环境类的 if-else 里（开闭原则：对扩展开放、对修改关闭）。
 *
 * 适用场景：需要信用卡结算渠道的支付场景；支付渠道很多时，
 *         用"新增一个策略类"替代"修改环境类"，已有策略类一行不改。
 *
 * 通俗理解：支付方式就像出门选交通工具——打车、地铁、公交都能到目的地（都能付钱），
 *         信用卡策略就是其中一种交通工具；想换一种，出发前（支付前）换一下就行，
 *         路程（支付流程）本身完全一样。
 */
public class CreditCardStrategy implements PaymentStrategy {

    /**
     * 信用卡计价规则：固定每笔 2 元手续费。
     * 与支付宝/微信等渠道的规则不同，体现"同一接口、不同算法"的可替换性。
     *
     * @param amount 支付金额（元）
     */
    @Override
    public void pay(double amount) {
        // 信用卡计价规则：固定每笔 2 元手续费（为什么：模拟银行每刷一笔信用卡收取固定服务费，
        // 与支付宝/微信的按比例费率形成对比，演示不同策略的算法差异）
        System.out.printf("  信用卡支付 %.2f 元（手续费 2.00 元）%n", amount);
    }
}
