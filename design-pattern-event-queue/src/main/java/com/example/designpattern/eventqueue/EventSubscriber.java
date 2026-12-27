package com.example.designpattern.eventqueue;

/**
 * 【事件队列模式】(Event Queue，并发模式)——事件订阅者（EventSubscriber）：按序处理事件的一方
 * 职责：循环从事件队列取出事件、按类型处理（打印对应动作）；收到停止事件后退出循环，
 *       线程正常结束——处理时机与产生时机完全解耦。
 * 角色：订阅者（Subscriber）——模式中的"事件处理方"，对应游戏引擎里的渲染系统、音效系统等。
 * 类结构：实现 Runnable，持有名字与队列；run() 无限循环 dequeue()，
 *         按事件类型 switch 分发处理，STOP 分支退出。
 * 设计思路：订阅者按"取出顺序"处理事件——先发生的先处理，保证游戏逻辑因果不乱
 *         （先开枪后爆炸，绝不能先响爆炸）；各类型处理耗时不同（爆炸 200ms 最慢），
 *         队列在中间削峰填谷（白话：事件来得猛，用队列暂存、按处理能力慢慢消化）。
 * 适用场景：游戏事件总线的处理方、消息消费者的业务处理、GUI 事件处理循环等。
 * 通俗理解：报社的编辑——从信箱（队列）里按顺序取战报（事件），
 *         射击战报交给军事版、爆炸战报交给社会版（按类型处理）；
 *         看到"停刊通知"（停止事件）就收拾下班。
 */
public class EventSubscriber implements Runnable {

    /** 处理爆炸事件的耗时（毫秒）：模拟爆炸粒子特效的计算量 */
    private static final long EXPLODE_MILLIS = 200L;

    /** 订阅者名字：打印输出用 */
    private final String name;

    /** 要消费的事件队列 */
    private final EventQueue queue;

    /**
     * 构造事件订阅者
     *
     * @param name  订阅者名字（用于输出）
     * @param queue 要消费的事件队列
     */
    public EventSubscriber(String name, EventQueue queue) {
        this.name = name;
        this.queue = queue;
    }

    /**
     * 线程执行体：循环取事件、按类型处理；收到停止事件后退出
     */
    @Override
    public void run() {
        try {
            while (true) {
                GameEvent event = queue.dequeue(); // 队列空 → 订阅者在此休眠等待
                switch (event.getType()) { // 演示特征：按事件类型分发——每种事件各走各的处理
                    case SHOOT:
                        System.out.println("    [" + name + "] 处理射击事件：" + event.getData()
                                + "，播放枪声");
                        break;
                    case EXPLODE:
                        System.out.println("    [" + name + "] 处理爆炸事件：" + event.getData()
                                + "，计算粒子特效...");
                        Thread.sleep(EXPLODE_MILLIS); // 模拟特效计算耗时：队列在此刻吸收积压
                        System.out.println("    [" + name + "] 爆炸特效渲染完成");
                        break;
                    case SCORE:
                        System.out.println("    [" + name + "] 处理得分事件：" + event.getData()
                                + "，刷新积分榜");
                        break;
                    case STOP: // 停止事件：优雅停机
                        System.out.println("    [" + name + "] 收到停止事件，订阅者退出");
                        return;
                    default:
                        System.out.println("    [" + name + "] 未知事件类型，忽略");
                        break;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
