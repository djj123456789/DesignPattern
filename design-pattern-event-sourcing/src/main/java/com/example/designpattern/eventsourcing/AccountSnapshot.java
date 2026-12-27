package com.example.designpattern.eventsourcing;

/**
 * 【事件溯源模式】（Event Sourcing，架构模式）——账户快照：某历史时刻的"余额结论"缓存
 * <p>
 * 职责：保存某历史时刻的余额与该时刻已重放的事件条数，是事件溯源的经典性能优化——
 * 事件积累得越来越多后，不必每次都从第一条开始重放。
 * <p>
 * 角色：快照（Snapshot）——不是模式核心角色，而是配套的优化数据（定期给"结论"拍照存档）。
 * <p>
 * 类结构：两个字段：balance（该时刻余额）、lastEventIndex（该时刻已应用的事件条数，即重建时的重放起点）。
 * <p>
 * 设计思路：全量重放简单但会越来越慢；每隔一段时间给余额拍张"照片"（快照），
 * 重建时从照片起步、只重放照片之后的事件——用一点存储空间换重放速度（空间换时间）。
 * <p>
 * 适用场景：事件量巨大的生产系统；对照 Axon Framework 的 SnapshotTrigger（按条件自动生成快照）。
 * <p>
 * 通俗理解：银行存折打满了，柜员会另起一页写"上页结转余额 350 元"——
 * 后面查账不用从第一页翻起，从结转页接着算就行。这行"结转余额"就是快照。
 */
public class AccountSnapshot {

    /** 快照时刻的余额（已算好的"结论"） */
    private final double balance;

    /** 快照时刻已应用的事件条数（重建时从此下标之后继续重放） */
    private final int lastEventIndex;

    /**
     * 构造快照
     * @param balance 快照时刻的余额（元）
     * @param lastEventIndex 快照时刻已应用的事件条数
     */
    public AccountSnapshot(double balance, int lastEventIndex) {
        this.balance = balance;
        this.lastEventIndex = lastEventIndex;
    }

    /**
     * 获取快照余额
     * @return 快照时刻的余额（元）
     */
    public double getBalance() {
        return balance;
    }

    /**
     * 获取快照事件条数（重放起点）
     * @return 快照时刻已应用的事件条数
     */
    public int getLastEventIndex() {
        return lastEventIndex;
    }
}
