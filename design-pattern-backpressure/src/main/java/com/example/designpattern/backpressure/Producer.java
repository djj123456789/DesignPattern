package com.example.designpattern.backpressure;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——生产者：上游工位, 快速生产, 被通道"按住"节奏
 * 职责：生产 count 件数据项并放入通道；通道有界且已满时，put() 阻塞 → 生产者自然减速——
 *      生产节奏被下游消费能力反作用（背压），无需生产者自己写任何限速代码。
 * 角色：生产者（Producer）——模式的上游：速度由通道"顺带"调节。
 * 类结构：实现 Runnable 交给 Thread 运行；持有 ItemChannel 引用（面向接口编程，
 *         不感知有界/无界——换通道变体时本类一行不改）。
 * 设计思路：生产者的代码里没有任何 sleep 限速——它的节奏完全由通道状态决定：
 *         有界通道满 → put 阻塞 → 生产变慢；这正是背压的精髓"下游能力反作用于上游速度"，
 *         而不是上游自己拍脑袋降速。打印每次放入前后的状态，阻塞间隙肉眼可见。
 * 适用场景：数据采集、任务投递等上游生产角色。对照：Reactive Streams（响应式流规范：
 *         规定上下游之间如何按能力传数据的标准）中 Publisher（发布者）按订阅者
 *         request(n) 的数量生产数据。
 * 通俗理解：流水线上游工位——只管埋头干活放货；传送带一满，他自然就得停手等
 *         （put 阻塞），不用任何人喊他慢点，带子的长度自动管着他的节奏。
 */
public class Producer implements Runnable {

    /** 交付通道：面向接口编程，不感知有界/无界 */
    private final ItemChannel channel;
    /** 生产总数 */
    private final int count;
    /** 工人名字：打印时区分角色 */
    private final String name;

    /**
     * 构造生产者
     *
     * @param channel 交付通道（有界/无界均可）
     * @param count   要生产的工件数量
     * @param name    工人名字（打印用）
     */
    public Producer(ItemChannel channel, int count, String name) {
        this.channel = channel;
        this.count = count;
        this.name = name;
    }

    /**
     * 生产循环：快速生产 count 件，通道满时 put() 自然阻塞（背压减速）
     * 职责：演示"生产者不用自己限速，通道替他限速"。
     */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= count; i++) {
                Item item = new Item(i);
                System.out.println("    [" + name + "] 生产出 " + item + ", 准备放上传送带");
                channel.put(item); // 有界通道满时, 生产者在这一行被阻塞——生产节奏被下游按住
                System.out.println("    [" + name + "] " + item + " 已交付通道, 继续生产下一件");
            }
            System.out.println("    [" + name + "] " + count + " 件全部交付完毕, 收工");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志（线程协作式取消的规矩），干净退出
        }
    }
}
