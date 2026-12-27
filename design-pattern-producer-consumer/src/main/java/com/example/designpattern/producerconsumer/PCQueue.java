package com.example.designpattern.producerconsumer;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * 【生产者消费者模式】(Producer-Consumer，并发模式)——管道（PCQueue）：阻塞队列封装
 * 职责：封装 JDK 的 ArrayBlockingQueue（有界阻塞队列），提供 put/take 两个方法；
 *      队列满时 put 自动阻塞、队列空时 take 自动阻塞，生产与消费完全解耦。
 * 角色：缓冲区/管道（Channel）——模式的核心：生产者把产品放入队列即可返回，
 *      消费者从队列取产品，双方互不见面、互不等待对方的节奏。
 * 类结构：内部持有一个 ArrayBlockingQueue&lt;Product&gt;（容量 3），put/take 直接委托，
 *      每次操作前后打印队列状态（长度/容量），把"满了就等、空了就等"演出来。
 * 设计思路：阻塞队列（白话：满了放不进去就等、空了取不出来也等）正是生产者消费者模式的
 *      现成实现——ArrayBlockingQueue 内部用 wait/notify 实现等待-通知
 *      （与保护性暂挂模式同一套机制，可对照学习），我们只需封装打印，不必重造轮子。
 * 适用场景：削峰填谷（白话：任务来得猛，用队列暂存、由固定线程慢慢消化）、解耦生产与消费、
 *         消息中间件内部缓冲、线程池任务队列等。
 * 通俗理解：自助餐厅的取餐台——厨师（生产者）把菜放上台子就回去继续炒，
 *         食客（消费者）从台子上取；台子堆满厨师就端着菜等，台子空着食客就排队等，
 *         两边谁也不用催谁。
 */
public class PCQueue {

    /** 队列容量：故意设小（3），让"满了等、空了等"频繁上演 */
    private static final int CAPACITY = 3;

    /** JDK 的阻塞队列：put/take 自带"满则等、空则等"，线程安全由 JDK 保证 */
    private final ArrayBlockingQueue<Product> queue = new ArrayBlockingQueue<Product>(CAPACITY);

    /**
     * 放入产品（供生产者调用）：队列满则当前线程阻塞，直到有位置
     * 说明：阻塞发生在 put 内部，调用方（生产者）无需自己写任何等待逻辑。
     *
     * @param product 要放入的产品
     * @throws InterruptedException 阻塞等待时被中断
     */
    public void put(Product product) throws InterruptedException {
        System.out.println("    [管道] " + product + " 请求入队，当前队列长度 "
                + queue.size() + "/" + CAPACITY);
        queue.put(product); // 队列满 → 生产者在这里被"挂起"，有位置才继续
        System.out.println("    [管道] " + product + " 已入队，当前队列长度 "
                + queue.size() + "/" + CAPACITY);
    }

    /**
     * 取出产品（供消费者调用）：队列空则当前线程阻塞，直到有产品
     * 说明：阻塞发生在 take 内部，调用方（消费者）无需自己写任何等待逻辑。
     *
     * @return 队首的产品
     * @throws InterruptedException 阻塞等待时被中断
     */
    public Product take() throws InterruptedException {
        System.out.println("    [管道] 消费者请求取货，当前队列长度 "
                + queue.size() + "/" + CAPACITY);
        Product product = queue.take(); // 队列空 → 消费者在这里被"挂起"，有货才继续
        System.out.println("    [管道] " + product + " 已出队，当前队列长度 "
                + queue.size() + "/" + CAPACITY);
        return product;
    }
}
