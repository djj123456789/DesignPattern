package com.example.designpattern.idempotentconsumer;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【幂等消费模式】(Idempotent Consumer，工程架构类)——演示客户端：同一消息重复到达三次只处理一次，且并发投递也安全
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Message（消息）、MessageHandler（消息处理器）、NaiveConsumer（普通消费者反例）、IdempotentConsumer（幂等消费者）等模式角色组装起来跑一遍
 * <p>
 * 演示场景：快递短信重复轰炸——同一包裹的多条到件短信（重复消息），只取第一条办事，
 *         后面重复的忽略。
 * 类结构：本类为演示入口（编排者），用三种变体对比：普通消费者重复处理（反例）、
 *         幂等消费者串行去重（正确做法）、3 线程并发投递同一消息仍只处理一次（并发正确性）；
 *         最后打印两种消费者的处理次数对比。
 * 设计思路：先让反例"把 3 遍短信当 3 件事办"，再用幂等消费者对同一批消息去重，
 *         对比同一个消息处理器在两种消费方式下的实际处理次数，去重的价值一目了然；
 *         并发变体用 CountDownLatch（JDK 8 并发工具：计数器减到 0 时唤醒等待它的线程）
 *         让 3 个线程同时起跑，线程池 shutdown + awaitTermination 保证干净退出。
 * 适用场景：教学演示，直观展示消息幂等去重的必要性与并发正确性。
 * 运行方式：java com.example.designpattern.idempotentconsumer.IdempotentConsumerDemo
 * 通俗理解：看一次快递站——不记事的办事员把三条重复短信当三件事办（反例），
 *         换登记簿门卫后同样三条短信只办一件事；就算三个快递员同时塞短信，也照样只办一次。
 */
public class IdempotentConsumerDemo {

    /**
     * 程序入口：演示普通消费者重复处理、幂等消费者去重、并发投递下的幂等正确性
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 等待并发线程结束期间被中断时抛出
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 幂等消费模式（Idempotent Consumer）演示 ==========");
        System.out.println("场景：快递短信重复轰炸——同一包裹多条到件短信，只取第一条办事，后面重复的忽略\n");

        // 1. 共享的消息处理器：业务本身不区分消息是第几次到达
        System.out.println("--- 消息处理器就绪（业务本身不感知重复） ---");
        MessageHandler handler = new MessageHandler();

        // 2. 变体一（反例）：普通消费者——同一条消息投递 3 次，就处理 3 次
        //    演示特征：网络重投/重试必然产生重复消息，不去重的消费者把重复消息当真办事
        //    （现实中就是重复发货、重复扣款）
        System.out.println("\n--- 变体一（反例）：普通消费者，重复消息重复处理 ---");
        NaiveConsumer naive = new NaiveConsumer(handler);
        Message smsMessage = new Message("MSG-1001", "您的包裹已到快递站，请凭取件码取件");
        for (int i = 1; i <= 3; i++) {
            System.out.println("  第 " + i + " 次投递同一条消息（模拟网络重投）：");
            naive.consume(smsMessage);
        }
        System.out.println("  反例结果：同一条消息处理了 " + naive.getHandledCount()
                + " 次 -> 相当于同一包裹发了 3 遍货，业务错乱");

        // 3. 变体二（正确做法）：幂等消费者——同 id 消息投递 3 次，只处理 1 次
        //    演示特征：消费端靠消息 id 幂等去重（已处理 id 登记簿），重复到达直接跳过
        System.out.println("\n--- 变体二（正确做法）：幂等消费者，靠消息 id 去重 ---");
        IdempotentConsumer idempotent = new IdempotentConsumer(handler);
        for (int i = 1; i <= 3; i++) {
            System.out.println("  第 " + i + " 次投递同一条消息（模拟网络重投）：");
            idempotent.consume(smsMessage);
        }
        System.out.println("  正确结果：同一条消息只处理了 " + idempotent.getHandledCount() + " 次，重复的 2 次被跳过");

        // 4. 不同 id 的消息正常处理：幂等不误伤新消息
        //    演示特征：去重只认消息 id，新 id 的消息照常处理——"同一消息只办一次，不同消息各办各的"
        System.out.println("\n--- 不同 id 的消息正常处理（幂等不误伤新消息） ---");
        idempotent.consume(new Message("MSG-1002", "您的包裹已到快递站，请凭取件码取件"));

        // 5. 变体三（并发场景）：3 个线程同时投递同一条消息，全局仍只处理 1 次
        //    演示特征：登记簿的 add 是"检查 + 登记"一步完成的原子操作（不可再分割的动作），
        //    3 个线程同时抢着登记，只有一个抢到"首次"，其余 2 个判定为重复跳过
        System.out.println("\n--- 变体三（并发场景）：3 个线程同时投递同一消息 ---");
        final IdempotentConsumer concurrentConsumer = new IdempotentConsumer(handler);
        final Message concurrentMessage = new Message("MSG-2001", "您的包裹已到快递站，请凭取件码取件");
        // 线程池统一管理 3 个投递线程，结束时必须 shutdown，否则程序不会退出
        ExecutorService pool = Executors.newFixedThreadPool(3);
        // 起跑门闩（让 3 个线程同时起跑，模拟消息并发到达）+ 完成门闩（等 3 个线程都跑完）
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch doneGate = new CountDownLatch(3);
        for (int i = 0; i < 3; i++) {
            pool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        startGate.await();            // 等发令枪，3 个线程一起冲
                        concurrentConsumer.consume(concurrentMessage);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneGate.countDown();         // 无论成败都报告"我跑完了"
                    }
                }
            });
        }
        startGate.countDown();                        // 发令：3 个线程同时投递同一条消息
        pool.shutdown();                              // 温和停机：不再接新任务，把手上的活干完
        pool.awaitTermination(10, TimeUnit.SECONDS);  // 最多等 10 秒，保证演示确定性收尾
        System.out.println("  并发结果：3 个线程同时投递，实际只处理了 " + concurrentConsumer.getHandledCount()
                + " 次——原子登记保证并发下也幂等");

        // 6. 对照讲解：生产上的幂等做法
        //    演示特征：本演示登记集合常驻内存（简化版）；生产上常用"幂等表 + 定期清理"
        //    或消费端手动 ack（确认收到）配合去重，防止消息堆积
        System.out.println("\n--- 对照讲解：生产上的幂等做法 ---");
        System.out.println("  RabbitMQ 手动 ack + 幂等表：业务处理成功后才 ack（确认），同时把消息 id 记入幂等表；");
        System.out.println("                              网络重投时凭幂等表去重，定期清理过期记录");
        System.out.println("  支付回调幂等：支付平台可能重复推送同一笔回调，商家凭支付单号去重，只入账一次");
        System.out.println("  本演示的 ConcurrentHashMap.newKeySet 即幂等表的简化版：先登记后办事，原子且并发安全");

        System.out.println("\n==================================================");
    }
}
