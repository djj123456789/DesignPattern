package com.example.designpattern.activeobject;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * 【主动对象模式】(Active Object，并发模式)——任务队列（TaskQueue）：激活队列
 * 职责：存放调用方投递的任务（消息），调度线程从这里按先进先出顺序取任务执行；
 *      队列满时投递阻塞、队列空时取出阻塞（阻塞队列，白话：满了放不进去就等、空了取不出来也等）。
 * 角色：激活队列（ActivationQueue）——模式中的"缓冲区"：调用线程与执行线程之间的传送带，
 *      两个线程速度不匹配时由它吸收差距。
 * 类结构：封装 ArrayBlockingQueue&lt;Task&gt;（容量 5），submit/take 直接委托并打印队列状态，
 *         让"排队"看得见。
 * 设计思路：主动对象模式 = 命令队列 + 单线程执行者，队列就是前半句。用 JDK 现成的阻塞队列，
 *         省去自己写 wait/notify（可对照保护性暂挂模块理解其内部原理）。
 * 适用场景：所有"调用与执行解耦"的缓冲区，如 UI 事件队列、日志缓冲、邮件发送队列。
 * 通俗理解：银行取号机的号单队列——客户（调用线程）取号（投递任务）后坐下休息，
 *         窗口（调度线程）按号码顺序叫号办理；队列就是那排号码。
 */
public class TaskQueue {

    /** 队列容量：5 个任务，满则投递方阻塞 */
    private static final int CAPACITY = 5;

    /** JDK 阻塞队列：线程安全、自带"满则等、空则等" */
    private final ArrayBlockingQueue<Task> queue = new ArrayBlockingQueue<Task>(CAPACITY);

    /**
     * 投递任务（供代理/调用线程调用）：队列满则阻塞，直到调度线程取走任务腾出位置
     *
     * @param task 要投递的任务
     * @throws InterruptedException 阻塞等待时被中断
     */
    public void submit(Task task) throws InterruptedException {
        System.out.println("    [任务队列] " + task + " 已排队，当前排队任务数 "
                + queue.size() + "/" + CAPACITY);
        queue.put(task); // 满则在此阻塞，有位置才继续
    }

    /**
     * 取出任务（供调度线程调用）：队列空则阻塞，直到有新任务投递
     *
     * @return 队首的任务
     * @throws InterruptedException 阻塞等待时被中断
     */
    public Task take() throws InterruptedException {
        Task task = queue.take(); // 空则在此阻塞，有任务才继续
        System.out.println("    [任务队列] " + task + " 出队开始执行，剩余排队任务数 "
                + queue.size() + "/" + CAPACITY);
        return task;
    }
}
