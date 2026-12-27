package com.example.designpattern.monitorobject;

/**
 * 【管程模式】(Monitor Object，并发模式)——显式锁版取款线程（LockConsumerTask）：向 LockConditionCounter 取钱
 * 职责：想取 400 元，但账户余额为 0 → 进入 await 等候室睡觉；
 *      被 signalAll 叫醒后 while 重新检查，钱够了才取走。
 * 角色：状态使用方（Consumer）——显式锁管程变体的取款方，与 ConsumerTask 同角色、不同管程实现。
 * 类结构：实现 Runnable，持有 LockConditionCounter 引用与目标取款金额；run() 调用一次 decrement()。
 * 设计思路：调用方代码与 synchronized 版几乎一模一样——这就是"两种管程实现、
 *      同一套调用方式"的对比价值：换锁实现时，业务线程无需感知。
 * 适用场景：教学对比：证明 ReentrantLock + Condition 与 synchronized + wait/notify 语义等价。
 * 通俗理解：同一个取钱顾客，这次去的是装电子门禁的那家银行——流程完全一样，
 *      只是门锁的牌子不同。
 */
public class LockConsumerTask implements Runnable {

    /** 目标取款金额（元）：初始余额为 0，必然触发"余额不足 → 等待" */
    private static final int AMOUNT = 400;

    /** 显式锁管程账户：取款从这个账户扣 */
    private final LockConditionCounter counter;

    /**
     * 构造显式锁版取款线程
     *
     * @param counter 目标显式锁管程账户
     */
    public LockConsumerTask(LockConditionCounter counter) {
        this.counter = counter;
    }

    /**
     * 线程执行体：进入显式锁管程取款；钱不够就 await 睡觉，够了才取走
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            counter.decrement(AMOUNT); // 余额不足就 await，被 signalAll 唤醒后 while 重新检查
            System.out.println(name + " 取款任务完成");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
