package com.example.designpattern.scopedlocking;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 【域锁模式】(Scoped Locking，并发模式)——演示客户端：先看手写 try-finally 传统写法与"忘解锁"反例，
 * 再看 ScopedLock + try-with-resources 自动加解锁，最后演示异常路径下锁依然被释放。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ScopedLock（域锁——进入 try 块自动加锁、离开自动解锁）、Counter（共享资源——被保护的计数器）、ReentrantLock（底层可重入锁）等模式角色组装起来跑一遍
 * 类结构：ScopedLockingDemo 扮演编排者：变体一用手写 try-finally 配对 lock/unlock，
 *         变体二用域锁 ScopedLock 配合 try-with-resources；共享资源用 Counter，
 *         底层锁用 JDK 的 ReentrantLock（可重入锁），协作演示。
 * 设计思路：分五步演示——(1) 传统 try-finally 写法：正确但每次都要记得配 finally；
 *         (2) 反例：粗心线程忘 unlock，受害者线程 tryLock 超时进不去（锁泄漏）；
 *         (3) 域锁：两个线程各加 1000 次，结果精确 2000 且锁被自动释放；
 *         (4) 异常路径：try 块内抛异常，锁依然被自动释放；(5) 对照 C++ RAII 与 synchronized。
 * 适用场景：教学演示，直观对比"手动配对加解锁"与"域锁自动配对"的可靠性与可读性差异。
 * 运行方式：java com.example.designpattern.scopedlocking.ScopedLockingDemo
 * 通俗理解：看两栋楼的房间门禁——第一栋（变体一）要求住户"进门自己锁、出门自己开"，
 *         一旦有人忘了开门（忘 unlock），后面的人全被锁在门外；第二栋（变体二）装了
 *         感应门（域锁）：人进自动锁、人出自动开，谁都不可能忘了。
 */
public class ScopedLockingDemo {

