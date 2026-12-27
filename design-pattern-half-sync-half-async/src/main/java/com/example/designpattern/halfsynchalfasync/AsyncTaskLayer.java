package com.example.designpattern.halfsynchalfasync;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 【半同步半异步模式】(Half-Sync/Half-Async，并发模式)——异步层（AsyncTaskLayer）：快速受理的引导员
 * 职责：接收请求、立刻入队、马上返回——受理只花毫秒级时间，把"慢业务"的等待
 *       完全甩给同步层，自身绝不沾手耗时业务。
 * 角色：异步层（Async Layer）——模式中负责"响应速度"的一侧，对应网络框架里
 *       专门处理 IO 事件的线程（如 Netty 的 boss 线程组）。
 * 类结构：持有排队区引用与名字；receive(Task) 打印受理时间（精确到毫秒）后
 *         立即 enqueue 返回，全程无阻塞。
 * 设计思路：异步层的铁律是"快"——只做"接单"这一件轻活；受理时间戳是演示的关键证据，
 *         用它证明"受理 5 单只要几毫秒，办理却要几秒"，两层各司其职。
 * 适用场景：Netty 的 boss 线程组（只负责接入连接、不处理业务）、HTTP 服务器的
 *         接入线程、银行门口的引导员等"快速响应"角色。
 * 通俗理解：银行门口的引导员——顾客进门，他问清办什么、递上号单，几秒钟搞定；
 *         至于柜台要办多久，他不管也不等，转头就接待下一位。
 */
public class AsyncTaskLayer {

    /** 时间格式：HH:mm:ss.SSS，用毫秒级时间戳证明"受理"有多快 */
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /** 引导员名字：打印输出用 */
    private final String name;

    /** 要投递任务的排队区 */
    private final TaskQueue queue;

    /**
     * 构造异步层
     *
     * @param name  引导员名字（用于输出）
     * @param queue 任务要投递到的排队区
     */
    public AsyncTaskLayer(String name, TaskQueue queue) {
        this.name = name;
        this.queue = queue;
    }

    /**
     * 受理一个任务：打印受理时间并立即入队，全程无阻塞、立刻返回
     * 演示要点：受理不办理——这里只入队，办理耗时完全由同步层承担。
     *
     * @param task 要受理的任务
     */
    public void receive(Task task) {
        System.out.println("[" + LocalTime.now().format(TIME) + "] [" + name + "] 受理 "
                + task + "（入队即返回）");
        queue.enqueue(task);
    }
}
