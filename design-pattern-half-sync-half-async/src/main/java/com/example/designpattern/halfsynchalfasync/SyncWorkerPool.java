package com.example.designpattern.halfsynchalfasync;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 【半同步半异步模式】(Half-Sync/Half-Async，并发模式)——同步层（SyncWorkerPool）：固定柜台线程池
 * 职责：持有固定数量的 worker（工作者，白话：干活的线程）线程，循环从排队区 take() 任务
 *       并"办理"（模拟耗时业务）；构造时即启动全部 worker——柜台一开门就上岗。
 * 角色：同步层（Sync Layer）——模式中负责"处理能力"的一侧，对应业务线程池。
 * 类结构：持有排队区、worker 数量、worker 线程数组与 CountDownLatch（倒计数门闩，白话：
 *         计到 0 才算齐）；构造时逐个启动 worker；worker 循环"取号 → 开始办理 → 耗时办理 →
 *         办理完成"，收到下班通知单后退出循环并 countDown 报告下班。
 * 设计思路：手写 worker 循环展示模式原理——"固定线程 + 阻塞队列"正是 JDK 线程池内部的做法
 *         （ThreadPoolExecutor 内部就是"工作线程 + 任务队列"），看懂它就看懂了线程池；
 *         与变体二（直接用 JDK 线程池）对照学习效果最佳。
 * 适用场景：Netty 的 worker 线程组、后端业务线程池、银行柜台等"按能力慢慢消化"的角色。
 * 通俗理解：银行的 2 个柜台窗口——开门就上岗（构造时启动），按号办理（take 任务），
 *         一个办完叫下一个（循环）；看到"下班通知单"（哨兵）就收拾下班。
 */
public class SyncWorkerPool {

    /** 要消费的排队区：柜台线程从这里取号 */
    private final TaskQueue queue;

    /** worker 线程数组：构造时全部启动 */
    private final Thread[] workers;

    /** 下班门闩：每个 worker 收到哨兵后 countDown 一次，计数归零表示全员下班 */
    private final CountDownLatch doneLatch;

    /**
     * 构造同步层：立即启动 workerCount 个柜台线程
     * 说明：柜台线程在构造时启动（开门就上岗），主线程不用手动 start。
     *
     * @param queue       要消费的排队区
     * @param workerCount 柜台（worker）线程数量
     */
    public SyncWorkerPool(final TaskQueue queue, final int workerCount) {
        this.queue = queue;
        this.workers = new Thread[workerCount];
        this.doneLatch = new CountDownLatch(workerCount);
        for (int i = 0; i < workerCount; i++) {
            final int no = i + 1; // 柜台编号：lambda 里引用外部变量要求它不可变
            workers[i] = new Thread(() -> workLoop("柜台-" + no), "柜台-" + no);
            workers[i].start(); // 演示特征：构造即启动全部柜台，同步层立刻进入待命状态
        }
    }

    /**
     * 柜台线程的工作循环：循环取号办理；收到下班通知单（编号为负的哨兵）后下班
     * 说明：哨兵排在队列末尾，柜台把前面所有真实任务办完才会领到它——温和停机。
     *
     * @param workerName 柜台名字（用于输出）
     */
    private void workLoop(String workerName) {
        try {
            while (true) {
                Task task = queue.take(); // 队列空 → 柜台在此休眠等待，不空转耗 CPU
                if (task.isPoisonPill()) { // 下班通知单：排队区清场信号
                    System.out.println("    [" + workerName + "] 收到下班通知单，柜台下班");
                    doneLatch.countDown(); // 门闩计数减 1，减到 0 表示全员下班
                    return;
                }
                System.out.println("    [" + workerName + "] 开始办理 " + task);
                Thread.sleep(task.getCostMillis()); // 模拟耗时业务：柜台被这笔业务占用
                System.out.println("    [" + workerName + "] 办理完成 " + task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }

    /**
     * 打烊：向排队区投递与柜台数相等的下班通知单，每个柜台各领一张后下班
     * 说明：通知单排在真实任务后面，柜台会先把手头和排队的业务办完——温和停机。
     */
    public void stop() {
        for (int i = 0; i < workers.length; i++) {
            queue.enqueue(Task.poisonPill());
        }
    }

    /**
     * 等待全部柜台下班
     *
     * @param timeout 最多等待的时间
     * @param unit    时间单位
     * @return true 表示全员按时下班；false 表示超时
     * @throws InterruptedException 等待被中断
     */
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return doneLatch.await(timeout, unit);
    }
}
