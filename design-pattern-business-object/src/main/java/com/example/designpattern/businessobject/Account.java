package com.example.designpattern.businessobject;

/**
 * 【业务对象】(Business Object,J2EE 模式)——账户:数据+行为 的组合体,业务规则内嵌在对象里。
 * <p>
 * 类结构:该账户扮演"业务对象 Business Object"角色,
 *         持有 账户名/余额 两个数据字段,并提供 存钱/取钱/转账 三种带业务规则的行为方法;
 *         被演示客户端创建并直接调用,不存在"外部服务类"替它管规则。
 * <p>
 * 设计思路:把数据与操作数据的行为封装在同一个类里(充血模型:对象自带行为、规则丰富),
 *         所有修改余额的入口都必须经过本类的业务规则校验——金额必须为正、余额不足拒绝,
 *         从结构上杜绝"绕过规则直接改数据"的可能。
 * <p>
 * 适用场景:账户、购物车、订单等"数据+规则"天然一体的领域对象;
 *         对照 DDD(领域驱动设计)的充血模型实体,与 Spring 项目里 @Entity 实体加业务方法的写法。
 * <p>
 * 通俗理解:一个有脑子的活人——钱包(数据)和手脚(行为)长在同一个人身上,
 *         别人只能通过"存钱/取钱"这些动作和你的钱包打交道,想直接把手伸进钱包改数字?没门。
 */
public class Account {

    /** 账户名 */
    private final String accountName;

    /** 余额(元):唯一可变数据,只能通过本类带规则的方法修改 */
    private double balance;

    /**
     * 构造账户:给定账户名与初始余额。
     * @param accountName 账户名
     * @param initialBalance 初始余额(元)
     */
    public Account(String accountName, double initialBalance) {
        this.accountName = accountName;
        this.balance = initialBalance;
    }

    /**
     * 存钱:业务规则——金额必须为正,否则拒绝。
     * 规则内嵌的意义:任何调用方想存 0 元或负数都会在这里被拦住,余额不可能被存坏。
     * @param amount 存入金额(元,必须为正)
     * @return 存钱是否成功
     */
    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("  [业务规则拦截] 存钱失败:金额必须为正,收到 " + amount);
            return false;
        }
        balance += amount;
        System.out.println("  [存钱成功] " + accountName + " 存入 " + amount + " 元,余额 " + balance + " 元");
        return true;
    }

    /**
     * 取钱:业务规则——金额必须为正、且不能超过余额,否则拒绝。
     * @param amount 取出金额(元)
     * @return 取钱是否成功
     */
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("  [业务规则拦截] 取钱失败:金额必须为正,收到 " + amount);
            return false;
        }
        if (amount > balance) {
            System.out.println("  [业务规则拦截] 取钱失败:余额 " + balance + " 元不足 " + amount + " 元");
            return false;
        }
        balance -= amount;
        System.out.println("  [取钱成功] " + accountName + " 取出 " + amount + " 元,余额 " + balance + " 元");
        return true;
    }

    /**
     * 转账:业务规则——目标账户必须存在、金额必须为正、余额必须足够,三条全过才转账。
     * 注意:先扣本账户再加目标账户,两步一气呵成,调用方无需(也无法)绕过规则直接改余额。
     * @param target 收款账户(不允许为 null)
     * @param amount 转账金额(元)
     * @return 转账是否成功
     */
    public boolean transfer(Account target, double amount) {
        if (target == null) {
            System.out.println("  [业务规则拦截] 转账失败:目标账户不存在");
            return false;
        }
        if (amount <= 0) {
            System.out.println("  [业务规则拦截] 转账失败:金额必须为正,收到 " + amount);
            return false;
        }
        if (amount > balance) {
            System.out.println("  [业务规则拦截] 转账失败:余额 " + balance + " 元不足 " + amount + " 元");
            return false;
        }
        balance -= amount;
        target.balance += amount;
        System.out.println("  [转账成功] " + accountName + " → " + target.accountName + " 转账 " + amount + " 元");
        return true;
    }

    /**
     * 获取账户名。
     * @return 账户名
     */
    public String getAccountName() {
        return accountName;
    }

    /**
     * 获取当前余额。
     * @return 余额(元)
     */
    public double getBalance() {
        return balance;
    }

    /**
     * 重写 toString:便于演示打印账户快照。
     * @return 形如 Account[账户名=张三, 余额=1000.0 元] 的字符串
     */
    @Override
    public String toString() {
        return "Account[账户名=" + accountName + ", 余额=" + balance + " 元]";
    }
}
