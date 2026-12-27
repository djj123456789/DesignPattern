package com.example.designpattern.backpressure;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——演示客户端：流水线节拍对照实验
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 UnboundedChannel（无界通道——无背压的反例）、BoundedChannel（有界通道——容量 3，满则阻塞按住上游）、Producer（生产者/上游工位）、SlowConsumer（慢消费者/下游工位）等模式角色组装起来跑一遍
 * 类结构：BackpressureDemo 扮演编排者：同一对生产者/消费者先后跑在两套通道上——
 *         先无界通道（无背压，变体反例）后有界通道（背压），对比积压水位与生产节奏。
 * 设计思路：演示用"同一组工人换两条传送带"的对照实验：无界带子上货物疯狂堆积
 *         （内存风险），有界带子上生产者被自然按住、积压永远 ≤ 容量；
 *         Thread + join 等待两个线程自然结束，演示确定、干净退出。
 * 适用场景：教学演示，直观感受背压"下游能力反作用于上游速度，防止内存爆掉"。
 * 运行方式：java com.example.designpattern.backpressure.BackpressureDemo
 * 通俗理解：让同一组上下游工人分别在无限长传送带与 3 格短传送带上各干一遍活，
 *         看前者堆货如山、后者节拍平稳。
 */
public class BackpressureDemo {

    /**
     * 程序入口：无界通道（无背压）与有界通道（背压）两组对照实验
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 背压模式（Backpressure）演示 ==========");
        System.out.println("场景：流水线节拍——下游工位(消费者)做不快, 上游传送带(生产者)就放慢投放节奏\n");

        // 1. 变体对比场景一：无界通道——生产者狂放 10 件, 通道无限接货, 货物堆积成山
        //    演示特征：没有背压时, 生产(瞬时)与消费(300ms/件)的速度差全部转化为堆积, 内存被越占越多
        System.out.println("【场景一】无界通道：上游拼命放货, 下游慢慢消化（没有背压）...");
        UnboundedChannel unbounded = new UnboundedChannel();
        Thread fastProducer = new Thread(new Producer(unbounded, 10, "上游工位"), "producer-unbounded");
        Thread slowConsumer1 = new Thread(new SlowConsumer(unbounded, 10, "下游工位"), "consumer-unbounded");
        fastProducer.start();
        slowConsumer1.start();
        joinQuietly(fastProducer);  // 等生产线程自然结束
        joinQuietly(slowConsumer1); // 等消费线程自然结束（10 件 × 300ms ≈ 3 秒）
        System.out.println("[结果] 无界通道最大积压 " + unbounded.getMaxObservedSize()
                + " 件——生产 10 件只需一瞬间, 消费却要 3 秒, 货堆上天(内存风险)\n");

        // 2. 场景二：有界通道容量 3——生产者 put 时通道已满 → 阻塞等待, 被下游"按住"节奏
        //    演示特征：背压信号让生产速度自动对齐消费速度, 积压永远 ≤ 容量 3
        System.out.println("【场景二】有界通道（容量 3）：背压把上游节奏按住...");
        BoundedChannel bounded = new BoundedChannel();
        Thread producer2 = new Thread(new Producer(bounded, 10, "上游工位"), "producer-bounded");
        Thread slowConsumer2 = new Thread(new SlowConsumer(bounded, 10, "下游工位"), "consumer-bounded");
        producer2.start();
        slowConsumer2.start();
        joinQuietly(producer2);
        joinQuietly(slowConsumer2);
        System.out.println("[结果] 有界通道最大积压 " + bounded.getMaxObservedSize()
                + " 件——始终 ≤ 容量 " + bounded.capacity() + ", 内存占用可控, 生产自动对齐下游节拍");

        // 3. 对比总结：同样 10 件货、同一个慢消费者，有界/无界两种带子的结局
        //    演示特征：背压 = 下游能力反作用于上游速度——防止内存爆掉的机制
        System.out.println("\n[对比] 无界: 最大积压 " + unbounded.getMaxObservedSize()
                + " 件, 内存越堆越多 | 有界: 最大积压 " + bounded.getMaxObservedSize()
                + " 件(≤ " + bounded.capacity() + "), 上游被自然按住");
        System.out.println("\n==================================================");
        System.out.println("总结：背压 = 下游能力反作用于上游速度, 防止内存爆掉（JDK BlockingQueue 天然背压）");
    }

    /**
     * 等待线程结束（最多 10 秒），保证演示干净退出
     * 职责：10 件货 × 300ms ≈ 3 秒，10 秒上限足够宽裕；超时只打印警告，主程序不卡死。
     *
     * @param thread 要等待的线程
     */
    private static void joinQuietly(Thread thread) {
        try {
            thread.join(10000);
            if (thread.isAlive()) {
                System.out.println("    [警告] 线程 " + thread.getName() + " 未在 10 秒内结束");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 恢复中断标志，干净退出
        }
    }
}
