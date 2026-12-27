package com.example.designpattern.backpressure;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——慢消费者：下游工位, 每 300ms 才消化一件
 * 职责：从通道 take() 一件、模拟 300ms 加工耗时、再取下一件，共消费 count 件；
 *      消费速度故意做慢，是"背压"的诱因——下游慢, 上游才被按住。
 * 角色：消费者（Consumer）——模式的下游：它的能力（速度）决定上游的生产节奏。
 * 类结构：实现 Runnable 交给 Thread 运行；持有 ItemChannel 引用（面向接口编程）。
 * 设计思路：消费者慢不是 bug 而是场景设定——现实里下游（数据库、第三方接口、慢速设备）
 *         经常比上游慢，背压正是为这种速度差而生的；take() 在队列空时同样会阻塞等待，
 *         与 put() 满时阻塞形成对称的一对。
 * 适用场景：慢速下游处理逻辑。对照：Reactive Streams 中 Subscriber（订阅者）
 *         按自身处理能力 request(n) 拉取数据——"我能吃多少，就给我多少"。
 * 通俗理解：流水线下游工位——每 300ms 才能做完一件，传送带上的货他慢慢取；
 *         他取一件，上游才能放一件，整个流水线自动变成他的节拍。
 */
public class SlowConsumer implements Runnable {

    /** 取货通道：面向接口编程 */
    private final ItemChannel channel;
    /** 要消费的总件数 */
    private final int count;
    /** 工人名字：打印时区分角色 */
    private final String name;

    /**
     * 构造慢消费者
     *
     * @param channel 取货通道（有界/无界均可）
     * @param count   要消费的工件数量
     * @param name    工人名字（打印用）
     */
    public SlowConsumer(ItemChannel channel, int count, String name) {
        this.channel = channel;
        this.count = count;
        this.name = name;
    }

    /**
     * 消费循环：每 300ms 消化一件，共消费 count 件
     * 职责：演示"下游慢"——慢到上游有界通道被塞满、生产者被按住。
     */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= count; i++) {
                Item item = channel.take(); // 通道空时, 消费者在这一行等待——与 put 的阻塞对称
                System.out.println("    [" + name + "] 取到 " + item + ", 加工中(300ms)...");
                Thread.sleep(300); // 模拟慢速加工：下游每 300ms 才能消化一件
                System.out.println("    [" + name + "] " + item + " 加工完成");
            }
            System.out.println("    [" + name + "] " + count + " 件全部加工完毕, 收工");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志，干净退出
        }
    }
}
