package com.example.designpattern.pessimisticofflinelock;

/**
 * 【悲观离线锁模式】（Pessimistic Offline Lock，PoEAA 架构模式）——锁冲突异常：
 * 检出已被他人锁定的记录时抛出，明确告知"记录被谁锁定"
 * <p>
 * 职责：把"锁冲突"这一业务事件表达成异常，携带冲突详情（记录编号、当前持有者、被拒者），
 * 让客户端可以用 try-catch 捕获并友好提示，而不是默默失败。
 * <p>
 * 角色：异常（Exception）——模式的辅助角色，承载冲突信号。
 * <p>
 * 类结构：继承 RuntimeException（无需强制声明 throws，业务代码更清爽）；本模块中由
 * LockManager 在 acquire/release 冲突时抛出，由 PessimisticOfflineLockDemo 捕获演示。
 * <p>
 * 设计思路：离线锁冲突是"业务可预期"的失败（就像借书时书已被借走），用异常表达
 * 能让调用方在 try-catch 里集中处理；对照 JPA 的 OptimisticLockException（乐观锁冲突异常）。
 * <p>
 * 适用场景：锁冲突、余额不足、库存不足等可预期的业务失败。
 * <p>
 * 通俗理解：图书馆的"本书已借出"提示牌——把"借不到"的原因写清楚挂在门口，
 * 借书人一看就明白，不用自己翻借阅台账。
 */
public class LockConflictException extends RuntimeException {

    /**
     * 构造锁冲突异常
     * @param message 冲突详情（记录编号、持有者、被拒者）
     */
    public LockConflictException(String message) {
        super(message);
    }
}
