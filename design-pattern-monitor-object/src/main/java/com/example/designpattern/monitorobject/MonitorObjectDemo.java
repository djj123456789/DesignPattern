package com.example.designpattern.monitorobject;

/**
 * 【管程模式】(Monitor Object，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 MonitorCounter（管程对象——互斥 + 条件等待）、ConsumerTask（取款者）、WaitTask（条件等待者）、ProducerTask（存款者）、LockConditionCounter（Lock 版管程——变体 2）等模式角色组装起来跑一遍
 * 类结构：MonitorObjectDemo 扮演编排者：创建管程账户（初始余额 0），
 *      先让 1 个取款线程（取 400）和 1 个等待条件线程（等 600）上岗——
 *      两者必然因条件不满足而 wait 暂挂；再让 3 个存款线程错峰上岗
 *      各存一笔（300、200、500），观察"存一笔 → notifyAll 广播 →
 *      等待线程醒来重新检查"的完整协作；最后用 LockConditionCounter（显式锁变体）
 *      复演同一场戏，对比两种写法。
 * 设计思路：初始余额 0 是刻意设计——取款 400 与等 600 的条件都不可能立即满足，
 *      保证"条件等待"必然发生；三位存款顾客按 300ms 间隔错峰启动，
 *      保证存款顺序 300 → 200 → 500 确定可读。剧情安排：第一笔 300 到账后
 *      两个等待者醒来发现条件仍不满足、继续睡（while 重查的意义）；
 *      第二笔 200 到账（共 500）后取款者满足条件取走 400（余额 100）；
 *      第三笔 500 到账（共 600）后等余额者满足条件离开——最终余额 600，
 *      所有线程自然结束、程序不卡死。
 * 适用场景：教学演示，直观展示 synchronized 互斥与 wait/notify 条件等待的全过程。
 * 运行方式：java com.example.designpattern.monitorobject.MonitorObjectDemo
 * 通俗理解：看一家银行两个隔间的录像——A 隔间（synchronized 版）：
 *      取钱的顾客先到，一看账户没钱，回等候室睡觉；等余额 600 的顾客也来了，
 *      同样睡下；三位存款顾客先后进隔间存钱，每存一笔都广播叫醒等候室；
 *      取钱顾客被叫醒两次，第一次醒来发现还是不够，继续睡（while 的功劳），
 *      第二次才取到钱。B 隔间（Lock 版）用电子门禁复演同一场戏。
 */
public class MonitorObjectDemo {

    /**
     * 程序入口：五步演示管程的互斥、条件等待、唤醒重查，以及两种管程写法对比
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 管程模式(Monitor Object)演示 ==========");
        System.out.println("管程 = 互斥(synchronized 锁门) + 条件同步(wait 睡觉 + notifyAll 叫醒)\n");

        // ---- 第一步：创建管程账户，两个"条件等待"线程先上岗 ----
        // 演示特征：账户余额为 0，取款 400 与等 600 的条件必然不满足 →
        //          两个线程一进管程就释放锁、回等候室 wait 睡觉（条件等待，不烧 CPU）
        System.out.println("【第一步】取款线程(要取 400)与等待条件线程(要等 600)先上岗，余额为 0 条件必然不满足");
        MonitorCounter counter = new MonitorCounter();
        Thread consumer = new Thread(new ConsumerTask(counter), "取款顾客");
        Thread waiter = new Thread(new WaitTask(counter), "等余额顾客");
        consumer.start();
        waiter.start();
        Thread.sleep(500); // 让两个线程先进入 wait 状态，把"条件等待"展示清楚

        // ---- 第二步：三个存款线程错峰上岗，演示互斥与唤醒 ----
        // 演示特征：存款方法整体 synchronized(锁门)，锁内故意 sleep 300ms 持锁，
        //          其他线程只能在门外排队 → 输出里严格"一个出来另一个才进去"(互斥)；
        //          每存一笔就 notifyAll 广播(叫醒)，等待线程醒来用 while 重新检查条件
        System.out.println("\n【第二步】三位存款顾客错峰上岗（各存一笔：300、200、500），演示互斥与唤醒");
        Thread producerA = new Thread(new ProducerTask(counter, 300), "存款顾客A");
        producerA.start();
        Thread.sleep(300); // 错开上岗时间，保证存款顺序 300 → 200 → 500 确定可读
        Thread producerB = new Thread(new ProducerTask(counter, 200), "存款顾客B");
        producerB.start();
        Thread.sleep(300); // 再错开 300ms 让第三位顾客上岗
        Thread producerC = new Thread(new ProducerTask(counter, 500), "存款顾客C");
        producerC.start();

        // ---- 第三步：等待"醒来重新检查"的完整过程 ----
        // 演示特征：第一笔 300 到账后广播，两个等待线程醒来发现条件仍不满足、继续睡
        //          (while 循环重查的意义：醒来 ≠ 条件满足)；
        //          第二笔 200 到账(共 500)后取款顾客满足条件取走 400(余额 100)；
        //          第三笔 500 到账(共 600)后等余额顾客满足条件离开
        producerA.join();
        producerB.join();
        producerC.join();
        consumer.join();
        waiter.join();

        // ---- 第四步：统计收尾 ----
        // 演示特征：全程 5 次进隔间(2 次等待 + 3 次存款)，最终余额 600，
        //          所有线程自然结束 → 程序不卡死，说明等待-唤醒协作闭环
        System.out.println("\n【第四步】全部线程收工：最终余额 " + counter.getBalance()
                + " 元，累计进隔间办理 " + counter.getVisitCount() + " 次");

        // ---- 第五步：变体2 显式锁 + 条件变量(ReentrantLock + Condition)复演同一场戏 ----
        // 演示特征：把 synchronized 换成 lock()/unlock()，把 wait/notifyAll 换成
        //          await()/signalAll()——同一套管程思想、两套写法、语义完全一致
        System.out.println("\n【第五步】变体2：用 ReentrantLock + Condition 手写管程，复演\"余额不足→等待→存款→唤醒\"");
        LockConditionCounter lockCounter = new LockConditionCounter();
        Thread lockConsumer = new Thread(new LockConsumerTask(lockCounter), "取款顾客(Lock版)");
        lockConsumer.start();
        Thread.sleep(500); // 让取款线程先撞上"余额不足"进入 await 等待
        lockCounter.increment(400); // 存款：signalAll 广播叫醒等候室
        lockConsumer.join();

        System.out.println("\n==================================================");
        System.out.println("总结：Java 每个对象的 synchronized 方法 + wait/notify 就是管程的语法糖——");
        System.out.println("每个对象自带一个管程(对象头里的 monitor 记录 + 一个隐式等候室)；");
        System.out.println("ReentrantLock + Condition 是 JDK 提供的显式管程工具(可有多个等候室，控制更精细)。");
    }
}
