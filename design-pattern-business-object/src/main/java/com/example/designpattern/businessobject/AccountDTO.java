package com.example.designpattern.businessobject;

/**
 * 【业务对象】(Business Object,J2EE 模式)——账户传输对象变体:纯 getter/setter 的数据袋子,无任何行为。
 * <p>
 * 类结构:该传输对象扮演"传输对象 DTO(Data Transfer Object)"角色,作为业务对象的对比变体;
 *         只提供字段的读(getter)写(setter)方法,不包含存钱/取钱等业务行为。
 * <p>
 * 设计思路:DTO 的定位是"跨层搬运数据"(如 Controller 与 Service 之间传递),
 *         它不承担业务规则——规则得靠外部服务类来执行;
 *         代价是任何人都能 setBalance(-9999) 直接把数据改坏(贫血模型:对象没行为、没防线,容易贫血)。
 * <p>
 * 适用场景:跨系统/跨层的数据传输(字段与业务对象一一对应);
 *         对照实际框架中的 DTO、POJO,与 DDD 贫血模型(数据与行为分离)的典型写法。
 * <p>
 * 通俗理解:一个没脑子的纸袋子——谁都能伸手进去塞纸条(改字段),
 *         袋子本身不会检查纸条上写的是 100 元还是 -9999 元;
 *         规则只能靠袋子外面的"管理员"(外部服务类)来守。
 */
public class AccountDTO {

    /** 账户名 */
    private String accountName;

    /** 余额(元):对任何写入都来者不拒,负数也能直接写进去 */
    private double balance;

    /**
     * 无参构造:传输对象通常用无参构造 + setter 装配数据(便于框架如 JSON 反序列化)。
     */
    public AccountDTO() {
    }

    /**
     * 获取账户名。
     * @return 账户名
     */
    public String getAccountName() {
        return accountName;
    }

    /**
     * 设置账户名:纯赋值,不做任何校验(这是 DTO 与业务对象的本质区别)。
     * @param accountName 账户名
     */
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    /**
     * 获取余额。
     * @return 余额(元)
     */
    public double getBalance() {
        return balance;
    }

    /**
     * 设置余额:纯赋值,不做任何校验——负数、天文数字照单全收,数据随时可能被写坏。
     * @param balance 余额(元)
     */
    public void setBalance(double balance) {
        this.balance = balance;
    }

    /**
     * 重写 toString:便于演示打印 DTO 快照。
     * @return 形如 AccountDTO[账户名=张三, 余额=-9999.0 元] 的字符串
     */
    @Override
    public String toString() {
        return "AccountDTO[账户名=" + accountName + ", 余额=" + balance + " 元]";
    }
}
