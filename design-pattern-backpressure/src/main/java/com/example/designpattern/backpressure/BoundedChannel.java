package com.example.designpattern.backpressure;

import java.util.ArrayList;
import java.util.List;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——有界通道（容量 3）：满了就让生产者等着, 背压的发源地
 * 职责：容量固定为 3 的通道；put() 时若通道已满，当前生产者线程阻塞（wait），
 *      直到消费者 take() 腾出位置并 notifyAll 唤醒——生产者被下游能力"按住"，这就是背压信号。
 * 角色：有界通道（BoundedChannel）——模式的核心：背压机制就在这里发生。
 * 类结构：实现 ItemChannel；内部用 List 缓冲 + synchronized + wait/notifyAll 手写阻塞逻辑，
 *         并记录 maxObservedSize（历史最大积压）供演示证明"队列永不超过容量"。
 * 设计思路：不借用 JDK 阻塞队列而是手写 wait/notifyAll（等待/通知：让线程睡着等条件成立、
 *         条件成立后被叫醒的机制），是为了把背压的底层机制演出来——
 *         "满 → 等（阻塞生产）→ 空出位置 → 通知（唤醒生产）"；
 *         注意两点并发铁律：wait 必须放在 while 循环里判条件（防止虚假唤醒：线程没等到
 *         条件成立就被意外叫醒的现象）、共享状态（缓冲列表）的读写全部在 synchronized 块内。
 * 适用场景：需要限制内存占用的缓冲。对照：JDK 的 ArrayBlockingQueue（内部正是同样的
 *         wait/notifyAll 实现，天然背压）、Reactive Streams 背压（下游 request(n) 声明
 *         处理能力，上游按量生产——"下游能力反作用于上游"的协议版）。
 * 通俗理解：流水线节拍——3 格短传送带，下游工位做不快，传送带一满，上游工人自动停手
 *         等着（背压），下游拿走一件他再放一件，货永远不会堆上天。
 */
public class BoundedChannel implements ItemChannel {

    /** 通道容量：故意设小（3），让"满 → 生产者等"频繁上演 */
    private static final int CAPACITY = 3;
    /** 有界缓冲：共享状态，所有读写都在 synchronized 块内 */
    private final List<Item> buffer = new ArrayList<Item>();
    /** 历史最大积压：演示对比用（证明积压永不超过容量） */
    private int maxObservedSize = 0;

    /**
     * 放入工件：通道满则阻塞等待（背压信号），直到消费者取走一件
     * 职责：背压的核心动作——"满 → 等"，上游生产速度被下游消费能力按住。
     *
     * @param item 要放入的工件
     * @throws InterruptedException 阻塞等待时被中断
     */
    @Override
    public synchronized void put(Item item) throws InterruptedException {
        while (buffer.size() >= CAPACITY) {
            // 背压信号：通道已满, 生产者线程在此挂起, 直到消费者取走一件并 notifyAll
            System.out.println("    [通道] 已满(" + buffer.size() + "/" + CAPACITY + "), " + item
                    + " 无法放入 → 生产者被背压阻塞...");
            wait();
        }
        buffer.add(item);
        if (buffer.size() > maxObservedSize) {
            maxObservedSize = buffer.size();
        }
        System.out.println("    [通道] " + item + " 已放入, 当前积压 " + buffer.size() + "/" + CAPACITY);
        notifyAll(); // 唤醒可能在等待取货的消费者
    }

    /**
     * 取出工件：队列空则阻塞等待；取走后 notifyAll 唤醒被背压阻塞的生产者
     * 职责：背压的解除动作——"空出位置 → 通知"，生产者被唤醒继续生产。
     *
     * @return 队首的工件
     * @throws InterruptedException 阻塞等待时被中断
     */
    @Override
    public synchronized Item take() throws InterruptedException {
        while (buffer.isEmpty()) {
            wait(); // 队列空: 消费者在此等待, 直到生产者放入一件并 notifyAll
        }
        Item item = buffer.remove(0);
        System.out.println("    [通道] " + item + " 被取走, 当前积压 " + buffer.size() + "/" + CAPACITY);
        notifyAll(); // 关键: 腾出位置后通知阻塞中的生产者, 背压解除, 生产者被唤醒继续生产
        return item;
    }

    /**
     * 当前积压数量
     *
     * @return 当前积压数量
     */
    @Override
    public synchronized int size() {
        return buffer.size();
    }

    /**
     * 容量上限：固定 3
     *
     * @return 通道容量 3
     */
    @Override
    public int capacity() {
        return CAPACITY;
    }

    /**
     * 历史最大积压（演示对比用：有背压时永远 ≤ 容量）
     *
     * @return 历史最大积压数量
     */
    public synchronized int getMaxObservedSize() {
        return maxObservedSize;
    }
}
