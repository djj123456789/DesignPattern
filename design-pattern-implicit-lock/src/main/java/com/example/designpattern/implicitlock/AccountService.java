package com.example.designpattern.implicitlock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 【隐式锁模式】（Implicit Lock，PoEAA 架构模式）——业务服务：转账业务，内部无任何锁代码
 * <p>
 * 职责：提供开户与转账两个业务方法；transfer 全程只有业务逻辑（查余额、判断、扣款、入账），
 * 没有任何 synchronized/Lock——线程安全完全依赖外部框架（LockingExecutor）施加的隐式锁。
 * <p>
 * 角色：业务层（Business Layer）——模式中"被保护"的一方，刻意保持"零锁代码"。
 * <p>
 * 类结构：账户余额表 balances（Map&lt;账号, 余额&gt;）+ openAccount/getBalance/transfer；
 * 本模块中由 ImplicitLockDemo 在 LockingExecutor 保护下并发调用 transfer 验证余额正确，
 * 并做"不经框架裸奔"的对照实验。
 * <p>
 * 设计思路：transfer 里的"读取-判断-写入"（专业叫 check-then-act，先检查再行动）是典型的
 * 非原子操作（多步操作，中间可能被别的线程打断）——不加锁并发执行会丢失更新
 * （两个线程读到同一个余额、各扣一次、只写回一次，造成"超扣/错账"）；
 * 但业务方法自己绝不出手加锁，把难题交给框架，这就是隐式锁的分工哲学。
 * <p>
 * 适用场景：所有"业务代码纯净、并发保护外置"的服务；对照 Spring @Transactional 下的
 * Service 方法（方法体内不写事务代码）、数据库行锁保护的 UPDATE。
 * <p>
 * 通俗理解：银行柜员（业务代码）只按流程办业务（查、扣、存），从来不自己锁金库门——
 * 金库门由银行安保系统（框架）自动开合；如果安保系统罢工（无锁），
 * 两个柜员同时拿同一本账本改数，就会改出乱账。
 */
public class AccountService {

    /** 账户余额表：账号 → 余额
     *  注意：ConcurrentHashMap 只保证单次读/写本身线程安全，不能把"读取-判断-写入"变成一步原子操作，
     *  因此转账仍需外部隐式锁保护 */
    private final Map<String, Integer> balances = new ConcurrentHashMap<String, Integer>();

    /**
     * 开户：登记账号与初始余额
     * @param accountNo 账号
     * @param initialBalance 初始余额
     */
    public void openAccount(String accountNo, int initialBalance) {
        balances.put(accountNo, initialBalance);
    }

    /**
     * 查询余额
     * @param accountNo 账号
     * @return 当前余额
     */
    public int getBalance(String accountNo) {
        return balances.get(accountNo);
    }

    /**
     * 转账：从 from 扣款、给 to 入账——注意：本方法内没有任何 synchronized/Lock 代码
     * 为什么能安全：正确用法是把本方法交给 LockingExecutor.execute(key, ...) 执行，
     * 由框架在外部加锁；本方法自身保持纯净（只写业务，不写锁）。
     * 为什么裸奔会错：中间的 Thread.yield()（主动让出 CPU 的教学手法）放大了
     * "读取-判断-写入"之间的竞态窗口（多线程互相穿插的空档），不加锁时必然丢失更新。
     *
     * @param from 转出账号
     * @param to 转入账号
     * @param amount 转账金额
     * @throws IllegalStateException 余额不足时抛出
     */
    public void transfer(String from, String to, int amount) {
        // 第 1 步：读余额（多个线程可能读到同一个旧值——丢失更新的根源）
        int fromBalance = balances.get(from);
        // Thread.yield()：教学用，主动让出 CPU 放大竞态窗口，让"裸奔"对照实验能稳定复现丢失更新；
        // 在隐式锁保护下它无副作用（同一 key 的任务本就串行）
        Thread.yield();
        // 第 2 步：判断余额是否足够（check）
        if (fromBalance < amount) {
            throw new IllegalStateException("账户 " + from + " 余额不足：当前 " + fromBalance + "，需转出 " + amount);
        }
        // 第 3 步：写入新余额（act）——读与写之间若被别的线程穿插，本线程的更新就可能被覆盖丢失
        balances.put(from, fromBalance - amount);
        int toBalance = balances.get(to);
        balances.put(to, toBalance + amount);
    }
}
