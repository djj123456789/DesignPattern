package com.example.designpattern.activeobject;

/**
 * 【主动对象模式】(Active Object，并发模式)——调度线程（SchedulerThread）：单线程执行者
 * 职责：唯一执行任务的线程：不断从任务队列取任务、逐个执行；取出停机哨兵（编号为负）
 *      后退出循环，线程正常结束。所有任务串行执行，天然无数据竞争。
 * 角色：调度者/仆人（Scheduler）——模式中唯一干活的线程，保证"同一时刻只有一个任务在执行"。
 * 类结构：实现 Runnable，持有任务队列；run() 无限循环 take() → task.run()。
 * 设计思路：单线程执行是主动对象模式的关键——任务之间天然互斥，共享数据不需要加锁；
 *         调用线程是并发投递的，但执行永远串行，把"多线程并发"问题简化成"单线程排队"问题。
 * 适用场景：所有"队列 + 单线程消费"的执行者，如 Android 主线程 Looper、Netty 事件循环。
 * 通俗理解：后厨唯一的厨师——点菜单一张张按顺序做，绝不同时炒两道菜，
 *         厨房里只有他一个人，自然不会出现两个人抢一口锅的混乱。
 */
public class SchedulerThread implements Runnable {

    /** 任务队列：任务全部从这里取 */
    private final TaskQueue taskQueue;

    /**
     * 构造调度线程
     *
     * @param taskQueue 要消费的任务队列
     */
    public SchedulerThread(TaskQueue taskQueue) {
        this.taskQueue = taskQueue;
    }

    /**
     * 线程执行体：循环取任务、执行；取出停机哨兵后退出
     */
    @Override
    public void run() {
        try {
            while (true) {
                Task task = taskQueue.take(); // 队列空则阻塞等待新任务
                if (task.getTaskId() < 0) { // 停机哨兵：编号为负，表示"可以下班了"
                    System.out.println(Thread.currentThread().getName() + " 收到停机任务，调度线程退出");
                    break;
                }
                System.out.println(Thread.currentThread().getName() + " 开始执行 " + task);
                task.run(); // 单线程串行执行：这一刻只有这一个任务在跑
                System.out.println(Thread.currentThread().getName() + " 执行完毕 " + task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
