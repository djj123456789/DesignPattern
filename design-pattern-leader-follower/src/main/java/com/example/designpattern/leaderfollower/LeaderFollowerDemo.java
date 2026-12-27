package com.example.designpattern.leaderfollower;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【领导者跟随模式】(Leader/Followers，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 LeaderFollowerPool（领导者跟随池——同一时刻只提拔一个领导者、没活时全员睡觉）、Task（任务）、FixedPoolWorker（固定池工人——并行对照）等模式角色组装起来跑一遍
 * 类结构：LeaderFollowerDemo 扮演编排者：创建 3 名组员的轮值池 → 观察全员睡觉 →
 *      连续提交 5 件任务观察"1→2→3→1→2"轮值办理（同一时刻只有一个领导者）→
 *      关闭池子统计总耗时；再用固定线程池办同样 5 件任务做对比。
 * 设计思路：任务耗时统一 300ms、提交间隔统一 100ms，保证两边数字可比：
 *      轮值池约 5×300+间隔 ≈ 1900ms（全局串行），固定池约 2 批并行 ≈ 700ms（吞吐高）；
 *      用相对时间戳打印把"一个带头 vs 三个并排"的差异直观呈现。
 * 适用场景：教学演示，直观展示领导者跟随的"全局串行 + 无任务零开销"特性。
 * 运行方式：java com.example.designpattern.leaderfollower.LeaderFollowerDemo
 * 通俗理解：对比两个施工队——轮值队只有一个人上工（组长轮流当，一件一件办，
 *      没活时全队睡觉不费电）；固定队所有人齐上阵（活并排干，快是快，
 *      但没活时大家也得盯着等活，干起活来更没有先后保证）。
 */
public class LeaderFollowerDemo {

    /**
     * 程序入口：四步演示轮值提拔办理 + 固定线程池对照
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join/awaitTermination 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 领导者跟随模式(Leader/Followers)演示 ==========");
        System.out.println("没活时全员睡觉(跟随者)；来活时只提拔一个人当组长(领导者)，办完退位，下一位接任\n");

        // ---- 第一步：创建 3 名组员的轮值池 ----
        // 演示特征：工人全部以"跟随者"身份上岗，在空闲名单排队睡觉——
        //          此刻没有任何线程在忙，没有上下文切换（白话：线程换来换去）开销
        System.out.println("【第一步】创建 3 名组员的轮值池，全员进入跟随者状态睡觉");
        LeaderFollowerPool pool = new LeaderFollowerPool(3, "轮值组");
        Thread.sleep(500); // 停留半秒：演示"没活时全员睡觉，系统安静无开销"

        // ---- 第二步：连续提交 5 件任务 ----
        // 演示特征：每件任务只唤醒一个组员（空闲名单排队最久的那个）当组长；
        //          5 件任务依次由 组员1 → 组员2 → 组员3 → 组员1 → 组员2 轮值办理，
        //          同一时刻只有一个人在干活（全局串行）
        long t0 = System.currentTimeMillis();
        System.out.println("\n【第二步】连续提交 5 件任务（每件耗时 300ms），观察轮值办理");
        for (int i = 1; i <= 5; i++) {
            pool.submit(new Task(i, "业务" + i, 300));
            Thread.sleep(100); // 任务间隔 100ms：模拟业务陆续到来
        }

        // ---- 第三步：关闭池子收尾 ----
        // 演示特征：5 件任务全部办完（约 5×300=1500ms + 提交间隔）后池子关闭，
        //          组员全部下班——等待-提拔-退位的协作闭环，程序不卡死
        pool.shutdown();
        System.out.println("\n【第三步】轮值池总耗时约 " + (System.currentTimeMillis() - t0)
                + "ms（5 件 × 300ms 串行办理 + 提交间隔）");

        // ---- 第四步：对照 固定线程池（worker-thread 模式） ----
        // 演示特征：固定线程池 3 个线程同时开工，前 3 件任务并行办理、后 2 件接上，
        //          总耗时约 2 批 × 300ms + 间隔 ≈ 700ms——吞吐高，
        //          但没有"同一时刻只有一个人带头"的全局串行保证
        System.out.println("\n【第四步】对照：固定线程池（3 线程）办同样 5 件任务，3 件并行");
        long t1 = System.currentTimeMillis();
        ExecutorService fixedPool = Executors.newFixedThreadPool(3);
        for (int i = 1; i <= 5; i++) {
            fixedPool.execute(new FixedPoolWorker(new Task(i, "业务" + i, 300), t1));
            Thread.sleep(100); // 与轮值池相同的提交节奏，保证两边可比
        }
        fixedPool.shutdown();
        fixedPool.awaitTermination(10, TimeUnit.SECONDS);
        System.out.println("\n    固定线程池总耗时约 " + (System.currentTimeMillis() - t1)
                + "ms（3 件并行 × 2 批 + 提交间隔，看相对时间戳可见 3 件同时开工）");

        System.out.println("\n==================================================");
        System.out.println("总结：领导者跟随 = 全局串行 + 无任务零开销，适合 ACE 网络服务器等\"严格按序\"场景；");
        System.out.println("固定线程池（worker-thread 模式）= 并行吞吐高，但任务会并发交错执行。");
    }
}
