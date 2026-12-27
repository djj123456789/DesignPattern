package com.example.designpattern.activeobject;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【主动对象模式】(Active Object，并发模式)——代理（ActiveObjectProxy）：面向调用方的门面
 * 职责：对外提供与普通对象一模一样的调用方法；内部把每次调用变成任务投入队列，
 *      立即返回"未来结果"（Future，白话：现在拿不到、将来能拿到的结果凭据），
 *      调用线程不用等执行完就能继续干别的。
 * 角色：代理（Proxy）——调用方唯一接触的入口，负责"翻译"：方法调用 → 消息对象 → 入队。
 * 类结构：持有任务队列、调度线程、任务编号发生器；submitTask(...) 创建 Task 入队后立即返回
 *         Task（其 getResult() 可在稍后取结果）；shutdown() 投递停机哨兵并等待调度线程退出。
 * 设计思路：代理的存在让调用方"看起来在调同步方法，其实在发异步消息"——这正是主动对象
 *         模式的核心体验：提交即返回。结果用 Future 稍后取，想等结果就阻塞在 getResult()，
 *         不想等就先去干别的。
 * 适用场景：日志组件（Log4j 异步 Appender）、异步邮件发送、异步落库、UI 线程任务提交。
 * 通俗理解：餐厅的前台点餐员——你（调用线程）把"要什么菜"告诉她（代理），她写完单子
 *         递进后厨（入队），顺手给你一张小票（Future）；你回座位干别的，
 *         菜好了凭小票去取。你不用站在后厨门口等，前台也不用管后厨怎么做。
 */
public class ActiveObjectProxy {

    /** 任务编号发生器：给每个任务发一个递增编号（AtomicInteger 保证并发下编号不重复） */
    private final AtomicInteger taskNo = new AtomicInteger(1);

    /** 任务队列：任务排队的地方 */
    private final TaskQueue taskQueue;

    /** 调度线程：唯一执行任务的线程 */
    private final Thread scheduler;

    /**
     * 构造代理：准备好任务队列与调度线程，并让调度线程开工等待任务
     */
    public ActiveObjectProxy() {
        this.taskQueue = new TaskQueue();
        this.scheduler = new Thread(new SchedulerThread(taskQueue), "调度线程");
        this.scheduler.start(); // 调度线程先上岗，没有任务就在 take 处阻塞等待
    }

    /**
     * 提交一个任务（模拟"调用方法"）：把调用封装成 Task 入队，立即返回未来结果
     * 调用线程在这里几乎零等待——真正的计算由调度线程异步完成。
     *
     * @param name       任务名（相当于方法名）
     * @param costMillis 模拟执行耗时（毫秒）
     * @param argument   任务入参（相当于方法参数）
     * @return 未来结果凭据（Task）：可稍后调用 getResult() 取结果（未就绪则等待）
     * @throws InterruptedException 投递时队列满且被中断
     */
    public Task submitTask(String name, long costMillis, int argument) throws InterruptedException {
        Task task = new Task(taskNo.getAndIncrement(), name, costMillis, argument);
        System.out.println("调用方提交 " + task + "，提交立即返回(不等执行完)");
        taskQueue.submit(task); // 入队后马上返回，执行由调度线程异步完成
        return task;
    }

    /**
     * 关闭主动对象：投递停机哨兵，等待调度线程执行完所有排队任务后退出
     * 说明：与线程池 shutdown 同理——先把手上的活干完再关门，程序才能干净退出。
     *
     * @throws InterruptedException 等待调度线程退出时被中断
     */
    public void shutdown() throws InterruptedException {
        taskQueue.submit(new Task(-1, "停机", 0L, 0)); // 停机哨兵：排在所有任务之后
        scheduler.join(); // 等调度线程把队列（含哨兵）全部执行完
        System.out.println("主动对象已关闭：调度线程安全退出");
    }
}
