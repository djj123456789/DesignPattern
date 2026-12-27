package com.example.designpattern.workerthread;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 【工作者线程模式】(Worker Thread，并发模式)——请求（Request）：一个"待处理任务"的载体
 * 职责：封装客户端提交的工作单元，提供 run()/execute() 给工作者线程调用，模拟一笔耗时业务。
 * 角色：请求（Request）——任务对象，实现 Runnable；由生产者（ClientThread）创建后交给
 *       通道（Channel），最终由工作者线程池中的线程取出执行。
 * 类结构：Request 持有任务编号 taskId（只读）与随机"处理耗时"costMillis；run() 是 Runnable
 *         的入口，委托给 execute() 完成打印与模拟耗时（Thread.sleep），便于演示时观察线程分工。
 * 设计思路：任务本身不该关心"谁来执行我"，所以 Request 只实现 Runnable 并写好 execute() 逻辑；
 *         执行线程的分配、排队、复用全部交给 Channel 背后的 ExecutorService，任务与线程解耦。
 * 适用场景：任何"生产者投递任务、线程池消费任务"的异步处理：Web 服务器的请求处理、
 *         订单系统、日志异步落盘、定时任务调度等。
 * 通俗理解：银行柜台办业务——客户（ClientThread）先到取号机拿号（创建 Request 投入队列），
 *         柜台窗口（工作者线程）固定 3 个，办完一个叫下一个号；客户不用管哪个窗口办，
 *         窗口数也不会因为人多而无限增加。
 */
public class Request implements Runnable {

    /** 任务编号：投递时分配，只读（final），用于输出时区分不同请求 */
    private final int taskId;

    /** 模拟本任务的处理耗时（毫秒），随机构造让各任务耗时不同，便于观察"排队"效果 */
    private final long costMillis;

    /**
     * 构造一个请求任务
     *
     * @param taskId 任务编号（由生产者分配，仅用于打印标识）
     */
    public Request(int taskId) {
        this.taskId = taskId;
        // 300~800ms 随机耗时：有的任务快、有的慢，慢任务会占住工作者，演示"固定工作者"的排队现象
        this.costMillis = 300 + ThreadLocalRandom.current().nextInt(500);
    }

    /**
     * 获取任务编号
     *
     * @return 任务编号
     */
    public int getTaskId() {
        return taskId;
    }

    /**
     * Runnable 入口：线程池真正调用的方法
     * 说明：run() 里只做两件事——打印"哪个线程正在处理哪个任务"，然后交给 execute() 干活。
     */
    @Override
    public void run() {
        // 打印当前工作者线程名与任务编号：直观看到"哪个窗口在办谁的号"
        System.out.println(Thread.currentThread().getName() + " 开始处理 请求#" + taskId
                + "（预计耗时 " + costMillis + " ms）");
        execute();
        System.out.println(Thread.currentThread().getName() + " 完成处理 请求#" + taskId);
    }

    /**
     * 模拟真实业务处理：用 Thread.sleep 假装在干一件耗时的工作
     */
    private void execute() {
        try {
            Thread.sleep(costMillis);
        } catch (InterruptedException e) {
            // 被中断时恢复中断标志（并发编程的礼貌做法），并结束本任务
            Thread.currentThread().interrupt();
            System.out.println(Thread.currentThread().getName() + " 处理 请求#" + taskId + " 时被中断");
        }
    }
}
