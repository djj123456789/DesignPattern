package com.example.designpattern.barrier;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;

/**
 * 【屏障模式】(Barrier，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Barrier（屏障——全员到齐才放行、可循环使用）、TouristTask（参与者——先到先等）、JdkBarrierRider（JDK CyclicBarrier 版参与者——对照）等模式角色组装起来跑一遍
 * 类结构：BarrierDemo 扮演编排者：5 名路上耗时各异的游客分两轮（去程/返程）
 *      使用同一个手写 Barrier 集合发车，演示"少一个都不走"与"循环使用"；
 *      再用 JDK CyclicBarrier 和 CountDownLatch 各做一次对照。
 * 设计思路：路上耗时取 900/700/500/300/100ms，到达顺序天然错开且可预测——
 *      先到者必须等 900ms 的那位，把"先到先等"演足；
 *      第二轮重新发团但复用同一个屏障，第二轮照常工作，证明屏障不是一次性的；
 *      CountDownLatch 对照用"计数只降不升"演示一次性闸门与循环屏障的区别。
 * 适用场景：教学演示，直观展示屏障"全员到齐才放行、可循环使用"两大特性。
 * 运行方式：java com.example.designpattern.barrier.BarrierDemo
 * 通俗理解：看一场春游集合实况——五个住得远近不同的同学陆续赶到集合点，
 *      先到的在车边等，最后一名一到导游就喊发车；返程在景区门口原样再集合一次；
 *      最后对比 JDK 旅行社的现成大巴（CyclicBarrier）和只能开一次的闸门（CountDownLatch）。
 */
public class BarrierDemo {

    /** 游客名字：输出时识别 */
    private static final String[] NAMES = {"小明", "小红", "小刚", "小丽", "小强"};

    /** 各游客路上耗时（毫秒）：故意各不相同，制造到达顺序 */
    private static final long[] WALK_MILLIS = {900L, 700L, 500L, 300L, 100L};

    /**
     * 程序入口：五步演示手写屏障的两轮循环使用 + JDK CyclicBarrier / CountDownLatch 对照
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 屏障模式(Barrier)演示 ==========");
        System.out.println("人到齐了才发车：先到的必须等，最后一人到齐才统一放行；屏障可循环使用\n");

        // ---- 第一步：创建 5 人屏障 ----
        // 演示特征：屏障总人数 5——人没到齐时，任何先到者 await 都只能睡觉等待
        Barrier barrier = new Barrier(5);
        System.out.println("【第一步】创建 5 人屏障（春游集合点）\n");

        // ---- 第二步：第一轮集合（去程） ----
        // 演示特征：5 名游客按路上耗时先后到达，先到的 await 睡觉；
        //          最后一名（小明，900ms）到齐的瞬间屏障开门，全体同时被放行——少一个都不走
        System.out.println("【第二步】第一轮集合（去程）：5 名游客陆续到达");
        for (int i = 0; i < NAMES.length; i++) {
            new Thread(new TouristTask(barrier, NAMES[i], WALK_MILLIS[i]), NAMES[i]).start();
        }
        Thread.sleep(1200); // 等第一轮全员发车（最后一名 900ms 到达后开门）
        System.out.println("    第一轮（去程）全员发车完毕\n");

        // ---- 第三步：第二轮集合（返程），复用同一个屏障 ----
        // 演示特征：同一个 Barrier 对象再次使用——计数已清零、轮次已 +1，
        //          第二轮照常"人到齐才开门"，证明屏障可循环使用（不像 CountDownLatch 一次性）
        System.out.println("【第三步】第二轮集合（返程）：复用同一个屏障，重新发团");
        for (int i = 0; i < NAMES.length; i++) {
            new Thread(new TouristTask(barrier, NAMES[i], WALK_MILLIS[i]), NAMES[i]).start();
        }
        Thread.sleep(1200); // 等第二轮全员发车
        System.out.println("    第二轮（返程）全员发车完毕，同一个屏障连续开了两轮门\n");

        // ---- 第四步：对照 JDK 的 CyclicBarrier ----
        // 演示特征：JDK 现成实现——3 名乘客 await 同一屏障，最后一名到齐才全体放行，
        //          行为与手写 Barrier 完全一致（JDK 版还支持到齐后执行回调等增强功能）
        System.out.println("【第四步】对照：JDK 的 CyclicBarrier（3 人，行为与手写版一致）");
        CyclicBarrier jdkBarrier = new CyclicBarrier(3);
        Thread[] riders = new Thread[3];
        long[] jdkDelays = {600L, 400L, 200L};
        for (int i = 0; i < 3; i++) {
            riders[i] = new Thread(new JdkBarrierRider(jdkBarrier, NAMES[i], jdkDelays[i]), NAMES[i]);
            riders[i].start();
        }
        for (int i = 0; i < 3; i++) {
            riders[i].join();
        }

        // ---- 第五步：对照 CountDownLatch（一次性闸门） ----
        // 演示特征：CountDownLatch 的计数只降不升——countDown 到 0 后，
        //          await 永远立即通过；它是一次性闸门，不能像屏障那样循环使用
        System.out.println("\n【第五步】对照：CountDownLatch（一次性闸门，与循环屏障的区别）");
        CountDownLatch oneShotLatch = new CountDownLatch(1);
        oneShotLatch.countDown(); // 闸门打开（计数 1 → 0）
        oneShotLatch.await();     // 第 1 次 await：立即通过
        oneShotLatch.await();     // 第 2 次 await：依然立即通过
        System.out.println("    闸门(计数)只降不升：countDown 到 0 后 await 永远立即通过——"
                + "一次性，不能像屏障那样循环使用");

        System.out.println("\n==================================================");
        System.out.println("总结：屏障 = 参与者全部到齐才统一放行 + 可循环使用；");
        System.out.println("JDK 对照：CyclicBarrier（可循环，支持到齐回调）/ CountDownLatch（一次性闸门）。");
    }
}
