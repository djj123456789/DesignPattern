package com.example.designpattern.eventqueue;

/**
 * 【事件队列模式】(Event Queue，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 EventQueue（事件队列——事件按序排队的缓冲）、EventPublisher（发布者——投递即走）、EventSubscriber（订阅者——按序取出处理）、GameEvent（事件——带类型的消息）等模式角色组装起来跑一遍
 * 类结构：EventQueueDemo 扮演编排者：第一幕用"同步直调"演没有队列时的紧耦合与阻塞，
 *         第二幕用事件队列（发布者 + 订阅者）演解耦与按序分发——两幕对照说明
 *         "为什么要加一个队列"。
 * 设计思路：第一幕是反面教材——事件产生与处理在同一个调用栈里同步完成，
 *         产生方被处理方拖住（处理多慢、产生就等多慢）；第二幕是模式正解——
 *         产生只管投递、处理只管消化，队列在中间缓冲，双方节奏互不影响。
 * 适用场景：教学演示，直观感受事件队列的解耦与"削峰填谷"效果。
 * 运行方式：java com.example.designpattern.eventqueue.EventQueueDemo
 * 通俗理解：先看一家没有信箱的报社——记者写完战报必须当面念给编辑听，念多久他就等多久；
 *         再看有信箱的报社——记者投进信箱就走，编辑按投递顺序一封封拆看。
 */
public class EventQueueDemo {

    /**
     * 程序入口：第一幕演示没有队列的同步直调，第二幕演示事件队列解耦与按序消费
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 事件队列模式(Event Queue)演示 ==========");
        System.out.println("核心：事件先进队列、由订阅者按序取出处理，产生与处理时机解耦、削峰填谷\n");

        // ---- 第一幕：没有队列的"同步直调"（反面教材） ----
        System.out.println("【第一幕】没有队列的同步直调：产生与处理紧耦合");
        System.out.println("（处理爆炸事件要 200ms，产生方被迫一起等——产生节奏被处理速度拖死）");
        long start1 = System.currentTimeMillis();
        for (int i = 1; i <= 3; i++) {
            GameEvent event = new GameEvent(
                    i == 2 ? GameEventType.EXPLODE : GameEventType.SHOOT,
                    "直调事件#" + i);
            handleDirect(event); // 演示特征：产生方直接调处理逻辑，处理不结束它回不去
        }
        System.out.println(">>> 3 条事件同步直调共耗时 " + (System.currentTimeMillis() - start1)
                + " 毫秒（处理方慢，产生方就慢）");

        // ---- 第二幕：事件队列解耦 ----
        System.out.println("\n【第二幕】事件队列：发布者投递即走，订阅者按序消费");
        EventQueue queue = new EventQueue();
        // 演示特征：发布者与订阅者互不认识，唯一的交集是事件队列
        Thread subscriberThread = new Thread(
                new EventSubscriber("订阅者-渲染系统", queue), "EventSubscriber");
        subscriberThread.start(); // 订阅者先上岗：对着空队列阻塞等待
        Thread.sleep(500); // 留出时间让订阅者进入等待状态，把"解耦"演出来
        // 发布者后上岗：按 250ms 节奏产生 6 条事件 + 最后 1 条停止事件
        Thread publisherThread = new Thread(
                new EventPublisher("发布者-战斗系统", queue, 6), "EventPublisher");
        publisherThread.start(); // 演示特征：发布者投递一条立即返回，绝不等处理完成

        // 演示特征：事件按投递顺序被消费——先开枪、后爆炸、再得分，因果不乱；
        // 订阅者收到停止事件后自然退出，两个线程 join 收尾，程序干净退出
        publisherThread.join();
        subscriberThread.join();

        System.out.println("\n==================================================");
        System.out.println("演示结束：事件产生与处理时机解耦——发布者投完即走，订阅者按序消化");
        System.out.println("对比：与生产者消费者模式同用阻塞队列，但事件队列强调事件的排队与按序分发语义；");
        System.out.println("      游戏引擎消息循环、消息中间件(Kafka/RabbitMQ) 都是它的放大版。");
    }

    /**
     * 没有队列时的"同步直调"处理逻辑（第一幕专用）：当前线程直接处理事件
     * 说明：爆炸事件模拟 200ms 特效计算——正是这段耗时把产生方也拖住了。
     *
     * @param event 要直接处理的事件
     * @throws InterruptedException 模拟处理耗时时被中断
     */
    private static void handleDirect(GameEvent event) throws InterruptedException {
        System.out.println("    [直调] 开始处理 " + event);
        if (event.getType() == GameEventType.EXPLODE) {
            Thread.sleep(200); // 模拟爆炸特效计算：产生方被迫一起等
        }
        System.out.println("    [直调] 处理完成 " + event);
    }
}
