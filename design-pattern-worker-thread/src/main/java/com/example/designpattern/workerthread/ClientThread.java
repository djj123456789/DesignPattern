package com.example.designpattern.workerthread;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 【工作者线程模式】(Worker Thread，并发模式)——客户端线程（ClientThread）：任务生产者
 * 职责：模拟多个客户端并发投递请求——每个客户端不断创建 Request 并交给 Channel，
 *       投递完立即返回（异步），不关心任务何时、由谁执行。
 * 角色：客户端线程（ClientThread）——生产者（Producer）；只与 Channel 打交道，
 *       绝不直接 new Thread 处理任务，这正是模式解耦的体现。
 * 类结构：ClientThread 实现 Runnable，持有 Channel 引用、客户端名称、任务编号起始值与
 *         要投递的请求数；run() 中循环创建 Request 调用 channel.takeRequest()，
 *         间隔随机小睡模拟人类操作节奏。
 * 设计思路：多个 ClientThread 同时投递 → 队列可能积压 → 但工作者始终只有固定 3 个，
 *         恰好能演示"生产与消费速度不匹配时，队列与固定工作者如何配合削峰"。
 * 适用场景：任何需要模拟并发生产者的压测/演示：Web 请求压测、消息生产者模拟等。
 * 通俗理解：银行里的多名客户——有的走得快、有的走得慢，各自取号后就把问题交给柜台；
 *         客户之间互不干扰，柜台忙不过来时号单自然在队列里排队。
 */
public class ClientThread implements Runnable {

    /** 所属通道：请求统一投递到这里 */
    private final Channel channel;

    /** 客户端名称：输出时区分是谁投递的 */
    private final String name;

    /** 任务编号起始值：不同客户端分配不同号段，一眼看出请求来自哪个客户端 */
    private final int startTaskId;

    /** 该客户端要投递的请求数量 */
    private final int requestCount;

    /**
     * 构造一个客户端线程
     *
     * @param channel     请求投递的目标通道
     * @param name        客户端名称（仅用于打印）
     * @param startTaskId 任务编号起始值（从 startTaskId+1 开始编号）
     * @param requestCount 该客户端计划投递的请求数
     */
    public ClientThread(Channel channel, String name, int startTaskId, int requestCount) {
        this.channel = channel;
        this.name = name;
        this.startTaskId = startTaskId;
        this.requestCount = requestCount;
    }

    /**
     * 生产者逻辑：连续创建并投递 requestCount 个请求
     * 说明：takeRequest 是异步投递（放入队列即返回），所以生产者可以"闭着眼睛连投"，
     * 不用等上一个任务做完——这是 Worker Thread 模式提高吞吐量的关键。
     */
    @Override
    public void run() {
        for (int i = 1; i <= requestCount; i++) {
            // 每个请求分配全局唯一的编号（不同客户端号段不同），便于区分来源
            Request request = new Request(startTaskId + i);
            channel.takeRequest(request);
            try {
                // 随机休息 100~300ms：模拟"人发请求总有间隔"，让两个生产者的节奏错开
                Thread.sleep(100 + ThreadLocalRandom.current().nextInt(200));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println(name + " 已投递完全部请求，退出");
    }
}
