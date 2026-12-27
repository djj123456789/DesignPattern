package com.example.designpattern.workerthread;

/**
 * 【工作者线程模式】(Worker Thread，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Channel（通道——内部持有 3 名固定工作者与容量 10 的请求队列）、ClientThread（生产者）等模式角色组装起来跑一遍
 * 类结构：WorkerThreadDemo 扮演组装者：创建 1 个 Channel（固定 3 名工作者 + 容量 10 的请求队列），
 *         创建 2 个 ClientThread（生产者）并发投递 12 个请求，最后关闭通道。
 * 设计思路：演示分三步走——(1) 展示"固定工作者"：无论多少请求，同时干活的线程永远 3 个；
 *         (2) 展示"请求队列"：当 3 名工作者都忙时，新请求在队列中排队（观察排队数变化）；
 *         (3) 展示"正确 shutdown"：温和停机，等队列清空后才退出。
 * 适用场景：教学演示，直观观察生产/消费解耦与线程复用的效果。
 * 运行方式：java com.example.designpattern.workerthread.WorkerThreadDemo
 * 通俗理解：银行开门营业——两名大堂客户（2 个 ClientThread）轮流取号（投递请求），
 *         3 个窗口（固定工作者）按号办理；本演示就像看监控回放：号单队列如何积压又清空、
 *         窗口如何马不停蹄地一个接一个办。
 */
public class WorkerThreadDemo {

    /**
     * 程序入口：组装通道与生产者，演示"请求队列 + 固定工作者线程"
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 工作者线程模式（Worker Thread）演示 ==========");
        System.out.println("固定工作者数：3，请求队列容量：10，生产者：2 个客户端共 12 个请求\n");

        // 1. 创建通道：内部一次性建好"3 名固定工作者 + 请求队列"
        //    演示特征：工作者在通道创建时就固定为 3 个，之后不再增减（这是模式的"固定"含义）
        Channel channel = new Channel();

        // 2. 启动 2 个生产者线程：每个客户端投递 6 个请求，共 12 个
        //    演示特征：生产者只管投递（takeRequest 放入队列立即返回），不等待任务完成——生产与消费解耦
        Thread clientA = new Thread(new ClientThread(channel, "Client-A", 0, 6), "Client-A");
        Thread clientB = new Thread(new ClientThread(channel, "Client-B", 100, 6), "Client-B");
        clientA.start();
        clientB.start();

        // 3. 等待两个生产者全部投递完（join：主线程停下来等子线程结束）
        clientA.join();
        clientB.join();
        System.out.println("\n两个客户端均已投递完毕，等待工作者线程消化队列...\n");

        // 4. 关闭通道：shutdown 后不再接新任务，但会等队列里的请求全部处理完
        //    演示特征：正确的 shutdown 流程——温和停机（白话：先清空手上和排队的活，再关门）
        channel.shutdown();

        System.out.println("==================================================");
    }
}
