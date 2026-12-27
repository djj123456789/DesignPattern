package com.example.designpattern.dirtyflag;

/**
 * 【脏标记模式】(Dirty Flag，并发模式)——自动保存器（AutoSaver）：定时巡逻的保存线程
 * 职责：实现 Runnable，循环"睡眠 interval 毫秒 → 调用 document.save()"共 rounds 次——
 *       像定时器一样按点发起保存请求，是否真正写盘完全由文档的脏标志决定。
 * 角色：保存者（Saver）——模式的另一个配角：它从不判断该不该存，只负责"到点提醒"，
 *       判断逻辑全在 Document.save() 的脏检查里。
 * 类结构：持有文档、巡逻次数、间隔；run() 循环 rounds 次"睡 → 存"，每次打印第几轮检查。
 * 设计思路：保存线程与编辑线程并发运行，二者只通过 Document 的 synchronized 方法
 *         接触共享状态——并发正确性由文档内部的锁保证，保存器自身不用加任何锁；
 *         这正是"把并发问题关进最小范围"的典型做法。
 * 适用场景：办公软件的自动保存定时器、缓存定时刷新任务、定时落盘线程等。
 * 通俗理解：Word 的自动保存时钟——每隔 10 分钟响一次，响铃就去看一眼小圆点：
 *         亮着就保存（顺手熄灭小圆点），没亮就接着等下一个 10 分钟。
 */
public class AutoSaver implements Runnable {

    /** 巡逻间隔（毫秒）：模拟自动保存的周期 */
    private final long intervalMillis;

    /** 巡逻次数：跑够这些轮就收工，保证演示输出长度稳定 */
    private final int rounds;

    /** 要巡逻保存的文档 */
    private final Document document;

    /**
     * 构造自动保存器
     *
     * @param document       要保存的文档
     * @param rounds         巡逻次数
     * @param intervalMillis 两次巡逻的间隔（毫秒）
     */
    public AutoSaver(Document document, int rounds, long intervalMillis) {
        this.document = document;
        this.rounds = rounds;
        this.intervalMillis = intervalMillis;
    }

    /**
     * 线程执行体：按固定间隔巡逻 rounds 次，每次都调用 document.save()
     * 说明：每次 save 由文档自己判断"该不该存"，保存器不越权。
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            for (int i = 1; i <= rounds; i++) {
                Thread.sleep(intervalMillis); // 按点巡逻：模拟自动保存周期
                System.out.println("[" + name + "] 第 " + i + " 轮例行检查");
                document.save(); // 演示特征：到点就发起保存请求——存不存，由脏标志说了算
            }
            System.out.println("[" + name + "] " + rounds + " 轮巡逻完毕，自动保存器收工");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
