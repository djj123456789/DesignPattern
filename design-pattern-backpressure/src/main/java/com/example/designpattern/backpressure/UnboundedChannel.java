package com.example.designpattern.backpressure;

import java.util.ArrayList;
import java.util.List;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——变体对比：无界通道（反例），放多少都接, 没有背压
 * 职责：put() 永不阻塞、来多少收多少；演示"没有背压"时生产速度远大于消费速度的后果——
 *      货物（内存中的消息）无限堆积，内存终有被撑爆的一天。
 * 角色：反例写法——不是模式角色，是拿来与 BoundedChannel（有界背压方案）对比的"反面教材"。
 * 类结构：实现 ItemChannel（接口相同，生产/消费代码一行不改即可换用）；内部 List 无容量上限。
 * 设计思路：故意去掉容量限制，让"生产 10 件只要一瞬间、消费一件却要 300ms"的速度差
 *         直接体现在通道积压上——积压越多，内存占用越大；现实系统消息积压到
 *         内存溢出（OOM：内存被吃光导致程序崩溃）就是这么来的。
 * 适用场景：只用于对比演示，说明为什么响应式系统要背压（对照 JDK 无界的
 *         LinkedBlockingQueue 作缓冲时同样存在堆积风险）。
 * 通俗理解：无限长传送带——上游工人拼命放货，传送带一直接；货越堆越多，
 *         车间（内存）总有被堆满的一天，而且堆着的货全是成本。
 */
public class UnboundedChannel implements ItemChannel {

    /** 无界缓冲：没有容量上限，来多少收多少 */
    private final List<Item> buffer = new ArrayList<Item>();
    /** 历史最大积压：演示对比用 */
    private int maxObservedSize = 0;

    /**
     * 放入工件：永不阻塞（没有容量上限，即没有背压）
     *
     * @param item 要放入的工件
     * @throws InterruptedException 接口契约保留（本实现不会阻塞，实际不会抛出）
     */
    @Override
    public synchronized void put(Item item) throws InterruptedException {
        buffer.add(item); // 无容量限制: 永不阻塞, 来多少收多少——没有背压
        if (buffer.size() > maxObservedSize) {
            maxObservedSize = buffer.size();
        }
        System.out.println("    [无界通道] " + item + " 已放入, 当前积压 " + buffer.size() + "（没有容量上限!）");
        notifyAll(); // 唤醒可能在等待取货的消费者
    }

    /**
     * 取出工件：队列空时阻塞等待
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
        System.out.println("    [无界通道] " + item + " 被取走, 当前积压 " + buffer.size());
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
     * 容量上限：无界通道没有上限
     *
     * @return Integer.MAX_VALUE（表示无上限）
     */
    @Override
    public int capacity() {
        return Integer.MAX_VALUE;
    }

    /**
     * 历史最大积压（演示对比用：无背压时积压会飙到生产总数）
     *
     * @return 历史最大积压数量
     */
    public synchronized int getMaxObservedSize() {
        return maxObservedSize;
    }
}
