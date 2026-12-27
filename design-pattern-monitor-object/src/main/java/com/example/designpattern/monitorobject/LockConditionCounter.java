package com.example.designpattern.monitorobject;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 【管程模式】(Monitor Object，并发模式)——显式锁管程对象（LockConditionCounter）：ReentrantLock + Condition 手写管程
 * 职责：用 ReentrantLock + Condition 手写一个管程，实现与 MonitorCounter（synchronized 版）
 *      完全相同的语义，作为第二种实现变体对比学习。
 * 角色：管程（Monitor）——同上一个管程对象，只是"门锁"从 synchronized 换成显式锁。
 * 类结构：Lock 管互斥（lock/unlock），Condition 管条件等待（await/signalAll），
 *      共享变量 balance 受 lock 保护；await 同样必须放在 while 循环里反复检查。
 * 设计思路：synchronized 版是 Java 的"语法糖"——编译器自动帮你加锁、解锁、等待、唤醒；
 *      本类把糖拆开给你看：lock() 就是"进门锁门"、unlock() 就是"出门开锁"、
 *      await() 就是"去等候室睡觉（并释放锁）"、signalAll() 就是"广播叫醒等候室"。
 *      一个管程可以挂多个 Condition（多个等候室），不同条件的线程分开等、分开叫醒，
 *      这是 synchronized 做不到的——synchronized 每个对象只有一个隐式等候室。
 * 适用场景：需要多条件变量精细控制的场景：JDK 的 ArrayBlockingQueue 内部就是
 *      ReentrantLock + 两个 Condition（notFull / notEmpty）实现的；
 *      synchronized 对应 JDK 对象头里的 monitor 记录，二者是同一思想的两套工具。
 * 通俗理解：同一家银行，隔间门锁从"保安手动上锁"（synchronized）换成
 *      "电子门禁"（Lock）；等候室也从一间大通铺（单条件）改成
 *      "取钱等候室""查余额等候室"分开叫号（多条件）——机制更细，
 *      但要自己记得开锁（unlock），忘了锁门内的人永远出不去（死锁）。
 */
public class LockConditionCounter {

    /** 显式锁（门禁）：lock() 进门、unlock() 出门；忘记 unlock 会死锁，所以必须 try/finally */
    private final Lock lock = new ReentrantLock();

    /** 条件变量（等候室）：余额不够的取款线程在这里 await 睡觉 */
    private final Condition enoughMoney = lock.newCondition();

    /** 共享余额（元）：受 lock 保护的私有数据 */
    private int balance;

    /**
     * 创建初始余额为 0 的显式锁管程账户
     */
    public LockConditionCounter() {
        this.balance = 0;
    }

    /**
     * 存款：lock 进门 → 修改余额 → 广播叫醒等候室 → finally unlock 出门
     *
     * @param amount 存入金额（元）
     */
    public void increment(int amount) {
        lock.lock(); // 进门锁门（互斥开始）
        try {
            balance += amount;
            System.out.println("    [Lock柜台] " + Thread.currentThread().getName()
                    + " 存入 " + amount + " 元，当前余额 " + balance);
            enoughMoney.signalAll(); // 广播：余额变了，等候室里等钱的都醒醒重新检查
        } finally {
            lock.unlock(); // 出门开锁（无论是否异常都必须开锁，否则其他人永远进不来）
        }
    }

    /**
     * 取款：钱不够就在"等候室"await 睡觉（自动释放锁），被 signalAll 叫醒后 while 重新检查
     *
     * @param amount 取出金额（元）
     * @throws InterruptedException 等待期间线程被中断
     */
    public void decrement(int amount) throws InterruptedException {
        lock.lock(); // 进门锁门（互斥开始）
        try {
            while (balance < amount) { // 守护条件用 while：醒后重新确认钱确实够了
                System.out.println("    [Lock柜台] 余额不足！" + Thread.currentThread().getName()
                        + " 进入等候室睡觉等待（await）...");
                enoughMoney.await(); // 去等候室睡觉并释放锁，等 signalAll 叫醒
            }
            balance -= amount;
            System.out.println("    [Lock柜台] " + Thread.currentThread().getName()
                    + " 取款成功，当前余额 " + balance);
            enoughMoney.signalAll(); // 余额变了：广播叫醒其他等待线程
        } finally {
            lock.unlock(); // 出门开锁（finally 保证任何路径都会开门）
        }
    }

    /**
     * 查询当前余额（同样受 lock 保护，防止读到修改了一半的脏数据）
     *
     * @return 当前余额（元）
     */
    public int getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }
}
