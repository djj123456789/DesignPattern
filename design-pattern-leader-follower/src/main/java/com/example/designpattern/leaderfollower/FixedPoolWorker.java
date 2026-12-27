package com.example.designpattern.leaderfollower;

/**
 * 【领导者跟随模式】(Leader/Followers，并发模式)——对照工人（FixedPoolWorker）：固定线程池版执行者
 * 职责：把同一批任务交给 JDK 固定线程池并行执行，打印每个任务的开始/结束时间
 *      （相对演示开始的时间），用来和轮值池的"全局串行"做直观对比。
 * 角色：对照执行者（Contrast Worker）——不是本模式角色，仅作 worker-thread 模式对比演示。
 * 类结构：实现 Runnable，持有任务与演示起始时间戳；run() 打印相对时间并 sleep 任务耗时。
 * 设计思路：固定线程池的工人不需要"等提拔"——池子里谁有空谁就拿活干，
 *      因此 3 个线程同时开工、任务并发交错；轮值池则永远只有一个人带头。
 *      本类打印的相对时间戳会把"并行 vs 串行"的差异一眼呈现出来。
 * 适用场景：教学对照：直观展示固定线程池（worker-thread 模式）的并行吞吐特性。
 * 通俗理解：临时请来的对比组——这帮工人不用值班表，谁有空谁就上，
 *      活是并排着干的，和轮值组"一件一件办"形成鲜明对比。
 */
public class FixedPoolWorker implements Runnable {

    /** 要办理的任务 */
    private final Task task;

    /** 演示起始时间戳：打印相对时间，便于对比并行与串行 */
    private final long demoStart;

    /**
     * 构造对照工人
     *
     * @param task      要办理的任务
     * @param demoStart 演示起始时间戳（毫秒）
     */
    public FixedPoolWorker(Task task, long demoStart) {
        this.task = task;
        this.demoStart = demoStart;
    }

    /**
     * 线程执行体：打印相对开始时间 → 办业务 → 打印相对完成时间
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        System.out.println("    [固定池] " + name + " 开始办理 " + task
                + "（距演示开始 " + (System.currentTimeMillis() - demoStart) + "ms）");
        try {
            Thread.sleep(task.getDurationMillis()); // 模拟办业务耗时
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        System.out.println("    [固定池] " + name + " 办理完成 " + task
                + "（距演示开始 " + (System.currentTimeMillis() - demoStart) + "ms）");
    }
}
