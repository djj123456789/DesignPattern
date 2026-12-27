package com.example.designpattern.producerconsumer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【生产者消费者模式】(Producer-Consumer，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 PCQueue（管道——容量 3 的阻塞队列）、Producer（生产者——生产产品并投递终止哨兵）、Consumer（消费者——吃到哨兵为止）等模式角色组装起来跑一遍
 * 类结构：ProducerConsumerDemo 扮演编排者：一个容量 3 的管道，2 名生产者各生产 3 件产品，
 *         2 名消费者同时开工；用 ExecutorService（线程池，白话：预先雇好、循环使用的一批线程）
 *         统一管理 4 个线程。
 * 设计思路：生产慢（150ms/件）、消费更慢（300ms/件）、队列又小（3），三处刻意设计让
 *         "队列满 → 生产者等""队列空 → 消费者等"两种阻塞都会发生；
 *         最后靠终止哨兵收尾，线程池 shutdown + awaitTermination 保证程序干净退出。
 * 适用场景：教学演示，直观展示阻塞队列如何解耦生产与消费。
 * 运行方式：java com.example.designpattern.producerconsumer.ProducerConsumerDemo
 * 通俗理解：看一家迷你自助餐厅的营业录像——两个厨师（生产者）慢悠悠炒菜，
 *         两个食客（消费者）慢悠悠吃，取餐台（队列）只有 3 个位置；
 *         台子一满厨师就端着菜等，台子一空食客就排队等，谁都不催谁。
 */
public class ProducerConsumerDemo {

    /**
     * 程序入口：2 生产 2 消费跑完一轮，观察队列满/空两种阻塞，最后干净退出
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 awaitTermination 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 生产者消费者模式(Producer-Consumer)演示 ==========");
        System.out.println("分工：2 名生产者各产 3 件 + 2 名消费者；管道是容量 3 的阻塞队列\n");

        // 容量 3 的管道：队列满 → 生产者 put 阻塞；队列空 → 消费者 take 阻塞
        PCQueue queue = new PCQueue();

        // 线程池统一管理 4 个线程：结束时必须 shutdown，池内线程是非守护线程，
        // 不关的话程序永远不会退出
        ExecutorService pool = Executors.newFixedThreadPool(4);
        // 2 名生产者：各自生产 3 件产品 + 1 个终止哨兵（共 6 件产品 + 2 个哨兵）
        pool.execute(new Producer(queue, 3));
        pool.execute(new Producer(queue, 3));
        // 2 名消费者：一直吃到各自的终止哨兵为止
        pool.execute(new Consumer(queue));
        pool.execute(new Consumer(queue));

        // 优雅关闭：不再接新任务，等待已提交的 4 个线程全部自然结束
        // 演示特征：shutdown 是"温和停机"——先把手上和排队的活干完再关门
        pool.shutdown();
        // 最多等 15 秒：全部线程跑完（各自收到哨兵退出）返回 true；超时返回 false
        boolean finished = pool.awaitTermination(15, TimeUnit.SECONDS);
        System.out.println("\n==================================================");
        System.out.println(finished
                ? "演示结束：6 件产品全部被消费，4 个线程均已正常退出，程序不会卡死"
                : "警告：线程未在 15 秒内结束");
    }
}
