package com.example.designpattern.copyonwrite;

import java.util.concurrent.CountDownLatch;

/**
 * 【写时复制模式】(Copy-On-Write，并发模式)——读者线程（ReaderTask）：慢慢看名单的家长
 * 职责：拿一次快照后逐行慢慢"读"（每个名字读 400ms，模拟慢读者），
 *      读完第一个名字后扣响发令枪（CountDownLatch）通知主线程"我读到一半了"，
 *      好让写者恰好在它读到一半时换名单。
 * 角色：读者（Reader）——只读不写的一方，全程无锁。
 * 类结构：实现 Runnable，持有列表、发令枪（CountDownLatch）与读前快照长度。
 * 设计思路：迭代期间读者手里是"抬头那一刻的旧照片"——写者随后换上新名单，
 *      读者依然按旧照片一行行读完；输出会看到它读的始终是同一份名单，
 *      这正是"读者永远看到稳定版本"的现场。
 * 适用场景：配置查看、报表生成、监控面板刷新等读多写少场景的读者方。
 * 通俗理解：家长站在公告栏前一个一个念名字——老师中途换新公告，
 *      家长念的仍是自己刚抬头看到的那份旧名单，不会念串。
 */
public class ReaderTask implements Runnable {

    /** 读一个名字的耗时（毫秒）：故意读得很慢，给写者留出换名单的时间 */
    private static final long READ_MILLIS = 400L;

    /** 要读的名单：只读不写 */
    private final CopyOnWriteList<String> list;

    /** 发令枪：读完第一个名字后扣响，通知主线程"读者读到一半了，写者可以动手" */
    private final CountDownLatch firstReadDone;

    /** 读前快照长度：写者后来加的人不算，读者只读自己抬头时看到的那份 */
    private final int expectedCount;

    /**
     * 构造读者线程
     *
     * @param list           要读的名单
     * @param firstReadDone  发令枪：读完第一个名字后 countDown 一次
     */
    public ReaderTask(CopyOnWriteList<String> list, CountDownLatch firstReadDone) {
        this.list = list;
        this.firstReadDone = firstReadDone;
        this.expectedCount = list.size(); // 记录读前名单长度：之后写者加的人与本次无关
    }

    /**
     * 线程执行体：拿快照 → 慢慢逐个念 → 报告读到的是否稳定旧版本
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            Object[] snapshot = list.snapshot(); // 拿快照：之后写者换名单也不影响我手里这份
            System.out.println("    [读者] " + name + " 抬头看了一眼名单，共 " + snapshot.length
                    + " 人，开始逐个念：");
            for (int i = 0; i < expectedCount; i++) {
                if (i == 0) {
                    firstReadDone.countDown(); // 念完第一个：通知主线程"读者读到一半了"
                }
                System.out.println("    [读者] " + name + " 念到第 " + (i + 1) + " 个：" + snapshot[i]);
                Thread.sleep(READ_MILLIS); // 慢慢念：给写者留出换名单的时间
            }
            boolean changed = list.size() != expectedCount;
            System.out.println("    [读者] " + name + " 念完手上这份名单（共 " + expectedCount
                    + " 人）。中途名单" + (changed ? "换过了，但我读的仍是旧名单，完整稳定" : "没换"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
