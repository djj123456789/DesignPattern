package com.example.designpattern.readwritelock;

/**
 * 【读写锁模式】(Read-Write Lock，并发模式)——读写锁（ReadWriteLock）：自实现的锁
 * 职责：允许多个读线程同时进入读区（读-读不互斥），但读与写、写与写完全互斥；
 *      写线程等待时新来的读线程也要排队（写优先），防止写者被源源不断的读者饿死（白话：永远轮不到）。
 * 角色：锁（Lock）——模式的绝对核心，对外提供 readLock/readUnlock/writeLock/writeUnlock 两对方法。
 * 类结构：三个计数器（int 型）+ 一个监视器对象（monitor），全部方法用 synchronized(monitor) 块
 *        实现；读锁用 while 循环 + wait/notifyAll 等待"没有写者且没有排队的写者"，
 *        写锁等待"没有读者且没有写者"（与保护性暂挂模式同一套等待-通知手法）。
 * 设计思路：核心是三个守护条件（白话：进门前必须满足的检查条件）：读者进入前检查
 *         "当前无写者、无排队写者"；写者进入前检查"当前无读者、无写者"。检查必须用 while 循环
 *         （wait 被唤醒后要重新确认条件），释放时一律 notifyAll（读者、写者可能同时在等）。
 *         JDK 的 ReentrantReadWriteLock 与本类思路完全一致，只是工程实现更精细（可重入、降级等）。
 * 适用场景：读多写少的共享数据保护：缓存、配置中心、字典表、黑名单列表等。
 * 通俗理解：图书馆的阅览室——多人可以同时进去看书（读-读并发），互不干扰；
 *         但只要有一个人进去换书/整理书架（写），所有人（包括新来的）都得在门外等，
 *         等他出来再进；两个"写的人"更不能同时进去，否则书架就乱套了。
 */
public class ReadWriteLock {

    /** 正在读的线程数：大于 0 时写者禁止进入 */
    private int readers = 0;

    /** 正在写的线程数：只有 0 或 1，为 1 时读者、写者都禁止进入 */
    private int writers = 0;

    /** 正在排队等待的写者数：大于 0 时新读者禁止进入（写优先，防止写者饿死） */
    private int waitingWriters = 0;

    /** 监视器对象：锁、wait/notify 都作用在它身上（不用 this，避免外部误加锁） */
    private final Object monitor = new Object();

    /**
     * 获取读锁：无写者且无排队写者时立即返回；否则挂起等待
     * 守护条件：writers == 0 &amp;&amp; waitingWriters == 0
     *
     * @throws InterruptedException 等待中被中断
     */
    public void readLock() throws InterruptedException {
        synchronized (monitor) {
            // 有写者正在写，或已有写者在排队（写优先）→ 读者暂挂等待
            while (writers > 0 || waitingWriters > 0) {
                monitor.wait();
            }
            readers++; // 条件满足：登记一名读者，进入读区
        }
    }

    /**
     * 释放读锁：读者数减 1；减到 0（最后一个读者离开）时唤醒所有等待者
     */
    public void readUnlock() {
        synchronized (monitor) {
            readers--;
            if (readers == 0) {
                monitor.notifyAll(); // 读者全部走光，唤醒等待中的写者（也许还有读者）
            }
        }
    }

    /**
     * 获取写锁：无读者且无写者时立即返回；否则挂起等待
     * 守护条件：readers == 0 &amp;&amp; writers == 0
     *
     * @throws InterruptedException 等待中被中断
     */
    public void writeLock() throws InterruptedException {
        synchronized (monitor) {
            waitingWriters++; // 先登记排队：从这一刻起，新来的读者会被挡在门外（写优先）
            try {
                while (readers > 0 || writers > 0) {
                    monitor.wait(); // 有人占着（读者或写者）→ 写者暂挂等待
                }
            } finally {
                waitingWriters--; // 无论正常获得锁还是被中断，排队登记都要撤销
            }
            writers++; // 条件满足：登记写者，进入写区
        }
    }

    /**
     * 释放写锁：写者数清零，唤醒所有等待者（读者和写者一起被叫醒，由他们各自重新检查条件）
     */
    public void writeUnlock() {
        synchronized (monitor) {
            writers--;
            monitor.notifyAll();
        }
    }
}
