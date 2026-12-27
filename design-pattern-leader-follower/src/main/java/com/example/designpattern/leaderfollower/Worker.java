package com.example.designpattern.leaderfollower;

/**
 * 【领导者跟随模式】(Leader/Followers，并发模式)——工人（Worker）：领导/跟随两种状态切换的组员
 * 职责：循环"排队等提拔 → 当组长办一件业务 → 退位 → 回到队尾继续排队"；
 *      没轮到自己时处于跟随者状态（wait 睡觉）；
 *      池子关门且任务全部办完后领取到 null（下班信号）而退出。
 * 角色：工人（Worker）——领导（Leader）与跟随（Follower）两种状态交替切换的执行者。
 * 类结构：实现 Runnable，持有所属池子引用；run() 就是状态机循环。
 * 设计思路：状态切换全部由池子统一调度（awaitTask 提拔 / releaseLeadership 退位），
 *      工人自己不抢、不争，醒了先看"轮到我没有"——没轮到就继续睡。
 *      这正是跟随者与固定线程池工人的区别：固定线程池工人醒来就抢活干，
 *      跟随者工人醒来先看值班表。是否下班也由池子决定（关门且无活），
 *      工人不会丢下排队中的任务一走了之。
 * 适用场景：所有服从统一调度的执行单元；可对照固定线程池中的 Worker 线程。
 * 通俗理解：值班的组员——睡着等叫号；叫到自己就起身当组长办一件业务，
 *      办完回到队尾继续睡，等下一次轮值；关门前排队的活全办完才收工。
 */
public class Worker implements Runnable {

    /** 所属轮值池：提拔、退位、下班都由池子统一调度 */
    private final LeaderFollowerPool pool;

    /**
     * 构造工人
     *
     * @param pool 所属轮值池
     */
    public Worker(LeaderFollowerPool pool) {
        this.pool = pool;
    }

    /**
     * 线程执行体：跟随者状态等提拔 → 领导者状态办业务 → 退位 → 如此循环
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        while (true) {
            Task task;
            try {
                task = pool.awaitTask(this); // 排队等提拔：没轮到自己就 wait 睡觉（跟随者状态）
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // 被中断：恢复中断标记并下班
                break;
            }
            if (task == null) {
                break; // 池子关门且剩余任务已办完：下班
            }
            System.out.println("    [轮值池] " + name + " 被提拔为领导者，开始办理 " + task);
            long t0 = System.currentTimeMillis();
            try {
                Thread.sleep(task.getDurationMillis()); // 模拟办业务耗时（领导者状态）
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                pool.releaseLeadership(); // 异常也要腾出席位，避免席位被永久占住
                break;
            }
            System.out.println("    [轮值池] " + name + " 办理完成 " + task
                    + "（耗时 " + (System.currentTimeMillis() - t0) + "ms），退位回队尾");
            pool.releaseLeadership(); // 退位：腾出席位并广播，下一位排队者接任
        }
        System.out.println("    [轮值池] " + name + " 下班");
    }
}
