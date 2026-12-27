package com.example.designpattern.guardedsuspension;

import java.util.LinkedList;

/**
 * 【保护性暂挂模式】(Guarded Suspension，并发模式)——请求队列（RequestQueue）：条件变量容器
 * 职责：作为"放数据"与"取数据"两个线程之间的缓冲区；条件不满足时让线程等待（wait），
 *      条件满足后唤醒（notifyAll）继续执行——整个模式的核心。
 * 角色：条件变量容器（GuardedObject，被守护对象）——守护着"队列不满""队列非空"两个条件，
 *      所有线程必须等条件成立才能通过。
 * 类结构：内部用 LinkedList 存放请求，capacity 限制队列容量；putRequest/getRequest 两个方法
 *        全部 synchronized，并用 while 循环 + wait()/notifyAll() 实现"等待-通知"。
 * 设计思路：守护条件（白话：进门前必须满足的检查条件）必须用 while 循环反复检查，而不是 if——
 *         因为线程被唤醒（wake up）后条件可能又被其他线程抢先破坏了（虚假唤醒/竞争），
 *         必须重新检查才安全。队列满 → 放数据的线程"暂挂"（暂停等待）；队列空 → 取数据的线程暂挂。
 * 适用场景：线程间需要等待"某个条件成熟"再继续的场景，如：连接池取连接（池空则等）、
 *         线程间传递数据、生产者消费者队列（本模式是它的简化教学版）。
 * 通俗理解：公交站台的长椅——车（条件）没来，乘客（线程）就坐在长椅上"暂挂"等待；
 *         车到站了（条件满足）通知所有等车的人，大家起来继续走。等车期间不空转、不耗 CPU。
 */
public class RequestQueue {

    /** 底层缓冲队列：JDK 的 LinkedList，配合 synchronized 保证线程安全 */
    private final LinkedList<Request> queue = new LinkedList<Request>();

    /** 队列容量上限：队列满时，放数据的线程必须等待 */
    private final int capacity;

    /**
     * 创建指定容量的请求队列
     *
     * @param capacity 队列最多能暂存的请求数（满则让放数据线程等待）
     */
    public RequestQueue(int capacity) {
        this.capacity = capacity;
    }

    /**
     * 放入请求（供"放数据线程"调用）：队列满 → 当前线程暂挂等待；有空位 → 放入并唤醒取数据线程
     * 守护条件：queue.size() &lt; capacity（队列未满）
     *
     * @param request 要放入的请求
     * @throws InterruptedException 线程在等待时被中断
     */
    public synchronized void putRequest(Request request) throws InterruptedException {
        // 守护条件检查：必须用 while 而不是 if！线程被唤醒后要重新确认队列确实有空位
        while (queue.size() >= capacity) {
            System.out.println("    [RequestQueue] 队列已满(" + capacity + "个)，"
                    + Thread.currentThread().getName() + " 暂挂等待...");
            wait(); // 释放锁并进入等待（暂挂），直到有线程取走数据后调用 notifyAll 唤醒
        }
        queue.addLast(request); // 条件满足，继续执行：放入队尾
        System.out.println("    [RequestQueue] 放入 " + request + "，当前队列长度 " + queue.size());
        notifyAll(); // 通知等待中的取数据线程：队列非空了，可以来取
    }

    /**
     * 取出请求（供"取数据线程"调用）：队列空 → 当前线程暂挂等待；非空 → 取出并唤醒放数据线程
     * 守护条件：!queue.isEmpty()（队列非空）
     *
     * @return 队首的请求
     * @throws InterruptedException 线程在等待时被中断
     */
    public synchronized Request takeRequest() throws InterruptedException {
        // 守护条件检查：while 保证被唤醒后重新确认队列确实非空（防止虚假唤醒）
        while (queue.isEmpty()) {
            System.out.println("    [RequestQueue] 队列为空，"
                    + Thread.currentThread().getName() + " 暂挂等待...");
            wait(); // 释放锁并等待（暂挂），直到有线程放入数据后调用 notifyAll 唤醒
        }
        Request request = queue.removeFirst(); // 条件满足，取出队首请求
        System.out.println("    [RequestQueue] 取出 " + request + "，当前队列长度 " + queue.size());
        notifyAll(); // 通知等待中的放数据线程：队列有空位了，可以继续放
        return request;
    }
}
