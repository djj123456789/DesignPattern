package com.example.designpattern.pessimisticofflinelock;

import java.util.HashMap;
import java.util.Map;

/**
 * 【悲观离线锁模式】（Pessimistic Offline Lock，PoEAA 架构模式；白话：像图书馆借书登记——
 * 书被借走（锁定）期间别人不能借同一本，还书（释放）后才行）——锁管理器：记录"哪条记录被谁锁定"
 * <p>
 * 职责：维护一张锁表（记录 id → 持有者），提供 acquire（加锁/检出）与 release（释放）两个核心操作；
 * 加锁是"独占"的——记录已被他人持有时，后来者直接收到锁冲突异常，连数据都摸不到。
 * <p>
 * 角色：锁管理器（Lock Manager）——模式核心角色，悲观锁的"登记处"。
 * <p>
 * 类结构：锁表 locks（Map&lt;Integer, String&gt;，记录id → 持有者）+
 * acquire/release/isLocked/getHolder/getLockCount；
 * 全部方法 synchronized 保证锁表本身线程安全；本模块中由 DocumentRepository 调用，
 * PessimisticOfflineLockDemo 演示检出-冲突-提交流程。
 * <p>
 * 设计思路：悲观（pessimistic）= 假设冲突"必然"发生，干脆在读取之前就把记录锁死，
 * 冲突被挡在源头；与乐观离线锁"读时不锁、提交时校验"形成鲜明对比——
 * 悲观适合冲突代价高（改错了很贵）的场景，乐观适合冲突少的场景。
 * <p>
 * 适用场景：文档签出编辑、长事务表单、低频高价值记录（合同、主数据）编辑；
 * 对照 SVN 的 lock-modify-unlock 模式（先锁文件再改）、数据库 SELECT ... FOR UPDATE
 * （查询的同时锁行，别人改不了）。
 * <p>
 * 通俗理解：图书馆的借书登记本——借书（acquire）时登记本上写下"《X》被张三借走"，
 * 李四再来借同一本，管理员查登记本直接拒绝（锁冲突）；张三还书（release）划掉登记，李四才能借。
 */
public class LockManager {

    /** 锁表：记录 id → 持有者姓名（谁检出/锁定了这条记录） */
    private final Map<Integer, String> locks = new HashMap<Integer, String>();

    /**
     * 加锁（检出）：把记录锁定给 owner，已有他人持有时抛出锁冲突
     * 为什么 synchronized：锁表本身也是共享数据，多客户端并发登记时必须串行，否则登记会乱。
     * 为什么同一持有者重复加锁不报错：视为"已持有、再确认"，幂等放行（重复操作结果相同），
     * 避免客户端误重试时把自己锁死。
     *
     * @param recordId 记录编号
     * @param owner 申请加锁的持有者
     * @throws LockConflictException 记录已被其他持有者锁定时抛出
     */
    public synchronized void acquire(int recordId, String owner) {
        String holder = locks.get(recordId);
        if (holder == null) {
            // 无人持有：登记给 owner，加锁成功
            locks.put(recordId, owner);
            return;
        }
        if (!holder.equals(owner)) {
            // 已被他人持有：悲观锁的"独占"生效——冲突挡在读取之前
            throw new LockConflictException(
                    "记录 " + recordId + " 已被「" + holder + "」锁定，您（" + owner + "）无法检出");
        }
        // 同一持有者重复加锁：幂等放行，不重复登记
    }

    /**
     * 释放锁（还书/提交）：只有持有者本人才能释放
     *
     * @param recordId 记录编号
     * @param owner 申请释放的持有者
     * @throws LockConflictException 申请者不是持有者时抛出（防止 B 替 A 提交）
     */
    public synchronized void release(int recordId, String owner) {
        String holder = locks.get(recordId);
        if (holder == null) {
            return; // 本就没有锁，无事可做
        }
        if (!holder.equals(owner)) {
            throw new LockConflictException(
                    "只有持有者「" + holder + "」才能释放记录 " + recordId + " 的锁，您（" + owner + "）无权提交");
        }
        locks.remove(recordId);
    }

    /**
     * 查询记录当前是否被锁定
     * @param recordId 记录编号
     * @return true=已被某人锁定
     */
    public synchronized boolean isLocked(int recordId) {
        return locks.containsKey(recordId);
    }

    /**
     * 查询记录当前的持有者
     * @param recordId 记录编号
     * @return 持有者姓名；未锁定时返回 null
     */
    public synchronized String getHolder(int recordId) {
        return locks.get(recordId);
    }

    /**
     * 查询当前锁定中的记录总数
     * @return 锁表条数
     */
    public synchronized int getLockCount() {
        return locks.size();
    }
}
