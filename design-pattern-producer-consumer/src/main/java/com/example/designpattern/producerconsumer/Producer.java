package com.example.designpattern.producerconsumer;

/**
 * 【生产者消费者模式】(Producer-Consumer，并发模式)——生产者（Producer）：制造产品的一方
 * 职责：以固定节奏生产 count 件产品投入管道，最后投入一件终止哨兵（poison pill）通知消费者收工；
 *      管道满时自动阻塞，绝不关心消费者在干什么。
 * 角色：生产者（Producer）——只管"造"，造完往队列一放就继续，与消费者零耦合。
 * 类结构：实现 Runnable，持有管道引用、生产件数；run() 循环 count+1 次
 *         （前 count 次真产品，最后 1 次哨兵），每次生产间隔约 150ms（模拟生产耗时）。
 * 设计思路：生产节奏与消费节奏刻意错开——本演示中消费比生产慢，
 *         消费者会频繁撞上"队列空 → 阻塞等待"，直观展示解耦的意义：
 *         生产者完全不需要知道有几个消费者、他们快不快。
 * 适用场景：消息发送方、任务提交方、数据采集线程等。
 * 通俗理解：后厨厨师——按自己的节奏炒菜，炒好往取餐台一放，台子满了就端在手里等；
 *         从来不管前面有没有服务员端菜。
 */
public class Producer implements Runnable {

    /** 生产间隔（毫秒）：模拟炒一道菜要花的时间 */
    private static final long PRODUCE_MILLIS = 150L;

    /** 生产管道：产品全部投入这里 */
    private final PCQueue queue;

    /** 本生产者要生产的产品件数（不含终止哨兵） */
    private final int productCount;

    /**
     * 构造生产者
     *
     * @param queue        目标管道
     * @param productCount 生产件数
     */
    public Producer(PCQueue queue, int productCount) {
        this.queue = queue;
        this.productCount = productCount;
    }

    /**
     * 线程执行体：生产 productCount 件产品，最后投递终止哨兵
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            for (int i = 1; i <= productCount; i++) {
                Thread.sleep(PRODUCE_MILLIS); // 模拟生产耗时
                queue.put(new Product(i, name)); // 满则自动阻塞，不需要自己写等待代码
            }
            // 终止哨兵（poison pill）：通知消费者"我这边生产完了"，消费者收到后即可下班
            queue.put(new Product(-1, name));
            System.out.println(name + " 已投递终止哨兵，生产任务结束");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
