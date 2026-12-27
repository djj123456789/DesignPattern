package com.example.designpattern.reactor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 【反应器模式】(Reactor，并发模式)——反应器（Reactor）：单线程事件循环
 * 职责：持有事件队列与处理器注册表；对外提供 registerHandler 注册处理器、dispatch 投递事件；
 *       run() 以单线程无限循环 take() 取出事件、按类型分发给注册的处理器——一个线程扛起全部事件。
 * 角色：反应器/事件循环（Reactor / Event Loop）——模式的核心调度者：所有事件先进队列，
 *       反应器逐个取出、逐个分发，绝不在单个事件上阻塞整个循环。
 * 类结构：LinkedBlockingQueue&lt;Event&gt;（无界阻塞队列）+ HashMap&lt;String, EventHandler&gt;
 *         注册表；实现 Runnable，run() 循环"取事件 → 按类型找处理器 → 处理"，
 *         遇到 EXIT 类型事件退出循环（优雅停机）。
 * 设计思路：单线程事件循环 + 非阻塞 IO（白话：发出读写请求后不干等结果、先去忙别的，
 *         有结果了再以事件形式回来处理），一个线程就能扛住海量连接——因为线程大部分时间
 *         只在"等事件"，不在"等某一次 IO"。注册表用普通 HashMap 也安全：注册动作全部发生在
 *         反应器线程启动之前，JVM 内存模型保证线程启动前的写入对启动后的线程可见
 *         （happens-before 规则）；运行期只读不写，天然无竞争，无需加锁。
 * 适用场景：Netty 的 NioEventLoop、Nginx 的 worker 进程、Redis 的单线程命令循环、
 *         Node.js 的事件循环——都是"单线程事件循环"这一思想。
 * 通俗理解：酒店前台的接待流程——所有请求单（事件）先投进前台的单据筐（队列），
 *         唯一的接待员（事件循环）一张一张取出、按单子类型分给对应的人办理；
 *         接待员绝不在某一单上死等，办不完的挂起，先办下一张，所以一个人就能应付大堂。
 */
public class Reactor implements Runnable {

    /** 事件队列：无界阻塞队列，dispatch 入队永不阻塞；take 在队列空时休眠等待 */
    private final BlockingQueue<Event> queue = new LinkedBlockingQueue<Event>();

    /** 处理器注册表：事件类型 → 处理器；注册发生在启动前，运行期只读，无需加锁 */
    private final Map<String, EventHandler> handlers = new HashMap<String, EventHandler>();

    /** 反应器名字：打印输出时表明是哪个事件循环在干活 */
    private final String name;

    /**
     * 构造反应器
     *
     * @param name 反应器名字（用于输出，如"单反应器"/"主反应器(boss)"）
     */
    public Reactor(String name) {
        this.name = name;
    }

    /**
     * 注册事件处理器：把某类事件交给指定的处理器
     * 说明：只在事件循环启动前调用，运行期注册表只读，因此不需要同步。
     *
     * @param type    事件类型（如 Event.TYPE_CONNECT）
     * @param handler 对应的处理器
     */
    public void registerHandler(String type, EventHandler handler) {
        handlers.put(type, handler);
        System.out.println("[" + name + "] 注册处理器：" + type);
    }

    /**
     * 投递事件：把事件放入事件队列，立即返回（不等待事件被处理）
     * 说明：offer 对无界队列永不失败，投递方（如主线程、其他处理器）绝不会被卡住。
     *
     * @param event 要投递的事件
     */
    public void dispatch(Event event) {
        queue.offer(event);
        System.out.println("[" + name + "] 收到事件入队：" + event);
    }

    /**
     * 线程执行体：单线程事件循环——take 取事件 → 按类型分发 → 回到循环；
     * 取出 EXIT 事件后退出循环，线程正常结束。
     * 说明：整个循环只运行在一个线程里，事件串行处理、天然无数据竞争；
     *      take() 在队列空时阻塞等待，线程休眠、不空转（不消耗 CPU）。
     */
    @Override
    public void run() {
        System.out.println("[" + name + "] 事件循环启动，等待事件...");
        try {
            while (true) {
                Event event = queue.take(); // 队列空 → 事件循环在此休眠等待，不空转耗 CPU
                if (Event.TYPE_EXIT.equals(event.getType())) { // 退出事件：优雅停机
                    System.out.println("[" + name + "] 收到退出事件，事件循环结束");
                    break;
                }
                EventHandler handler = handlers.get(event.getType());
                if (handler == null) { // 没注册过的类型：打印提示后丢弃，循环继续转
                    System.out.println("[" + name + "] 未注册处理器，丢弃事件：" + event);
                    continue;
                }
                System.out.println("[" + name + "] 分发 " + event);
                handler.handle(event); // 单线程串行处理：处理完一个才取下一个
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
