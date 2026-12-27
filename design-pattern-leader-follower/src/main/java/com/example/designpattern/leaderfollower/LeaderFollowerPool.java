package com.example.designpattern.leaderfollower;

import java.util.LinkedList;

/**
 * 【领导者跟随模式】(Leader/Followers，并发模式)——轮值线程池（LeaderFollowerPool）
 * 职责：管理一组工作线程：没任务时所有人以"跟随者"身份睡觉（零上下文切换开销）；
 *      任务到达时只提拔空闲名单里排队最久的那一个为"领导者"去办理，
 *      办完立刻退位回队尾——同一时刻最多只有一个领导者在干活；
 *      关闭时温和停机：关门后把剩余任务全部办完才下班。
 * 角色：线程池（Pool）——维护待办队列、空闲名单与领导者席位三个共享状态。
 * 类结构：taskQueue（待办任务队列，先进先出）、idleWorkers（空闲工人排队名单，队首有优先提拔权）、
 *      leaderActive（领导者席位上是否有人）、running（开关）；全部状态由 lock 保护；
 *      submit()/awaitTask()/releaseLeadership() 用管程思想（锁 + wait/notifyAll）协作。
 * 设计思路：与固定线程池的本质区别——固定线程池是"有任务就分配线程，多个人同时干"，
 *      领导者跟随是"同一时刻只有一个人带头干"。
 *      排队提拔（先进先出）保证轮值公平：三名组员严格按 1→2→3→1 循环当组长
 *      （构造时逐个启动、间隔 20ms，保证空闲名单顺序确定）；
 *      全员睡觉时任务到达只做一次广播唤醒，不像固定线程池的 take() 那样频繁空转。
 *      共享状态（队列/名单/席位）全部由 lock 保护，等待用 while 循环重新检查条件，
 *      避免虚假唤醒（白话：无缘无故醒来）造成两个组长同时上任。
 * 适用场景：ACE 框架 Proactor 网络服务器线程池（领导线程负责等待 I/O 事件并分发）；
 *      需要"全局串行但有多名备用线程"的业务（如严格按序落库）；
 *      可对照 worker-thread 模式（固定线程池：吞吐高但无全局串行保证）。
 * 通俗理解：轮值小组长制——没活时全组睡觉；来活时值班表排第一的人被叫醒
 *      当组长去办，其余人继续睡；组长办完回来排在队尾，下一位自动接任。
 *      活永远是一件一件办，组长永远是轮流当；关门前先把手上和排队的活办完。
 */
public class LeaderFollowerPool {

    /** 锁：保护待办队列、空闲名单、领导者席位三个共享状态（管程思想） */
    private final Object lock = new Object();

    /** 待办任务队列：先进先出，任务严格按提交顺序被办理 */
    private final LinkedList<Task> taskQueue = new LinkedList<Task>();

    /** 空闲工人名单：队首拥有优先提拔权（轮值顺序的依据） */
    private final LinkedList<Worker> idleWorkers = new LinkedList<Worker>();

    /** 领导者席位：true 表示正有领导者在办业务，其余人不得再领任务 */
    private boolean leaderActive = false;

    /** 运行开关：false 表示池子已关门（不再收新任务，但剩余任务仍要办完） */
    private boolean running = true;

    /** 全部工人线程：收尾时 join 用 */
    private final Thread[] threads;

    /**
     * 创建轮值线程池：雇好 workerCount 名工人，全部以"跟随者"身份上岗睡觉
     * 工人逐个启动、每个间隔 20ms：保证空闲名单顺序确定（1、2、3……），
     * 从而让轮值提拔顺序稳定可读。
     *
     * @param workerCount 工人数量（必须 >= 1）
     * @param poolName    池子名字（用于线程命名，输出时区分）
     */
    public LeaderFollowerPool(int workerCount, String poolName) {
        this.threads = new Thread[workerCount];
        for (int i = 0; i < workerCount; i++) {
            threads[i] = new Thread(new Worker(this), poolName + "-组员" + (i + 1));
            threads[i].start();
            try {
                Thread.sleep(20); // 让前一名组员先进入空闲名单排队，保证轮值顺序确定
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
            }
        }
    }

    /**
     * 提交任务：放入待办队列并广播——睡觉的跟随者们醒来检查"轮不轮得到我"
     *
     * @param task 待办任务
     */
    public void submit(Task task) {
        synchronized (lock) {
            taskQueue.addLast(task);
            System.out.println("    [轮值池] 新任务 " + task + " 已放入待办队列（当前待办 "
                    + taskQueue.size() + " 件）");
            lock.notifyAll(); // 广播：来活了，睡觉的组员都醒醒看看轮到谁
        }
    }

    /**
     * 工人领取任务（供 Worker 调用）：排队等提拔，被提拔为领导者才能领到一件任务
     * 提拔规则：只有同时满足"待办队列非空 + 领导者席位空着 + 我排在空闲名单最前面"，
     *      才轮到本工人当组长——这就是轮值（先进先出提拔）的由来。
     * 下班规则：池子已关门且待办队列已清空，才返回 null（温和停机：剩余任务必须办完）。
     *
     * @param worker 来领任务的工人（即调用方自身）
     * @return 领到的任务；关门且无剩余任务时返回 null（下班信号）
     * @throws InterruptedException 等待提拔期间线程被中断
     */
    Task awaitTask(Worker worker) throws InterruptedException {
        synchronized (lock) {
            idleWorkers.addLast(worker); // 到空闲名单排队：刚办完的排到队尾，实现轮值
            System.out.println("    [轮值池] " + Thread.currentThread().getName()
                    + " 进入跟随者状态，在空闲名单排队睡觉");
            while (true) { // while 重新检查：醒来不等于轮到我
                if (!taskQueue.isEmpty() && !leaderActive && idleWorkers.peekFirst() == worker) {
                    idleWorkers.removeFirst();   // 出列
                    leaderActive = true;         // 坐上领导者席位：同一时刻只可能有一人走到这里
                    return taskQueue.removeFirst(); // 领走一件任务
                }
                if (!running && taskQueue.isEmpty()) {
                    idleWorkers.remove(worker);
                    return null; // 已关门且任务全部办完：下班（温和停机）
                }
                lock.wait(); // 跟随者状态：没轮到我当组长，安心睡觉（零上下文切换开销）
            }
        }
    }

    /**
     * 领导者退位（供 Worker 调用）：腾出席位并广播，通知下一位排队者接任
     */
    void releaseLeadership() {
        synchronized (lock) {
            leaderActive = false; // 离开席位
            lock.notifyAll();     // 广播：席位空出来了，空闲名单第一位可以上任
        }
    }

    /**
     * 关闭池子（温和停机）：停止接收新任务，等剩余任务全部办完，工人再下班
     * 与固定线程池 shutdown() 语义一致：先把手上的活和排队的活干完再关门。
     *
     * @throws InterruptedException 主线程 join 被中断
     */
    public void shutdown() throws InterruptedException {
        synchronized (lock) {
            running = false; // 关门：不再收新任务
            lock.notifyAll(); // 广播：醒醒看看还有没有活，没活就下班
        }
        for (int i = 0; i < threads.length; i++) {
            threads[i].join(); // 等每个工人办完剩余任务自然退出，保证程序干净收尾
        }
    }
}
