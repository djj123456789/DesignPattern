package com.example.designpattern.eventqueue;

/**
 * 【事件队列模式】(Event Queue，并发模式)——事件发布者（EventPublisher）：产生游戏事件的一方
 * 职责：以固定节奏产生一批游戏事件（射击/爆炸/得分循环出现）投入事件队列，
 *       最后投递一个停止事件通知订阅者收工；投递完立即返回，绝不关心事件何时被处理。
 * 角色：发布者（Publisher）——模式中的"事件产生方"，对应游戏引擎里的战斗系统、输入系统等。
 * 类结构：实现 Runnable，持有名字、队列与事件条数；run() 循环产生事件
 *         （每 250ms 一条，模拟游戏运行时），最后投递 STOP 停止事件。
 * 设计思路：发布者只对"产生事件并投递"负责，处理逻辑一概不知——战斗系统发出"爆炸"事件
 *         就走，爆炸怎么渲染是别家的事；这正是游戏引擎"系统间解耦"的标准姿势。
 * 适用场景：游戏战斗/输入/网络系统的事件产生方、埋点上报方、日志产生方等。
 * 通俗理解：战场上的战地记者——隔一会儿发出一封战报（事件），投进信箱（队列）就走；
 *         战报最终由谁处理、什么时候处理，他完全不管。
 */
public class EventPublisher implements Runnable {

    /** 产生事件的间隔（毫秒）：模拟游戏运行节奏 */
    private static final long PUBLISH_MILLIS = 250L;

    /** 事件类型循环顺序：射击 → 爆炸 → 得分 → 射击 ... */
    private static final GameEventType[] TYPE_CYCLE = {
            GameEventType.SHOOT, GameEventType.EXPLODE, GameEventType.SCORE
    };

    /** 与类型循环一一对应的数据内容 */
    private static final String[] DATA_CYCLE = {
            "玩家A 向 BOSS 开了一枪",
            "BOSS 的燃油箱爆炸了",
            "玩家A 获得 100 分"
    };

    /** 发布者名字：打印输出用 */
    private final String name;

    /** 要投递到的事件队列 */
    private final EventQueue queue;

    /** 本发布者要产生的事件条数（不含停止事件） */
    private final int eventCount;

    /**
     * 构造事件发布者
     *
     * @param name       发布者名字（用于输出）
     * @param queue      目标事件队列
     * @param eventCount 产生的事件条数
     */
    public EventPublisher(String name, EventQueue queue, int eventCount) {
        this.name = name;
        this.queue = queue;
        this.eventCount = eventCount;
    }

    /**
     * 线程执行体：以 250ms 间隔产生 eventCount 条事件，最后投递停止事件
     */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= eventCount; i++) {
                Thread.sleep(PUBLISH_MILLIS); // 模拟游戏运行节奏：事件陆续产生
                int idx = (i - 1) % TYPE_CYCLE.length; // 按 射击→爆炸→得分 循环取类型
                queue.enqueue(new GameEvent(TYPE_CYCLE[idx], DATA_CYCLE[idx])); // 投递即返回
            }
            queue.enqueue(new GameEvent(GameEventType.STOP, "战斗结束")); // 停止事件：优雅停机信号
            System.out.println(name + " 已投递停止事件，发布任务结束");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
