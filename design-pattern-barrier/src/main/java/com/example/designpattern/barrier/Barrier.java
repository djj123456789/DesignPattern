package com.example.designpattern.barrier;

/**
 * 【屏障模式】(Barrier，并发模式)——屏障（Barrier）：人到齐才开门的简化版 CyclicBarrier
 * 职责：让所有参与线程在"集合点"互相等待——先到的人必须睡觉，
 *      直到最后一个到达，屏障开门，全体同时放行；放行后可再次使用（循环屏障）。
 * 角色：屏障（Barrier）——参与者互相等待的集合点，本模式核心。
 * 类结构：parties（总人数）、waiting（已到人数）、generation（第几轮，循环复用的关键）；
 *      await() 整体 synchronized：每到达一人 waiting+1，没到齐就 wait 睡觉；
 *      最后一人到齐时 generation+1 并 notifyAll 全体放行。
 * 设计思路：用"轮次 generation"解决循环复用问题——每个参与者进门时
 *      记下自己参加的是第几轮；最后一人到齐时轮次 +1，所有等待者醒来发现
 *      "轮次变了"就知道自己被放行了，而不是虚假唤醒（白话：无缘无故醒来的情况）。
 *      屏障与保护性暂挂的区别：保护性暂挂是"条件满足才能过"，
 *      屏障是"所有人互相等齐了才能过"——条件来自同伴而不是数据。
 * 适用场景：JDK CyclicBarrier（可循环屏障，如并行计算分步汇总：每步算完到屏障集合、
 *      下一步开始前对齐）；CountDownLatch（一次性闸门：等 N 个前置任务全部完成才放行，
 *      倒计数到 0 后不可复用）是本模式的"一次性"亲戚。
 * 通俗理解：春游集合——导游举着小旗："人到齐了才发车，少一个都不走"；
 *      先到的在车边等（wait），最后一名一到（最后一人到达），
 *      导游喊"发车"（generation+1 + notifyAll），所有人同时上车出发。
 *      下一站到点，再集合一次——同一个屏障可以一轮一轮反复用。
 */
public class Barrier {

    /** 参与总人数：必须全员到齐才开门 */
    private final int parties;

    /** 已到达人数：先到的人在此计数 */
    private int waiting = 0;

    /** 当前轮次：每开门一次 +1；等待者靠它区分"被放行"还是"虚假唤醒" */
    private int generation = 0;

    /**
     * 创建屏障
     *
     * @param parties 参与总人数（必须 >= 1）
     */
    public Barrier(int parties) {
        this.parties = parties;
    }

    /**
     * 到达集合点并等待同伴：没到齐就 wait 睡觉；最后一人到齐则开门放行全体
     * 放行判定：等待者醒来后检查"轮次变了没有"——变了说明门真的开了；
     *      用 while 而不是 if 循环检查，防止虚假唤醒导致早退。
     *
     * @throws InterruptedException 等待期间线程被中断
     */
    public synchronized void await() throws InterruptedException {
        int myGeneration = generation; // 记下自己参加的是第几轮（进门先拿号）
        waiting++;
        System.out.println("    [屏障] " + Thread.currentThread().getName()
                + " 到达集合点（已到 " + waiting + "/" + parties + " 人）");
        if (waiting < parties) {
            while (myGeneration == generation) { // 还没开门：等；轮次变了才说明被放行
                wait(); // 先到的人睡觉，等最后一人来开门
            }
            System.out.println("    [屏障] " + Thread.currentThread().getName()
                    + " 醒来：人已到齐，门开了！");
        } else {
            // 最后一人到齐：开门放行全体（包括自己）
            System.out.println("    [屏障] 人齐了！全员放行（第 " + (myGeneration + 1) + " 轮开门）");
            waiting = 0;   // 计数清零：准备下一轮
            generation++;  // 轮次 +1：所有等待者醒来后据此判断"门开了"
            notifyAll();   // 广播开门
        }
    }

    /**
     * 查询当前已到达人数（观察用）
     *
     * @return 已到达人数
     */
    public synchronized int getWaitingCount() {
        return waiting;
    }
}
