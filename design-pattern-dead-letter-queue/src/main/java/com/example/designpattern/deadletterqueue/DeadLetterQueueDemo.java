package com.example.designpattern.deadletterqueue;

import java.util.ArrayList;
import java.util.List;

/**
 * 【死信队列模式】(Dead Letter Queue，EIP 企业集成模式)——演示客户端：邮政死信处全流程
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Message（消息）、MessageProcessor（处理器）、DeadLetterQueue（死信队列）、MessageBroker（中转站）、NaiveBrokerWithoutDlq（无死信中转站反例）等模式角色组装起来跑一遍
 * 类结构：DeadLetterQueueDemo 扮演编排者：创建处理器、死信队列、中转站，依次演示
 *         正常投递、坏消息进死信、正常流不受影响、人工查看修复重投，
 *         最后用无死信队列的中转站做变体对比。
 * 设计思路：演示按"正常 → 失败隔离 → 不堵正常流 → 人工介入修复 → 反例对比"组织，
 *         每一步都印证"失败消息隔离到死信队列，不影响正常流，支持人工介入"的核心思想。
 * 适用场景：教学演示，直观感受死信队列在消息可靠性中的兜底价值。
 * 运行方式：java com.example.designpattern.deadletterqueue.DeadLetterQueueDemo
 * 通俗理解：先看有死信处的邮局——投不出去的信进死信处、正常信照常投、工作人员定期
 *         去死信处补救；再对比没有死信处的老式邮局——一封死信卡停整条投递线。
 */
public class DeadLetterQueueDemo {

    /**
     * 程序入口：演示 正常消息处理成功 → 坏消息处理失败进死信队列 → 人工查看死信并修复重投
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 死信队列模式（Dead Letter Queue）演示 ==========");
        System.out.println("场景：邮政死信处——投递失败的信(死信)集中收容, 专人人工处理, 不堵住正常投递\n");

        // 1. 搭建：处理器 + 死信队列 + 中转站
        //    演示特征：中转站同时持有"干活的人"与"失败收容处"，正常/失败两条路从它这里分开
        MessageProcessor processor = new MessageProcessor();
        DeadLetterQueue deadLetterQueue = new DeadLetterQueue();
        MessageBroker broker = new MessageBroker(processor, deadLetterQueue);
        System.out.println("【第一幕】中转站开张：处理器 + 死信队列 + 正常队列就位\n");

        // 2. 正常消息：投递成功进正常队列
        System.out.println("【第二幕】正常信件投递...");
        broker.send(new Message("给张三的信(内容正常)"));

        // 3. 坏消息：内容含"错误" → 处理失败 → 自动转投死信队列
        //    演示特征：失败被中转站捕获并转投死信，异常不向上冒泡——失败消息被隔离到死信队列
        System.out.println("\n【第三幕】坏信件投递（内容含【错误】, 处理器抛异常）...");
        broker.send(new Message("给李四的信(地址错误)"));

        // 4. 坏消息之后再投一封正常信：正常流完全不受影响
        //    演示特征：死信被隔离后，正常投递照常进行——"不堵住正常投递"的关键演示
        System.out.println("\n【第四幕】死信之后继续投递正常信件（正常流不受影响）...");
        broker.send(new Message("给王五的信(内容正常)"));

        // 5. 人工介入：查看死信队列 → 取出坏信 → 修复内容 → 重投
        //    演示特征：死信队列让"失败"可见可查（运维视角），修复后重投走回正常流程
        System.out.println("\n【第五幕】人工查看死信处, 修复坏信后重投...");
        List<Message> deadLetters = deadLetterQueue.viewDeadLetters();
        System.out.println("    [人工] 死信处现有 " + deadLetters.size() + " 封死信:");
        for (Message dead : deadLetters) {
            System.out.println("    [人工]   死信: " + dead);
        }
        Message dead = deadLetterQueue.takeDeadLetter(0); // 取出死信
        // 人工修复：把坏信里的"地址错误"改成"已修复地址"，内容不再触发失败规则
        Message repaired = new Message(dead.getContent().replace("地址错误", "已修复地址"), dead.getRetryCount());
        broker.recover(repaired);

        // 6. 变体对比：无死信队列的中转站批量处理 [正常, 坏, 正常]
        //    演示特征：一条坏消息的异常打断整批，排在后面的正常消息被连累——没有死信队列就没有失败隔离
        System.out.println("\n【第六幕】变体对比：没有死信处的中转站批量处理 3 封信 [正常, 坏, 正常]...");
        NaiveBrokerWithoutDlq naiveBroker = new NaiveBrokerWithoutDlq(processor);
        List<Message> batch = new ArrayList<Message>();
        batch.add(new Message("第1封(正常)"));
        batch.add(new Message("第2封(地址错误)"));
        batch.add(new Message("第3封(正常)"));
        try {
            naiveBroker.processBatch(batch);
        } catch (RuntimeException e) {
            System.out.println("    [无死信中转] 批次被第 2 封坏信打断: " + e.getMessage());
            System.out.println("    [无死信中转] 后果: 第 3 封正常信被连累、没人投递; 坏信本身也丢了(没有死信处可查)");
        }
        System.out.println("    [对比] 有死信队列时: 第 3 封信照常送达、坏信进死信处可查可修");

        System.out.println("\n==================================================");
        System.out.println("总结：失败消息隔离到死信队列, 不影响正常流, 支持人工介入补救");
    }
}
