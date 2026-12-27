package com.example.designpattern.halfsynchalfasync;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【半同步半异步模式】(Half-Sync/Half-Async，并发模式)——异步层变体二（ThreadPoolAsyncLayer）：JDK 线程池版
 * 职责：与 AsyncTaskLayer 一样负责"受理快"，但不手写排队区和柜台循环——受理后直接
 *       交给 JDK 线程池（ExecutorService）执行，线程池内部的队列天然承担"排队区"的角色。
 * 角色：异步层（Async Layer）——同一角色的一种实现变体，与手写版 AsyncTaskLayer 对照学习。
 * 类结构：持有一个固定 2 线程的 ExecutorService（线程池，白话：预先雇好、循环使用的一批线程）；
 *         receive(Task) 打印受理时间后 executor 提交"办理"任务并立即返回；
 *         stopAndAwait() 温和停机：shutdown 后线程池把已受理的任务办完再关门。
 * 设计思路：变体二展示"模式思想与 JDK 现成件的等价关系"——固定 2 线程池 + 内部队列
 *         正是"固定柜台 + 排队区"的现成实现，代码量少一大半；差别在于：手写版排队区
 *         无界、受理永不阻塞，线程池内部队列有界，塞满后新任务会触发拒绝策略
 *         （白话：队列满时对新任务的统一处理办法，如报错或丢弃）——这是生产上
 *         "半同步半异步"要重点调优的地方。
 * 适用场景：Netty 默认的 worker 线程组、Spring @Async 注解背后的线程池、
 *         一切"受理后交给线程池"的后端服务。
 * 通俗理解：同一家银行的另一家支行——引导员取完号，把号单直接丢给"自动叫号机"
 *         （线程池内部队列），2 个柜台照常办理；自动叫号机肚子里自带排队区，
 *         不用再单独辟一块地方排队。
 */
public class ThreadPoolAsyncLayer {

    /** 时间格式：HH:mm:ss.SSS，用毫秒级时间戳证明"受理"有多快 */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /** 柜台线程池：固定 2 个线程，内部队列自动承担排队区职责 */
    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    /** 引导员名字：打印输出用 */
    private final String name;

    /**
     * 构造线程池版异步层
     *
     * @param name 引导员名字（用于输出）
     */
    public ThreadPoolAsyncLayer(String name) {
        this.name = name;
    }

    /**
     * 受理一个任务：打印受理时间并立即提交给线程池，立刻返回
     * 演示要点：提交即返回——办理耗时由线程池里的柜台线程稍后承担。
     *
     * @param task 要受理的任务
     */
    public void receive(final Task task) {
        System.out.println("[" + LocalTime.now().format(TIME) + "] [" + name + "] 受理 "
                + task + "（提交线程池即返回）");
        pool.execute(() -> handleInPool(task)); // 提交即返回：柜台线程稍后办理
    }

    /**
     * 线程池柜台线程的执行体：打印开始、模拟耗时、打印完成
     *
     * @param task 要办理的任务
     */
    private void handleInPool(Task task) {
        String workerName = Thread.currentThread().getName();
        System.out.println("    [" + workerName + "] 开始办理 " + task);
        try {
            Thread.sleep(task.getCostMillis()); // 模拟耗时业务：柜台被这笔业务占用
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        System.out.println("    [" + workerName + "] 办理完成 " + task);
    }

    /**
     * 温和停机并等待全部任务办完：shutdown 不再接新单，但已受理的任务会全部办完
     * 说明：与手写版"投递下班通知单"不同，这里直接复用线程池的 shutdown 语义。
     *
     * @return true 表示全部任务在限时内办完；false 表示超时
     */
    public boolean stopAndAwait() {
        pool.shutdown(); // 温和停机：不再接新单，把手头和排队的单办完再关门
        try {
            return pool.awaitTermination(15, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
            return false;
        }
    }
}
