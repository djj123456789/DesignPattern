package com.example.designpattern.monitorobject;

/**
 * 【管程模式】(Monitor Object，并发模式)——取款线程（ConsumerTask）：从管程账户取钱的顾客
 * 职责：想取 400 元，但初始余额为 0 → 第一次进入管程就因条件不满足而 wait 暂挂；
 *      被存款线程 notifyAll 叫醒后 while 重新检查，钱够了才取走。
 * 角色：状态使用方（Consumer）——通过管程的 synchronized 方法读取并消费共享状态的一方。
 * 类结构：实现 Runnable，持有管程引用与目标取款金额；run() 调用一次 decrement()。
 * 设计思路：取款线程把"钱够不够"的检查全部交给管程的 while + wait——
 *      线程自己不用写任何轮询（白话：反复敲门看条件成没成）代码，条件不满足就安心睡觉，
 *      这比"每隔 100ms 查一次余额"的忙等（白话：白烧 CPU 的等待）省得多。
 * 适用场景：账户扣款、库存出库、信号量获取等任何"条件不足先等着"的一方。
 * 通俗理解：取大额钱的顾客——进隔间一看钱不够，不吵不闹，回等候室睡觉；
 *      每次被叫醒都重新确认"钱够了吗"（while 判断），够了才取钱走人。
 */
public class ConsumerTask implements Runnable {

    /** 目标取款金额（元）：初始余额为 0，必然触发"余额不足 → 等待" */
    private static final int AMOUNT = 400;

    /** 管程账户：取款从这个账户扣 */
    private final MonitorCounter counter;

    /**
     * 构造取款线程
     *
     * @param counter 目标管程账户
     */
    public ConsumerTask(MonitorCounter counter) {
        this.counter = counter;
    }

    /**
     * 线程执行体：进入管程取款；钱不够就 wait 睡觉，够了才取走
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            counter.decrement(AMOUNT); // 进入管程：余额不足就 wait，被唤醒后 while 重新检查
            System.out.println(name + " 取款任务完成");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
