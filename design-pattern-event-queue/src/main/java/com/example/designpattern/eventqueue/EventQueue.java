package com.example.designpattern.eventqueue;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 【事件队列模式】(Event Queue，并发模式)——事件队列（EventQueue）：事件的排队与分发通道
 * 职责：封装 JDK 的 LinkedBlockingQueue（无界阻塞队列），提供 enqueue/dequeue；
 *       发布者把事件投入队列即可继续跑，订阅者从队列按序取出处理——产生与处理完全解耦。
 * 角色：事件队列（Queue）——模式的核心：它保证"先来先处理"的顺序，并吸收瞬时流量尖峰
 *       （白话：事件突然集中涌来时用队列暂存，处理方按自己的节奏慢慢消化）。
 * 类结构：内部持有一个 LinkedBlockingQueue&lt;GameEvent&gt;，enqueue/dequeue 直接委托，
 *       每次操作前后打印队列长度，把"排队与消化"演出来。
 * 设计思路：事件队列与生产者消费者模式的管道机制相同（都是阻塞队列），
 *         但语义侧重不同——生产者消费者关心"货物缓冲与吞吐"，事件队列关心
 *         "事件的排队、按序分发与处理时机解耦"；消息中间件（Kafka/RabbitMQ）的
 *         队列就是它的工业级放大版，游戏引擎的主循环消息泵是它的经典老家。
 * 适用场景：游戏事件总线、消息中间件缓冲、GUI 事件分发、日志异步落盘等。
 * 通俗理解：游戏里的"战报信箱"——战场上同时响起枪声和爆炸声，战报（事件）先投进信箱
 *         （队列）排好队，处理系统一封一封按投递顺序拆看，谁也不会插队。
 */
public class EventQueue {

    /** JDK 的阻塞队列：enqueue 不阻塞（无界），dequeue 在队列空时阻塞等待 */
    private final BlockingQueue<GameEvent> queue = new LinkedBlockingQueue<GameEvent>();

    /**
     * 事件入队（供发布者调用）：立即返回，发布者不用等事件被处理
     *
     * @param event 要投递的事件
     */
    public void enqueue(GameEvent event) {
        queue.offer(event);
        System.out.println("    [事件队列] 入队：" + event + "，当前队列长度 " + queue.size());
    }

    /**
     * 事件出队（供订阅者调用）：队列空则当前线程阻塞，直到有新事件
     *
     * @return 队首的事件
     * @throws InterruptedException 阻塞等待时被中断
     */
    public GameEvent dequeue() throws InterruptedException {
        GameEvent event = queue.take(); // 队列空 → 订阅者在此休眠等待，不空转耗 CPU
        System.out.println("    [事件队列] 出队：" + event + "，剩余队列长度 " + queue.size());
        return event;
    }
}
