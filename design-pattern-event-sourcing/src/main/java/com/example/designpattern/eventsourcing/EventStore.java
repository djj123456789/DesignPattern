package com.example.designpattern.eventsourcing;

import java.util.ArrayList;
import java.util.List;

/**
 * 【事件溯源模式】（Event Sourcing，架构模式）——事件仓库：只追加（append）、可整体回放（replay）的流水账本
 * <p>
 * 职责：作为系统唯一的事实来源（白话：全系统的"真相"只存在这里），
 * 提供 append 追加事件（只增不改不删，像会计账本）与 replay 返回全部事件（供重建状态用）。
 * <p>
 * 角色：事件仓库（Event Store）——事件溯源的持久化角色，对应真实系统中的事件日志/事件表。
 * <p>
 * 类结构：内部用 List&lt;AccountEvent&gt; 按发生顺序保存事件（内存演示版，真实系统通常落库或落消息队列）；
 * append 追加并打印、replay 返回副本、count 返回事件条数。
 * <p>
 * 设计思路：事件仓库是"追加写"模型——只有 insert 没有 update/delete（append-only），
 * 历史永远可追溯、可回放；对比传统数据库"改余额"的更新写模型——
 * 更新写只留下最新值，追加写留下"每一笔怎么来的"全过程，审计时一目了然。
 * <p>
 * 适用场景：对照银行核心系统的账务流水表、Axon Framework 的 EventStore、
 * Kafka 的日志型存储（Log-Structured，追加写不改写）。
 * <p>
 * 通俗理解：就是银行的流水账本——每一笔交易按顺序抄上去，写错了也不涂改（涂改会破坏证据），
 * 只能在后面补记；谁想查账，把账本从头到尾翻一遍，什么都藏不住。
 */
public class EventStore {

    /** 事件流水：按发生顺序追加，永不修改、永不删除 */
    private final List<AccountEvent> events = new ArrayList<AccountEvent>();

    /**
     * 追加一笔事件：只增不改（append-only），是写流水账本的唯一动作
     * @param event 要追加的事件
     */
    public void append(AccountEvent event) {
        events.add(event);
        System.out.println("  [事件库] 追加事件 " + event + "（事件库累计 " + events.size() + " 条）");
    }

    /**
     * 回放全部事件：按发生顺序返回完整流水（返回副本，防止外部篡改账本）
     * @return 全部事件的列表副本
     */
    public List<AccountEvent> replay() {
        return new ArrayList<AccountEvent>(events);
    }

    /**
     * 查询事件总条数
     * @return 已存储的事件条数
     */
    public int count() {
        return events.size();
    }
}
