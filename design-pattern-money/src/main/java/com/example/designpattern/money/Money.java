package com.example.designpattern.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 【货币模式】(Money,架构类)——货币值对象:BigDecimal 金额 + 币种,不可变,加减乘除返回新对象
 * 角色:值对象(Value Object)——钱本身,像数字一样按"值"比较与复用
 * 类结构:持 BigDecimal amount(十进制精确数)与 Currency;提供 add/subtract/multiply、
 *         equals/hashCode/toString;被 MoneyDemo 演示运算、币种安全与相等性,
 *         被 CurrencyConverter 读取做汇率换算。
 * 设计思路:钱是值对象——不可变(所有运算返回新 Money,原对象永不变);用 BigDecimal 而非
 *         double 存储金额,杜绝 0.1+0.2 式的二进制浮点误差;构造器只收字符串金额
 *         (避免 new BigDecimal(0.1) 把二进制近似值带进来),并统一规整为 2 位小数
 *         (避免 2.0 与 2.00 在 equals 上不相等的问题)。
 * 适用场景:电商、支付、账务等一切涉及钱的系统;生产可用 Joda-Money 或 JSR 354
 *         (javax.money,Java 官方货币 API),其 MonetaryAmount 就是本类的工业级实现。
 * 通俗理解:钱不能拿 double(浮点数)算——就像不能用一把刻度会漂移的尺子量黄金;
 *         Money 是"金额+币种"密封的信封,每次运算都开个新信封,旧信封内容永远不变。
 */
public final class Money {

    /** 金额:BigDecimal(十进制精确数:用十进制存储,不会像 double 那样出现二进制换算误差) */
    private final BigDecimal amount;

    /** 币种:钱必须知道自己是哪国的钱 */
    private final Currency currency;

    /**
     * 用字符串金额构造货币
     * 为什么收 String 不收 double:new BigDecimal(0.1) 会得到 0.1000000000000000055...(
     * double 的二进制近似值先污染了数据),而 new BigDecimal("0.1") 精确等于 0.1;
     * 收 String 从源头堵死误差入口。
     * @param amount 金额字符串,如 "19.99"
     * @param currency 币种
     */
    public Money(String amount, Currency currency) {
        // 规整为 2 位小数(HALF_UP 四舍五入):保证 equals 与显示一致——2.0 与 2.00 是同一笔钱
        this.amount = new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    /**
     * 获取金额
     * @return 金额(精确十进制数)
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 获取币种
     * @return 币种
     */
    public Currency getCurrency() {
        return currency;
    }

    /**
     * 加法:同币种相加,返回新的 Money(不可变:原对象不变)
     * @param other 加数
     * @return 新的 Money 对象
     * @throws IllegalArgumentException 币种不同时抛出(不同币种的钱不能直接相加)
     */
    public Money add(Money other) {
        requireSameCurrency(other, "相加");
        return new Money(amount.add(other.amount).toPlainString(), currency);
    }

    /**
     * 减法:同币种相减,返回新的 Money
     * @param other 减数
     * @return 新的 Money 对象
     * @throws IllegalArgumentException 币种不同时抛出
     */
    public Money subtract(Money other) {
        requireSameCurrency(other, "相减");
        return new Money(amount.subtract(other.amount).toPlainString(), currency);
    }

    /**
     * 乘法:金额乘以一个系数(如单价 × 数量),返回新的 Money
     * @param factor 系数(纯数,无币种)
     * @return 新的 Money 对象
     */
    public Money multiply(BigDecimal factor) {
        return new Money(amount.multiply(factor).toPlainString(), currency);
    }

    /**
     * 币种一致性校验:不同币种的钱直接运算在财务上是错误,必须在门口拦下
     * @param other 另一笔钱
     * @param operation 运算名(用于错误提示)
     */
    private void requireSameCurrency(Money other, String operation) {
        if (this.currency != other.currency) {
            throw new IllegalArgumentException("币种不同,不能" + operation + ": " + this + " 与 " + other);
        }
    }

    /**
     * 值相等:金额与币种都相同才算同一笔钱(值对象按"值"比,不按内存地址比)
     * @param obj 比较对象
     * @return 金额 + 币种均相同返回 true
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Money)) {
            return false;
        }
        Money other = (Money) obj;
        // 金额已在构造时统一规整为 2 位小数,所以 "2.0" 与 "2.00" 构造出的金额完全相等
        return this.amount.equals(other.amount) && this.currency == other.currency;
    }

    /**
     * 与 equals 配套的哈希码(equals 相等的对象 hashCode 必须相等,否则放进 HashSet/HashMap 会行为错乱)
     * @return 基于金额与币种的哈希码
     */
    @Override
    public int hashCode() {
        return 31 * amount.hashCode() + currency.hashCode();
    }

    /**
     * 金额文字描述
     * @return 形如 "CNY 100.00"
     */
    @Override
    public String toString() {
        return currency.getCode() + " " + amount.toPlainString();
    }
}
