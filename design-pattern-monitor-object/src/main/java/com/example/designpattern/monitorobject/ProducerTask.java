package com.example.designpattern.monitorobject;

/**
 * 【管程模式】(Monitor Object，并发模式)——存款线程（ProducerTask）：往管程账户存钱的顾客
 * 职责：向管程账户存入一笔钱，存款成功触发 notifyAll，
 *      把等候室里等钱的取款线程全部叫醒。
 * 角色：状态修改者（Producer）——通过管程的 synchronized 方法修改共享状态的一方。
 * 类结构：实现 Runnable，持有管程引用与存款金额；run() 睡 200ms 模拟路程后调用一次 increment()。
 * 设计思路：存款线程完全不用知道谁在等钱、等多少钱——它只负责改余额并广播。
 *      这正是管程的妙处：条件判断（钱够不够）由取款线程自己负责，
 *      修改者只负责"改完喊一嗓子"（notifyAll）。
 *      本模块每位存款顾客只存一笔，多笔存款的先后顺序由主线程错峰启动保证，
 *      从而让演示输出确定可读。
 * 适用场景：账户入账、库存入库、信号量释放等任何"改善条件"的一方。
 * 通俗理解：来存款的顾客——进隔间存钱，存完出门顺带喊一嗓子
 *      "余额变了，等钱的人醒醒"（notifyAll）；至于谁醒、钱够不够，他不用管。
 */
public class ProducerTask implements Runnable {

    /** 存款前的准备时间（毫秒）：模拟从家到银行的路程 */
    private static final long GAP_MILLIS = 200L;

    /** 管程账户：存款进这个账户 */
    private final MonitorCounter counter;

    /** 本顾客要存的金额（元） */
    private final int amount;

    /**
     * 构造存款线程
     *
     * @param counter 目标管程账户
     * @param amount  存款金额（元）
     */
    public ProducerTask(MonitorCounter counter, int amount) {
        this.counter = counter;
        this.amount = amount;
    }

    /**
     * 线程执行体：到银行 → 进入管程存一笔钱 → 存完自动广播唤醒等待线程
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            Thread.sleep(GAP_MILLIS); // 模拟路上的时间
            counter.increment(amount); // 进入管程存款：改余额 + notifyAll 广播
            System.out.println(name + " 存款任务完成");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
