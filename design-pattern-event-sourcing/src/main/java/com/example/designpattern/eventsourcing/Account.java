package com.example.designpattern.eventsourcing;

import java.util.ArrayList;
import java.util.List;

/**
 * 【事件溯源模式】（Event Sourcing，架构模式）——账户聚合：余额不落库，靠按序应用事件实时推导
 * <p>
 * 职责：持有"当前余额"这份运行期状态（只在内存里，不持久化），
 * 状态唯一的改变途径是 apply 应用事件；同时记录自己已应用过的事件，
 * 并提供两种"重建"（从事件流水重新推导出状态）方式供对比。
 * <p>
 * 角色：聚合（Aggregate）——业务状态与业务规则的守护者，外界只能通过"应用事件"改变它。
 * <p>
 * 类结构：字段 id（账号）/currentBalance（内存余额）/appliedEvents（已应用事件列表）；
 * 实例方法 apply（按类型应用事件：存款加、取款减，余额不足则拒绝）；
 * 静态方法 rebuildFromEvents（全量重放）与 rebuildFromSnapshot（快照 + 增量重放）演示两种重建变体。
 * <p>
 * 设计思路：余额是"派生数据"（由流水算出来的结论），不是事实，所以不单独存储——
 * 每次要余额就重放（replay）事件即可；这样账本永远只有"事实"，
 * 任何时刻的余额都能被重新算出来，天然可审计、可回溯、可修复（删掉状态也不怕）。
 * <p>
 * 适用场景：银行核心系统、电商订单状态机、审计要求高的金融/账务系统；
 * 对照 Axon Framework（聚合用 @EventSourcingHandler 应用事件重建状态）、
 * Kafka 等事件流平台（事件日志即数据库）。
 * <p>
 * 通俗理解：账户就是"算盘 + 流水本"——算盘珠（余额）随时可以拨乱重来，
 * 因为流水本（事件列表）上一笔笔记得清清楚楚，照着重打一遍，算盘珠自动回到正确位置。
 */
public class Account {

    /** 账号 */
    private final String id;

    /** 当前余额（内存状态，不入库——它是"结论"不是"事实"） */
    private double currentBalance;

    /** 已应用的事件列表（重放依据） */
    private final List<AccountEvent> appliedEvents = new ArrayList<AccountEvent>();

    /**
     * 构造一个新账户：余额从 0 开始，状态全靠后续事件推出来
     * @param id 账号
     */
    public Account(String id) {
        this.id = id;
        this.currentBalance = 0.0;
    }

    /**
     * 应用一笔事件：按事件类型调整余额（存款加、取款减），并记入已应用列表
     * 注意：取款超出余额时拒绝应用——业务校验发生在"事件产生之前"，
     * 非法动作根本不会变成事件，保证事件流干净可信。
     * @param event 要应用的事件
     * @throws IllegalArgumentException 取款金额超过当前余额
     */
    public void apply(AccountEvent event) {
        if (event.getType() == AccountEvent.EventType.DEPOSIT) {
            currentBalance += event.getAmount();
        } else if (event.getType() == AccountEvent.EventType.WITHDRAW) {
            if (currentBalance < event.getAmount()) {
                throw new IllegalArgumentException("余额不足：当前余额 " + currentBalance
                        + " 元，无法取款 " + event.getAmount() + " 元（事件未产生）");
            }
            currentBalance -= event.getAmount();
        }
        appliedEvents.add(event);
        System.out.println("  [账户] 应用事件 " + event + " → 当前余额 " + currentBalance + " 元");
    }

    /**
     * 变体一：全量重放重建——从零开始按顺序重放全部事件，推导出余额
     * 优点：实现最简单、任何时刻都能重来；缺点：事件海量时从头重放较慢（因此有变体二的快照优化）。
     * @param id 账号
     * @param events 全部历史事件（按发生顺序）
     * @return 重建后的账户，余额与实时账户一致
     */
    public static Account rebuildFromEvents(String id, List<AccountEvent> events) {
        System.out.println("  [重建] 变体一：全量重放——从零开始按顺序重放全部 " + events.size() + " 条事件...");
        Account account = new Account(id);
        for (AccountEvent event : events) {
            account.apply(event);
        }
        return account;
    }

    /**
     * 变体二：快照 + 增量重放——从快照记录的余额起步，只重放快照之后的事件
     * 优点：事件海量时不必从头重放，速度快；缺点：需要定期保存快照（空间换时间的经典取舍）。
     * @param id 账号
     * @param events 全部历史事件（按发生顺序）
     * @param snapshot 某历史时刻的账户快照（该时刻的余额 + 已重放事件条数）
     * @return 重建后的账户，余额与实时账户一致
     */
    public static Account rebuildFromSnapshot(String id, List<AccountEvent> events, AccountSnapshot snapshot) {
        System.out.println("  [重建] 变体二：快照 + 增量重放——从快照余额 " + snapshot.getBalance()
                + " 元起步，只重放第 " + snapshot.getLastEventIndex() + " 条之后的事件...");
        Account account = new Account(id);
        account.currentBalance = snapshot.getBalance();          // 直接从快照恢复"结论"
        for (int i = snapshot.getLastEventIndex(); i < events.size(); i++) {
            account.apply(events.get(i));                        // 只重放快照之后的新事件
        }
        return account;
    }

    /**
     * 获取账号
     * @return 账号
     */
    public String getId() {
        return id;
    }

    /**
     * 获取当前余额（应用全部事件后推导出的值）
     * @return 当前余额（元）
     */
    public double getCurrentBalance() {
        return currentBalance;
    }

    /**
     * 获取已应用事件列表（返回副本，防止外部篡改内部记录）
     * @return 已应用事件列表的副本
     */
    public List<AccountEvent> getAppliedEvents() {
        return new ArrayList<AccountEvent>(appliedEvents);
    }
}
