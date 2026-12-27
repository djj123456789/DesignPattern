package com.example.designpattern.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 【货币模式】(Money,架构类)——汇率换算器:把一种币种的 Money 换成另一种币种的新 Money
 * 角色:换算服务(Converter)——只做币种转换,不改变原对象
 * 类结构:convert(Money, Currency) 读取 Currency 枚举里内置的汇率做换算;
 *         被 MoneyDemo 演示 CNY↔USD 往返换算。
 * 设计思路:汇率换算公式 = 金额 × 源币种兑人民币汇率 ÷ 目标币种兑人民币汇率
 *         (统一走人民币这个"基准货币"交叉换算,汇率表只需维护各币种对基准的一列,
 *         而不是任意两两之间的全表);换算结果四舍五入到 2 位小数,返回新 Money——
 *         原对象不变(不可变值对象的又一好处:换算后的钱是另一个对象,绝无"半路被改"的风险)。
 * 适用场景:跨境电商、多币种记账;JSR 354 的 CurrencyConversion/ExchangeRateProvider 即工业级实现。
 * 通俗理解:汇率换算器就是"银行外币窗口"——你把 100 元人民币递进去,窗口按牌价(汇率)
 *         递回等值美元;你手里原来的 100 元人民币信封原封不动。
 */
public class CurrencyConverter {

    /**
     * 币种换算:按基准货币(人民币)交叉汇率换算,返回新币种的新 Money
     * @param source 源金额
     * @param targetCurrency 目标币种
     * @return 换算后的新 Money(原对象不变)
     */
    public Money convert(Money source, Currency targetCurrency) {
        if (source.getCurrency() == targetCurrency) {
            return source;   // 同币种无需换算:直接返回同一不可变对象,安全
        }
        // 金额 × 源币种兑人民币汇率 ÷ 目标币种兑人民币汇率,四舍五入到 2 位小数
        BigDecimal converted = source.getAmount()
                .multiply(source.getCurrency().getRateToCny())
                .divide(targetCurrency.getRateToCny(), 2, RoundingMode.HALF_UP);
        return new Money(converted.toPlainString(), targetCurrency);
    }
}
