package com.example.designpattern.halfsynchalfasync;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 【半同步半异步模式】(Half-Sync/Half-Async，并发模式)——任务队列（TaskQueue）：解耦两层的排队区
 * 职责：封装 JDK 的 LinkedBlockingQueue（无界阻塞队列），提供 enqueue/take 两个方法；
 *       异步层受理的任务全部先进入这里排队，同步层的柜台线程从这里按号取任务办理。
 * 角色：排队区/队列层（Queueing Layer）——模式中承上启下的缓冲：异步层与同步层互不见面，
 *       只通过它交接任务，它就是流量尖峰（白话：任务突然涌来）的蓄水池。
 * 类结构：内部持有一个 LinkedBlockingQueue&lt;Task&gt;（无界，不怕任务突增把队列塞满），
 *       enqueue/take 直接委托，每次操作前后打印排队长度，把"排队与消化"演出来。
 * 设计思路：解耦的关键道具——受理速度（毫秒级）与办理速度（秒级）差好几个数量级，
 *         全靠队列在中间吸收。选无界队列是因为异步层的天职是"快速响应、绝不阻塞"；
 *         代价是极端情况下可能积压，真实系统会换有界队列加背压（白话：队列快满时
 *         让上游慢点投），这是生产上要调的参数。
 * 适用场景：Netty 中 boss 线程与 worker 线程间的任务交接、线程池的任务队列、
 *         银行叫号系统的排队区等一切"快收慢办"的中间缓冲。
 * 通俗理解：银行大堂的排队区——引导员（异步层）给顾客取完号，顾客就去排队区等着；
 *         窗口（同步层）按号叫人；排队区越大，能缓冲的顾客就越多。
 */
public class TaskQueue {

    /** JDK 的无界阻塞队列：enqueue 永不阻塞（受理不被卡），take 在队列空时休眠等待 */
    private final BlockingQueue<Task> queue = new LinkedBlockingQueue<Task>();

    /**
     * 任务入队（供异步层调用）：对无界队列永不阻塞，受理线程立刻就能返回
     *
     * @param task 要入队的任务
     */
    public void enqueue(Task task) {
        queue.offer(task);
        System.out.println("    [排队区] " + task + " 已入队，当前排队 " + queue.size() + " 单");
    }

    /**
     * 取出任务（供同步层调用）：队列空则当前线程阻塞，直到有任务
     *
     * @return 队首的任务
     * @throws InterruptedException 阻塞等待时被中断
     */
    public Task take() throws InterruptedException {
        Task task = queue.take(); // 队列空 → 柜台线程在此休眠等待，不空转耗 CPU
        System.out.println("    [排队区] 叫号：" + task + "，剩余排队 " + queue.size() + " 单");
        return task;
    }
}
