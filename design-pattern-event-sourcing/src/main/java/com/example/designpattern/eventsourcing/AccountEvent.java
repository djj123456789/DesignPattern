package com.example.designpattern.eventsourcing;

/**
 * 【事件溯源模式】（Event Sourcing，架构模式）——账户事件：一笔不可变的业务事实（存款/取款）
 * <p>
 * 职责：记录"发生了什么"的事实数据（白话：只记事实、不记结论，如"存了 100 元"是事实，
 * "余额是 350 元"是结论），事件一经写入事件库就永不修改、永不删除。
 * <p>
 * 角色：事件（Event）——事件溯源的核心角色，系统唯一的事实来源（单一事实来源）。
 * <p>
 * 类结构：三个字段：事件类型 type（DEPOSIT 存款 / WITHDRAW 取款，用枚举表达，避免字符串手误）、
 * 金额 amount、发生时间 timestamp；提供存款/取款两个静态工厂方法，让"造事件"的语义一目了然。
 * <p>
 * 设计思路：把"业务动作"固化成一条不可变数据（不可变：创建后字段不能再改，保证历史可信），
 * 状态（余额）不直接存储，而是由账户按顺序"应用（apply）"这些事件推导出来；
 * 事件类型用枚举而不用字符串，拼写错误在编译期就能被发现。
 * <p>
 * 适用场景：银行流水、订单履历、审计日志等"每一笔都必须有据可查"的场景；
 * 对照银行核心系统（账务明细表只追加不修改）、Axon Framework 的 DomainEvent。
 * <p>
 * 通俗理解：就像银行存折——不写"你现在总共有多少钱"，只逐行记"某日存入 100、某日取出 80"，
 * 想知道余额把每一行加一遍就行。每一条流水就是一条 AccountEvent。
 */
public class AccountEvent {

    /**
     * 事件类型枚举：目前支持存款与取款两类业务动作
     */
    public enum EventType {
        /** 存款：余额增加 */
        DEPOSIT,
        /** 取款：余额减少 */
        WITHDRAW
    }

    /** 事件类型：这笔事实是"存"还是"取" */
    private final EventType type;

    /** 金额（元） */
    private final double amount;

    /** 发生时间戳（毫秒）：让同一时刻的事件先后顺序可辨认 */
    private final long timestamp;

    /**
     * 构造一笔事件
     * @param type 事件类型（DEPOSIT / WITHDRAW）
     * @param amount 金额（元）
     */
    public AccountEvent(EventType type, double amount) {
        this.type = type;
        this.amount = amount;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 静态工厂：造一笔"存款"事件
     * @param amount 存入金额（元）
     * @return 存款事件
     */
    public static AccountEvent deposit(double amount) {
        return new AccountEvent(EventType.DEPOSIT, amount);
    }

    /**
     * 静态工厂：造一笔"取款"事件
     * @param amount 取出金额（元）
     * @return 取款事件
     */
    public static AccountEvent withdraw(double amount) {
        return new AccountEvent(EventType.WITHDRAW, amount);
    }

    /**
     * 获取事件类型
     * @return 事件类型（DEPOSIT / WITHDRAW）
     */
    public EventType getType() {
        return type;
    }

    /**
     * 获取金额
     * @return 金额（元）
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 获取发生时间
     * @return 时间戳（毫秒）
     */
    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        String action = type == EventType.DEPOSIT ? "存款 +" : "取款 -";
        return "[" + action + amount + " 元 @ " + timestamp + "]";
    }
}
