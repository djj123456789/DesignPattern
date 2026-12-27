package com.example.designpattern.backpressure;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——通道（抽象契约）：生产与消费之间的传送带接口
 * 职责：定义 put（放入）与 take（取出）两个契约，让生产者/消费者面向接口编程——
 *      换用有界/无界两种通道变体时，生产者与消费者代码一行不改。
 * 角色：通道（ItemChannel）——模式中的"传送带"抽象，背压正是在这里发生（或不发生）。
 * 类结构：被 BoundedChannel（有界, 会背压）与 UnboundedChannel（无界, 不背压）两个变体实现；
 *         被 Producer 与 SlowConsumer 持有并调用。
 * 设计思路：把"缓冲"抽象成接口，有界/无界只是两种缓冲策略——这与 Reactive Streams 中
 *         request(n)（下游声明自己能消化多少）背后的思想一致：缓冲策略应当可插拔，
 *         而上游生产代码不应感知缓冲策略的细节。
 * 适用场景：任何需要缓冲生产与消费速度差的场景。对照：JDK 的 BlockingQueue 接口
 *         （ArrayBlockingQueue 有界 / LinkedBlockingQueue 可无界，天然提供背压）、
 *         RxJava/Reactor 的背压策略。
 * 通俗理解：传送带——接口只规定"能放货、能取货"；至于是 3 格短传送带（有界）
 *         还是无限长传送带（无界），是两种不同的带子，但上下游工位干活的方式完全一样。
 */
public interface ItemChannel {

    /**
     * 放入工件：有界实现满时阻塞（背压信号），无界实现永不阻塞
     *
     * @param item 要放入的工件
     * @throws InterruptedException 阻塞等待时被中断
     */
    void put(Item item) throws InterruptedException;

    /**
     * 取出工件：队列空时阻塞等待
     *
     * @return 队首的工件
     * @throws InterruptedException 阻塞等待时被中断
     */
    Item take() throws InterruptedException;

    /**
     * 当前积压数量
     *
     * @return 当前积压数量
     */
    int size();

    /**
     * 容量上限（无界实现返回无上限的表示值）
     *
     * @return 容量上限
     */
    int capacity();
}
