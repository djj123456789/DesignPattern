package com.example.designpattern.readwritelock;

/**
 * 【读写锁模式】(Read-Write Lock，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 SharedData（共享数据——内置读锁/写锁、提供 read/readSlowly/write）、ReaderThread（读者）、WriterThread（写者）等模式角色组装起来跑一遍
 * 类结构：ReadWriteLockDemo 扮演编排者，分两幕演示：第一幕让 3 名读者与 1 名写者并发，
 *         观察"多读者同时读、写者独占"的对比；第二幕精确定位"写优先"——读者 B 到达时
 *         已有写者在排队，必须让写者先走。
 * 设计思路：第一幕靠时间戳交叠证明读-读并发（多个读者打印的时间戳几乎相同）；
 *         第二幕用 readSlowly 把"写优先"规则放大成一步步看得见的排队过程。
 * 适用场景：教学演示，直观对比"并发读"与"互斥写"。
 * 运行方式：java com.example.designpattern.readwritelock.ReadWriteLockDemo
 * 通俗理解：像看阅览室的监控录像——第一幕：三个人同时站在公告栏前看（读-读并发），
 *         管理员来了大家散开、他一个人换公告（独占写）；第二幕：定格慢放"排队规则"——
 *         管理员刚到门口排队，新来的读者就被拦下，等管理员办完才放行。
 */
public class ReadWriteLockDemo {

    /**
     * 程序入口：第一幕演示多读并发 + 写独占，第二幕演示写优先防饿死
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 读写锁模式(Read-Write Lock)演示 ==========");
        System.out.println("规则：读-读并发、读-写互斥、写-写互斥；写者排队时读者不插队(写优先)\n");

        // ---- 第一幕：3 名读者 + 1 名写者并发 ----
        // 演示特征：多个读者同时进入读区（打印时间戳交叠），写者进入时独占、读者全部等待
        System.out.println("【第一幕】3 名读者 + 1 名写者并发读写同一份数据");
        SharedData data = new SharedData("《设计模式》初稿 ");
        Thread[] readers = new Thread[3];
        for (int i = 0; i < readers.length; i++) {
            readers[i] = new Thread(new ReaderThread(data, 4), "读者-" + (i + 1));
        }
        Thread writer = new Thread(new WriterThread(data, 3), "写者");
        for (Thread reader : readers) {
            reader.start();
        }
        writer.start();

        // 等第一幕全部结束：读者和写者都跑完自己的次数，各自自然退出（不中断、不强制）
        for (Thread reader : readers) {
            reader.join();
        }
        writer.join();

        // ---- 第二幕：写优先规则定格演示 ----
        // 演示特征：读者A 先进读区慢慢读；写者到达后登记排队；读者B 此时到达，
        //          被"写优先"挡在门外（明明没有写者在写，也不让进）；
        //          读者A 读完 → 写者进入 → 写者写完 → 读者B 才被放行
        System.out.println("\n【第二幕】写优先规则：读者B 必须排在写者后面");
        Thread readerA = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // 读者A 先进读区，并在读区内停留 2.5 秒（模拟读得非常慢）
                    data.readSlowly(2500L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "读者A");
        readerA.start();
        Thread.sleep(500); // 确保读者A 已进入读区

        // 写者此刻到达：当前有读者在读 → 写锁的守护条件不满足 → 写者排队（waitingWriters=1）
        Thread writerW = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("写者 申请写锁：读者A 还在读，写者进入排队等待...");
                    data.write("[写者追加] "); // 在这里阻塞，直到读者A 释放读锁
                    System.out.println("写者 获得写锁并写入完成，释放写锁");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "写者");
        writerW.start();
        Thread.sleep(500); // 确保写者已进入排队

        // 读者B 此时到达：虽然"当前没有写者在写"，但已有写者在排队 → 被写优先规则挡下
        Thread readerB = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("读者B 申请读锁：已有写者在排队(写优先)，读者B 被挡在门外等待...");
                    data.readSlowly(300L); // 在这里阻塞，直到写者写完、释放写锁
                    System.out.println("读者B 终于进入读区(写者已走)，读完后退出");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "读者B");
        readerB.start();

        // 等待放行链条走完：读者A 放锁 → 写者进入 → 写者放锁 → 读者B 进入并退出
        readerA.join();
        writerW.join();
        readerB.join();
        System.out.println("\n==================================================");
        System.out.println("演示结束：多读并发、写独占、写优先三条规则全部验证，线程均已正常退出");
    }
}
