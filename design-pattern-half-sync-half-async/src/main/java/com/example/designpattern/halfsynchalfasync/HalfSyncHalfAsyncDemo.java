package com.example.designpattern.halfsynchalfasync;

import java.util.concurrent.TimeUnit;

/**
 * 【半同步半异步模式】(Half-Sync/Half-Async，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 AsyncTaskLayer（异步层——受理瞬间完成）、TaskQueue（排队区——中间缓冲吸收尖峰）、SyncWorkerPool（同步层——2 个柜台线程慢慢办理）、Task（任务）、ThreadPoolAsyncLayer（线程池版异步层——变体二）等模式角色组装起来跑一遍
 * 类结构：HalfSyncHalfAsyncDemo 扮演编排者：第一幕用手写组件（异步层 + 排队区 +
 *         2 柜台同步层）跑一遍完整流程，第二幕换用变体二（JDK 线程池版异步层）再跑一遍，
 *         两幕对照"受理瞬间完成、办理慢慢消化"的同一幅画面。
 * 设计思路：两幕演示同一批 5 个任务——受理侧用毫秒级时间戳证明"异步层瞬间受理 5 单"，
 *         办理侧用 2 个柜台线程慢慢消化证明"同步层负责处理能力"，排队区在中间吸收尖峰；
 *         两幕唯一的差别是同步层的实现方式（手写柜台循环 vs JDK 线程池）。
 * 适用场景：教学演示，直观对比模式的手写实现与 JDK 现成实现。
 * 运行方式：java com.example.designpattern.halfsynchalfasync.HalfSyncHalfAsyncDemo
 * 通俗理解：看两家银行支行的监控录像——第一家有手写叫号系统（排队区 + 2 窗口），
 *         第二家用自动叫号机（线程池）；同样 5 位顾客瞬间取完号（受理），
 *         然后慢慢排着队等 2 个窗口办理（消化）。
 */
public class HalfSyncHalfAsyncDemo {

    /**
     * 程序入口：两幕演示"受理快 + 办理慢 + 队列缓冲"
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程等待柜台下班时被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 半同步半异步模式(Half-Sync/Half-Async)演示 ==========");
        System.out.println("分工：异步层管响应速度（受理瞬间完成），同步层管处理能力（2 个柜台慢慢办），"
                + "排队区吸收流量尖峰\n");

        // ---- 第一幕：手写版 ----
        System.out.println("【第一幕】变体一：手写版——排队区(TaskQueue) + 2 个手写柜台线程(SyncWorkerPool)");
        TaskQueue queue = new TaskQueue();
        AsyncTaskLayer guide = new AsyncTaskLayer("引导员", queue);
        // 演示特征：同步层构造时立即启动 2 个柜台线程——柜台一开门就上岗待命
        SyncWorkerPool counterPool = new SyncWorkerPool(queue, 2);

        // 步骤1：异步层瞬间受理 5 个任务
        // 演示特征：受理只做"入队"这一件轻活，5 单总共只花几毫秒——异步层负责响应速度，
        //          几百毫秒的办理耗时全部甩给了同步层
        System.out.println("步骤1：异步层(引导员)瞬间受理 5 个任务");
        long acceptStart = System.currentTimeMillis();
        guide.receive(new Task(1, "开户", 700L));
        guide.receive(new Task(2, "取款", 400L));
        guide.receive(new Task(3, "转账", 600L));
        guide.receive(new Task(4, "挂失", 800L));
        guide.receive(new Task(5, "存款", 500L));
        System.out.println(">>> 5 个任务受理完毕，仅耗时 " + (System.currentTimeMillis() - acceptStart)
                + " 毫秒（办理却要几秒——差距全被排队区吸收）");

        // 步骤2：投递下班通知单，等 2 个柜台把 5 单全部办完
        // 演示特征：同步层按自己的节奏慢慢消化（每单数百毫秒）；哨兵排在队尾，
        //          柜台把前面的单全部办完才领哨兵下班——温和停机
        System.out.println("\n步骤2：同步层(2 个柜台)开始慢慢消化排队区...");
        counterPool.stop();
        boolean finished1 = counterPool.awaitTermination(15, TimeUnit.SECONDS);
        System.out.println(finished1 ? ">>> 第一幕完成：5 个任务全部办理完毕，2 个柜台正常下班"
                : ">>> 警告：柜台未在 15 秒内下班");

        // ---- 第二幕：JDK 线程池版 ----
        System.out.println("\n【第二幕】变体二：JDK 线程池版——线程池内部队列就是排队区(ThreadPoolAsyncLayer)");
        ThreadPoolAsyncLayer guide2 = new ThreadPoolAsyncLayer("引导员(线程池支行)");

        // 步骤3：同样瞬间受理 5 个任务
        // 演示特征：受理仍只花几毫秒；排队解耦由线程池内部队列完成——排队区、柜台循环
        //          都不用自己写，少写两个类
        System.out.println("步骤3：异步层瞬间受理 5 个任务（提交线程池即返回）");
        long acceptStart2 = System.currentTimeMillis();
        guide2.receive(new Task(1, "开户", 700L));
        guide2.receive(new Task(2, "取款", 400L));
        guide2.receive(new Task(3, "转账", 600L));
        guide2.receive(new Task(4, "挂失", 800L));
        guide2.receive(new Task(5, "存款", 500L));
        System.out.println(">>> 5 个任务受理完毕，仅耗时 " + (System.currentTimeMillis() - acceptStart2)
                + " 毫秒");

        // 步骤4：温和停机——线程池把已受理的 5 单办完再关门
        // 演示特征：shutdown 自带"温和停机"语义，连下班通知单都不用自己写
        System.out.println("\n步骤4：线程池的 2 个柜台线程慢慢消化，办完关门");
        boolean finished2 = guide2.stopAndAwait();
        System.out.println(finished2 ? ">>> 第二幕完成：5 个任务全部办理完毕，线程池正常关闭"
                : ">>> 警告：线程池未在 15 秒内关闭");

        System.out.println("\n==================================================");
        System.out.println("演示结束：两幕对比——变体一自己造轮子看清原理，变体二用 JDK 线程池省代码；");
        System.out.println("二者结构完全同构：固定柜台 + 排队区（对照 Netty boss/worker 线程组、JDK 线程池）");
    }
}
