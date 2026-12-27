package com.example.designpattern.money;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * 【货币模式】(Money,架构类)——演示客户端:对比 double 直算的精度灾难与 Money 值对象的精确安全
 * 角色:客户端(Client)——发起金额运算、汇率换算与相等性校验
 * 类结构:先演示 double 直算的浮点误差(变体一反例),再用 Money 演示加减乘除、
 *         币种安全、汇率换算与相等性(变体二);使用 CurrencyConverter 做 CNY↔USD 换算。
 * 设计思路:验收货币模式的三个核心特性——(1) BigDecimal 杜绝浮点误差;
 *         (2) 币种绑定拦截跨币种直加;(3) 不可变值对象:运算返回新对象、按值相等。
 * 适用场景:教学演示;真实对照 Joda-Money / JSR 354(javax.money)。
 * 通俗理解:财务计算演示——钱不能拿 double 算(精度丢失),要用专门的货币对象;
 *         先看"会漂移的尺子"量黄金翻车,再看"精确刻度的专用量具"怎么量都稳。
 */
public class MoneyDemo {

    /**
     * 程序入口:演示浮点误差反例与 Money 的运算、币种安全、换算与相等性
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 货币模式(Money)演示 ==========");

        // 1. 反例:钱不能用 double(二进制浮点)算
        //    演示特征:double 按二进制存小数,0.1 本身就是近似值,误差在运算中累积放大
        System.out.println("--- 第 1 步:反例——钱不能用 double(二进制浮点)算 ---");
        double d = 0.1 + 0.2;
        System.out.println("  double 计算 0.1 + 0.2 = " + d + ",等于 0.3 吗? " + (d == 0.3));
        System.out.println("  0.1 在 double 里实际存的是 " + new BigDecimal(0.1) + "(二进制近似值)");
        System.out.println("  所以 Money 构造器只收字符串金额: new BigDecimal(\"0.1\") = " + new BigDecimal("0.1"));
        Money exactSum = new Money("0.1", Currency.CNY).add(new Money("0.2", Currency.CNY));
        System.out.println("  Money 计算 0.10 + 0.20 = " + exactSum + "(精确)");
        System.out.println();

        // 2. 创建 Money:金额 + 币种绑定在一起
        //    演示特征:钱是"数字+单位"的完整对象,与裸数字的根本区别
        System.out.println("--- 第 2 步:创建 Money(金额 + 币种) ---");
        Money price = new Money("19.99", Currency.CNY);
        Money wallet = new Money("100.00", Currency.CNY);
        System.out.println("  商品单价 " + price + ",钱包余额 " + wallet);
        System.out.println();

        // 3. 乘法(单价 × 数量)返回新 Money,原对象不变
        //    演示特征:不可变值对象——运算结果是新对象,原对象绝不被修改
        System.out.println("--- 第 3 步:乘法(单价 × 数量)返回新 Money,原对象不变 ---");
        Money total = price.multiply(new BigDecimal("3"));
        System.out.println("  3 件商品总价 = " + total);
        System.out.println("  原单价对象未被修改: " + price + "(不可变值对象)");
        System.out.println();

        // 4. 加减法(同币种)返回新 Money
        //    演示特征:每步运算都产生新对象,值对象可以放心链式传递
        System.out.println("--- 第 4 步:加减法(同币种)返回新 Money ---");
        Money afterIncome = wallet.add(new Money("50.00", Currency.CNY));
        Money afterSpend = afterIncome.subtract(new Money("30.50", Currency.CNY));
        System.out.println("  100.00 + 50.00 - 30.50 = " + afterSpend + "(每步都是新对象)");
        System.out.println();

        // 5. 币种安全:不同币种的钱不能直接相加
        //    演示特征:币种绑定在 Money 里,跨币种直加在门口就被拦下
        System.out.println("--- 第 5 步:币种安全——不同币种的钱不能直接相加 ---");
        try {
            wallet.add(new Money("50.00", Currency.USD));
        } catch (IllegalArgumentException e) {
            System.out.println("  拦截成功: " + e.getMessage());
        }
        System.out.println("  没有币种校验的话,100 人民币 + 50 美元 会荒唐地变成 150");
        System.out.println();

        // 6. 汇率换算(CNY ↔ USD)
        //    演示特征:换算器按"基准货币交叉汇率"计算,返回新币种的新 Money,原对象不变
        System.out.println("--- 第 6 步:汇率换算(CNY ↔ USD) ---");
        CurrencyConverter converter = new CurrencyConverter();
        Money usd = converter.convert(new Money("100.00", Currency.CNY), Currency.USD);
        System.out.println("  100.00 CNY 按 1 美元 = 7.20 元 换算为 " + usd);
        Money back = converter.convert(usd, Currency.CNY);
        System.out.println("  再换回人民币 " + back + "(往返有 0.01 元四舍五入损耗,真实系统需明确舍入规则)");
        System.out.println();

        // 7. 相等性:值对象按"值"比较
        //    演示特征:金额规整后 2.0 与 2.00 相等;equals/hashCode 配套,可正确放进集合去重
        System.out.println("--- 第 7 步:相等性——值对象按'值'比较 ---");
        Money m1 = new Money("2.0", Currency.CNY);
        Money m2 = new Money("2.00", Currency.CNY);
        Money m3 = new Money("2.00", Currency.USD);
        System.out.println("  2.0 CNY 与 2.00 CNY 相等? " + m1.equals(m2) + "(构造时已规整为 2 位小数)");
        System.out.println("  2.00 CNY 与 2.00 USD 相等? " + m3.equals(m2) + "(币种不同不是同一笔钱)");
        Set<Money> set = new HashSet<Money>();
        set.add(m1);
        System.out.println("  放进 HashSet 再查 2.00 CNY 在不在? " + set.contains(m2) + "(equals/hashCode 配套,可正确去重)");
        System.out.println();

        // 8. 总结与真实框架对照
        //    演示特征:模式价值一句话——钱是值对象,用 BigDecimal 杜绝浮点误差
        System.out.println("--- 第 8 步:总结与真实框架对照 ---");
        System.out.println("  钱是值对象: BigDecimal 杜绝浮点误差 + 币种绑定 + 不可变");
        System.out.println("  生产可用 Joda-Money / JSR 354(javax.money.MonetaryAmount),思想与本演示一致");
        System.out.println("  Spring 应用中金额字段用 BigDecimal(如订单金额、折扣计算),禁止 double");

        System.out.println("==================================================");
    }
}
