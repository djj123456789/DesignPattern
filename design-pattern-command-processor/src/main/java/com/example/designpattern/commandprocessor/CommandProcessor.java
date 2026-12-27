package com.example.designpattern.commandprocessor;

import java.util.ArrayList;
import java.util.List;

/**
 * 【命令处理器模式】(Command Processor,架构类)——命令处理器:后台线程循环取命令执行的"打单机厨师"
 * 角色:处理器(Processor)——本模式三大角色之一;持队列、管线程、按序执行命令。
 * 类结构:持有 CommandQueue 与 workerCount(消费线程数,1 或 2,对应两种变体);
 *         start() 启动 workerCount 个后台线程循环"take → execute",遇到 ShutdownCommand(毒丸)退出;
 *         shutdown() 入队 workerCount 个毒丸(每线程一个)并 join 等待全部退出。
 * 设计思路:单线程消费保证命令严格先进先出(顺序执行,可预期);多线程消费吞吐更高
 *         但顺序不保证(谁先抢到谁先做,与 Kafka 多消费者并发消费同理);
 *         停机时毒丸数与线程数一致,保证每个线程都能拿到自己的"打烊单"。
 *         与命令模式对比:命令模式(GoF)管"把请求封装成对象、支持撤销回放",
 *         命令处理器管"命令排队 + 异步消费",二者常组合使用(命令对象排队即本模块);
 *         与 Worker Thread 模式对比:worker-thread 强调"固定工作者线程复用",
 *         命令处理器强调"命令对象排队",结构高度相似、关注点不同。
 * 适用场景:游戏引擎命令队列、Kafka 消费者(单线程顺序消费/多线程并发消费)、
 *         Disruptor 等高性能队列框架都是本模式的生产形态。
 * 通俗理解:餐厅后厨打单机 + 厨师——服务员下单(命令)入队,打单机按序出单,
 *         1 个厨师(单线程)按单序做菜,忙时加厨师(多线程)各抽一单同时做,打烊单(毒丸)一来就收工。
 */
public class CommandProcessor {

    /** 命令队列:提交与执行之间的缓冲 */
    private final CommandQueue queue;

    /** 消费线程数:1 个=严格按序,多个=并发消费(顺序不保证) */
    private final int workerCount;

    /** 后台消费线程集合:shutdown 时逐个 join 等待退出 */
    private final List<Thread> workers = new ArrayList<Thread>();

    /** 处理器名称:输出时区分不同处理器实例 */
    private final String name;

    /**
     * 构造命令处理器
     * @param name 处理器名称(仅用于打印,如"单线程处理器"/"双线程处理器")
     * @param queue 要消费的命令队列
     * @param workerCount 后台消费线程数(1 或 2,演示两种变体)
     */
    public CommandProcessor(String name, CommandQueue queue, int workerCount) {
        this.name = name;
        this.queue = queue;
        this.workerCount = workerCount;
    }

    /**
     * 提交命令:入队立即返回,不等待执行完成
     * 职责:命令的提交与执行解耦的关键入口——调用方(前台)只做这一下,执行耗时全部转嫁给后台线程
     * @param command 要提交的命令
     */
    public void submit(Command command) {
        System.out.print("[" + name + "] 提交命令,立即返回:");
        queue.enqueue(command);
    }

    /**
     * 启动后台消费线程:每个线程循环"阻塞取命令 → 执行",直到吃下毒丸
     */
    public void start() {
        System.out.println("[" + name + "] 启动 " + workerCount + " 个消费线程,开始按序处理命令");
        for (int i = 1; i <= workerCount; i++) {
            Thread worker = new Thread(this::consumeLoop, name + "-工人-" + i);
            worker.setDaemon(false); // 前台线程:演示结束前必须显式停机,保证队列消化完、程序干净退出
            workers.add(worker);
            worker.start();
        }
    }

    /**
     * 消费循环(每个消费线程的干活方式):阻塞取命令 → 执行 → 遇到毒丸退出
     * 说明:队列空时 take 阻塞等待(线程休眠不烧 CPU);毒丸排在队尾,
     * 拿到它就意味着队里所有正常命令都已执行完,可以安心收工
     */
    private void consumeLoop() {
        while (true) {
            Command command = queue.take(); // 阻塞取:队列空时原地等待,有命令才继续
            command.execute();              // 命令自己知道做什么,处理器只负责"取出来喊一声"
            if (command instanceof ShutdownCommand) {
                break; // 毒丸哨兵:拿到它说明队伍已清空(它排在队尾),收工
            }
        }
    }

    /**
     * 优雅停机:入队与线程数相同的毒丸,等待所有消费线程自然退出
     * 职责:排队中的命令先执行完(毒丸排在队尾),之后线程才退出——"先干完活再关门"
     */
    public void shutdown() {
        System.out.println("[" + name + "] 发起优雅停机:毒丸排在队尾,队列中的命令将先执行完再收工");
        for (int i = 0; i < workerCount; i++) {
            queue.enqueueSilently(new ShutdownCommand()); // 每线程一颗毒丸:每个工人都能拿到自己的"打烊单"
        }
        for (Thread worker : workers) {
            try {
                worker.join(); // join(白话:等待线程结束):主线程停在这里,直到消费线程全部退出
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // 恢复中断标志(并发编程的礼貌做法)
            }
        }
        System.out.println("[" + name + "] 已优雅停机:全部命令处理完毕,队列剩余 " + queue.remaining() + " 条,消费线程已退出");
    }
}