    /**
     * 程序入口：演示域锁模式——进入 try 块自动加锁、离开自动解锁、异常也解锁
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 等待时被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 域锁模式（Scoped Locking）演示 ==========");
        System.out.println("玩法：进房间自动锁门、离开自动开门——锁的持有范围严格限定在代码块内\n");

        // 1. 变体一：传统手写 try-finally 写法（lock/unlock 手动配对）
        //    演示特征：反衬域锁的价值——写法冗长、每次都要记得配 finally；
        //    临界区内有多个 return 或可能抛异常时，稍不留神就漏掉 unlock
        System.out.println("【第一步】变体一：传统手写 try-finally 写法（lock/unlock 手动配对）");
        Lock lock1 = new ReentrantLock();
        Counter counter1 = new Counter();
        lock1.lock();
        try {
            counter1.increment();
            System.out.println("  临界区内干活：计数 = " + counter1.getCount());
        } finally {
            lock1.unlock(); // 每次都要记得写这行；一旦漏写，锁就泄漏了
        }
        System.out.println("  >> 点评：正确但靠自觉——每次进临界区都要手动写 finally 配对 unlock\n");

        // 2. 反例：粗心线程"忘了解锁"——锁泄漏的后果
        //    演示特征：锁泄漏——线程结束并不会自动释放它持有的 ReentrantLock，
        //    后来者 tryLock 有界等待（限时等待：等不到就放弃）也拿不到锁，被永远关在门外
        System.out.println("【第二步】反例：粗心线程从头到尾忘了 unlock（锁泄漏）");
        final Lock lock2 = new ReentrantLock();
        Thread careless = new Thread(new Runnable() {
            @Override
            public void run() {
                lock2.lock();
                System.out.println("  [粗心线程] 拿到锁，进房办事（模拟 3 秒）...");
                try {
                    Thread.sleep(3000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("  [粗心线程] 办完事直接离开——从头到尾忘了 unlock()！锁永远留在它手里");
            }
        }, "粗心线程");
        careless.start();
        Thread.sleep(200L); // 确保粗心线程先拿到锁
        boolean acquired = lock2.tryLock(1, TimeUnit.SECONDS); // 受害者只肯等 1 秒
        if (acquired) {
            System.out.println("  [受害者线程] 居然拿到了锁（不太可能发生）");
            lock2.unlock();
        } else {
            System.out.println("  [受害者线程] 等了 1 秒还是进不去——锁泄漏了，后来者永远拿不到");
        }
        careless.join(); // 等粗心线程结束（它到死都攥着锁）
        System.out.println("  >> 点评：忘一行 unlock，这把锁从此作废——域锁要根治的就是这个\n");

        // 3. 变体二：ScopedLock + try-with-resources——两个线程各加 1000 次共享计数器
        //    演示特征：进入 try 块自动加锁、出块自动解锁——锁的持有范围严格限定在块内；
        //    计数结果精确 2000 证明锁保护有效（不加锁会因并发覆盖而少于 2000）
        System.out.println("【第三步】变体二：域锁 ScopedLock + try-with-resources（两个线程各加 1000 次）");
        final Lock lock3 = new ReentrantLock();
        final Counter counter = new Counter();
        Thread workerA = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 1000; i++) {
                    // try-with-resources：括号里创建域锁（构造即加锁），
                    // 离开 try 块时编译器保证调用 close()（自动解锁）
                    try (ScopedLock scoped = new ScopedLock(lock3)) {
                        counter.increment();
                    }
                }
            }
        }, "工人甲");
        Thread workerB = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 1000; i++) {
                    try (ScopedLock scoped = new ScopedLock(lock3)) {
                        counter.increment();
                    }
                }
            }
        }, "工人乙");
        workerA.start();
        workerB.start();
        workerA.join();
        workerB.join();
        System.out.println("  >> 两个线程各加 1000 次后计数 = " + counter.getCount()
                + "（精确 2000：域锁保护下临界区互不干扰）");
        // 验证锁已释放：tryLock 不带等待时间，立即返回——拿得到说明锁确实被自动释放了
        boolean free = lock3.tryLock();
        System.out.println("  >> 出块后锁已自动释放：" + free + "（tryLock 立即成功=没人占着锁）");
        if (free) {
            lock3.unlock();
        }
        System.out.println();

        // 4. 异常路径：try 块内抛异常，锁依然被自动释放
        //    演示特征：域锁防遗忘释放的核心——即使 try 块抛出异常，
        //    close() 也一定被调用（try-with-resources 机制保证），锁照样释放；
        //    这正是手写 try-finally 最容易翻车、域锁最稳的场景
        System.out.println("【第四步】异常路径：try 块内抛异常，锁依然被自动释放");
        try (ScopedLock scoped = new ScopedLock(lock3)) {
            counter.increment();
            throw new IllegalStateException("业务处理中途出错（模拟）");
        } catch (IllegalStateException e) {
            System.out.println("  [异常路径] 捕获业务异常：" + e.getMessage());
        }
        boolean freeAfter = lock3.tryLock();
        System.out.println("  >> 异常后锁依然被自动释放：" + freeAfter
                + "（close() 在异常时也执行——域锁防遗忘释放的关键）");
        if (freeAfter) {
            lock3.unlock();
        }
        System.out.println();

        // 5. 对照讲解：域锁思想的真实出处
        //    演示特征：模式思想溯源——RAII、synchronized、try-with-resources 一脉相承
        System.out.println("【第五步】对照真实世界");
        System.out.println("  - C++ RAII：构造拿资源、析构还资源——域锁模式的原型（资源获取即初始化）");
        System.out.println("  - JDK synchronized 块：进入块自动拿监视器锁（对象内置锁）、离开（含异常）自动释放——本身就是域锁思想");
        System.out.println("  - try-with-resources：JDK 7 把\"资源生命周期绑定作用域\"通用化，域锁只是把资源换成了锁");

        System.out.println("\n==================================================");
        System.out.println("总结：域锁=加锁解锁绑定代码块生命周期，进块自动锁、出块（含异常）必解锁，根治忘解锁");
    }
}
