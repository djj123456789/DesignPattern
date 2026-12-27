package com.example.designpattern.monitorobject;

/**
 * 【管程模式】(Monitor Object，并发模式)——等待条件线程（WaitTask）：只等条件不修改状态的顾客
 * 职责：进入管程后只等待"余额 ≥ 600 元"这个条件成立，期间反复 wait 睡觉，
 *      条件成立后打印当前余额退出，整个过程不修改任何状态。
 * 角色：纯等待者（Waiter）——演示管程中"只读条件、不做修改"的一方。
 * 类结构：实现 Runnable，持有管程引用与目标余额；run() 调用一次 waitUntilAtLeast()。
 * 设计思路：这个角色专门演示 waitUntilAtLeast——管程不仅保护"修改操作"，
 *      也保护"纯等待操作"：只要条件不满足，线程就安静睡觉，把 CPU 让给别人。
 *      与 ConsumerTask（取款）配合，还能展示"醒来 ≠ 条件满足"：
 *      它会被存款广播叫醒多次，但只有余额真正达到 600 才离开。
 * 适用场景：等待库存补足、等待余额达标、等待资源释放等纯等待场景。
 * 通俗理解：在银行大堂等"账户满 600 元就转账"的顾客——不占用柜台，
 *      在等候室睡觉；每次有人存钱被叫醒，都抬头看一次余额够没够，
 *      不够继续睡，够了才去办自己的事。
 */
public class WaitTask implements Runnable {

    /** 目标余额（元）：要等账户余额达到这个数才离开 */
    private static final int TARGET = 600;

    /** 管程账户：等待的就是这个账户的余额 */
    private final MonitorCounter counter;

    /**
     * 构造等待条件线程
     *
     * @param counter 目标管程账户
     */
    public WaitTask(MonitorCounter counter) {
        this.counter = counter;
    }

    /**
     * 线程执行体：进入管程等待余额达标；不满足就 wait，满足才返回
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            int balance = counter.waitUntilAtLeast(TARGET); // 条件不满足就 wait，满足才返回
            System.out.println(name + " 等待条件任务完成（余额 " + balance + "）");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
