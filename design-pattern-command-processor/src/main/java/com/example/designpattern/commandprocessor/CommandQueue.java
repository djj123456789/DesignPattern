package com.example.designpattern.commandprocessor;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 【命令处理器模式】(Command Processor,架构类)——命令队列:提交与执行之间的缓冲,阻塞式先进先出
 * 角色:命令队列(Command Queue)——本模式三大角色之一,JDK 的 BlockingQueue(阻塞队列,
 *      白话:自带"空了等待"规则的线程安全队列)是它的现成实现。
 * 类结构:内部持 LinkedBlockingQueue&lt;Command&gt;(无界阻塞队列);enqueue 入队并打印排队数;
 *         enqueueSilently 静默入队(毒丸哨兵等内部命令使用,不打乱演示输出节奏);
 *         take 阻塞取命令(供处理器消费循环);remaining 查询剩余命令数。
 * 设计思路:队列是"解耦的支点":提交方的速度(忽快忽慢)与执行方的速度(每命令几百 ms)不再互相拖累;
 *         教学演示用无界队列以免提交被拒,生产环境可用有界队列(如 ArrayBlockingQueue)
 *         实现背压(白话:队列满了让提交方停下来等,防止内存被无限塞爆)。
 * 适用场景:游戏命令队列、Kafka 的分区队列、JDK 线程池的任务队列,全部是"队列缓冲 + 消费者取用"的结构。
 * 通俗理解:打单机上的"待做菜单夹"——服务员把单夹上去就走(enqueue 立即返回),
 *         厨师按夹子顺序抽单(take),没单时厨师歇着等(阻塞),单多时夹子越来越厚(排队缓冲)。
 */
public class CommandQueue {

    /** 阻塞队列:线程安全,天然支持"空了阻塞等"(白话:空队列时取命令的线程原地休息,不空转) */
    private final BlockingQueue<Command> queue = new LinkedBlockingQueue<Command>();

    /**
     * 命令入队:提交方调用,放进去立即返回,不等待执行结果
     * @param command 待处理的命令
     */
    public void enqueue(Command command) {
        queue.offer(command); // offer:尝试入队(无界队列必然成功),提交方不被执行耗时拖累的关键
        System.out.println("  命令已入队,当前排队中命令数:" + queue.size());
    }

    /**
     * 静默入队:停机哨兵等内部命令使用,不打印排队数,避免与演示输出节奏混淆
     * @param command 待入队的内部命令
     */
    public void enqueueSilently(Command command) {
        queue.offer(command);
    }

    /**
     * 阻塞取命令:处理器线程调用,队列空时原地等待(线程休眠,不消耗 CPU)
     * @return 队列中的下一条命令;若等待中被外部打断,返回停机命令让消费循环自然退出(双保险)
     */
    public Command take() {
        try {
            return queue.take(); // 阻塞取:空队列时线程挂起,有命令到达才被唤醒——"等待"零成本
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志(并发编程的礼貌做法)
            return new ShutdownCommand(); // 被打断时也返回毒丸:消费循环无论哪种方式都会优雅退出
        }
    }

    /**
     * 查询剩余命令数(演示时观察"排队"现象用)
     * @return 仍在队列中等待执行的命令数
     */
    public int remaining() {
        return queue.size();
    }
}
