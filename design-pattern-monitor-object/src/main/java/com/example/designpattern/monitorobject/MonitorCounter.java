package com.example.designpattern.monitorobject;

/**
 * 【管程模式】(Monitor Object，并发模式)——管程对象（MonitorCounter）：银行账户
 * 职责：把共享变量 balance 私有化，所有访问它的方法全部 synchronized，
 *      方法内部用 while + wait 实现条件等待、用 notifyAll 实现唤醒——
 *      同一时刻只有一个线程能进"隔间"办业务，条件不满足的线程回等候室睡觉。
 * 角色：管程（Monitor）——模式的核心：一把"自带排队系统"的锁。
 *      Java 里每个对象天生就是一个管程（白话：每个对象自带一个等候室 + 叫号系统）：
 *      synchronized 方法就是"进隔间要锁门"，wait 就是"条件不够先到等候室睡觉"，
 *      notifyAll 就是"广播叫醒等候室所有人重新检查条件"。
 * 类结构：私有字段 balance（余额，受保护数据）、visitCount（进隔间次数统计）；
 *      所有公共方法 synchronized；条件等待用 while 循环检查而非 if
 *      （被唤醒后必须重新确认条件，防止条件又被别的线程抢先破坏）；
 *      每次修改条件后 notifyAll 唤醒所有等待线程。
 * 设计思路：互斥（白话：同一时刻只许一个人进隔间）与条件同步（白话：钱不够就先等着）
 *      分开处理——互斥靠 synchronized，条件同步靠 wait/notifyAll。
 *      wait 会释放锁（这是关键！）：线程若带着锁睡着，别人永远进不来；
 *      只有释放锁去睡觉，别的线程才能进来办事、改条件、再叫醒它。
 *      本类还故意让 increment 在锁内 sleep 300ms，把"持锁期间别人进不来"演出来。
 * 适用场景：任何"共享状态 + 条件约束"的并发场景。JDK 中每个对象头的 monitor 记录、
 *      synchronized 关键字、ReentrantLock + Condition 都是管程思想；
 *      Spring 单例 bean 的可变状态，同样依赖底层管程保证线程安全。
 * 通俗理解：银行柜台隔间——同一时刻只允许一个人进隔间办业务（互斥），
 *      其余人在外面叫号排队；要取 1000 元但账户只有 200 时，先回等候室睡觉（wait），
 *      等有人来存钱（notifyAll）再醒来重新排队检查"钱够不够"（while 重新判断）。
 */
public class MonitorCounter {

    /** 共享余额（元）：管程保护的私有数据，外部只能通过 synchronized 方法访问 */
    private int balance;

    /** 进隔间次数统计：把"互斥"量化成数字，演示总结时用 */
    private int visitCount;

    /**
     * 创建初始余额为 0 的管程账户
     */
    public MonitorCounter() {
        this.balance = 0;
        this.visitCount = 0;
    }

    /**
     * 存款（increment）：进入管程，余额增加 amount，然后广播唤醒所有等待线程
     * 方法整体 synchronized：同一时刻只有一个线程能执行本方法体（互斥）。
     * 方法内故意 sleep 300ms 模拟"办业务耗时"——持有锁睡觉，别的线程只能在门外等，
     * 输出中会看到严格"一个出来另一个才进去"的先后顺序。
     *
     * @param amount 存入金额（元）
     * @throws InterruptedException 办业务期间线程被中断
     */
    public synchronized void increment(int amount) throws InterruptedException {
        visitCount++;
        System.out.println("    [柜台] " + Thread.currentThread().getName()
                + " 进入柜台隔间，准备存入 " + amount + " 元（当前余额 " + balance + "）");
        Thread.sleep(300); // 模拟办业务耗时：持锁睡觉，其他线程只能门外排队（演示互斥）
        balance += amount; // 修改条件变量
        System.out.println("    [柜台] " + Thread.currentThread().getName()
                + " 存款成功，当前余额 " + balance + "，离开隔间");
        notifyAll(); // 余额变了：广播叫醒等候室里所有等"余额够用"的线程重新检查条件
    }

    /**
     * 取款（decrement）：进入管程，余额不足则 wait 进等候室睡觉，够钱才取出
     * 条件等待必须用 while 而不是 if：被 notifyAll 唤醒后要重新检查余额，
     * 因为醒来时钱可能又被别的线程抢先取走了。
     *
     * @param amount 取出金额（元）
     * @throws InterruptedException 等待期间线程被中断
     */
    public synchronized void decrement(int amount) throws InterruptedException {
        visitCount++;
        System.out.println("    [柜台] " + Thread.currentThread().getName()
                + " 进入柜台隔间，想取 " + amount + " 元（当前余额 " + balance + "）");
        while (balance < amount) { // while 循环检查守护条件：钱不够就一直等
            System.out.println("    [柜台] 余额不足！" + Thread.currentThread().getName()
                    + " 释放锁，回到等候室睡觉等待（wait）...");
            wait(); // 释放锁并睡觉；被存款线程 notifyAll 叫醒后，回到 while 重新检查余额
        }
        balance -= amount;
        System.out.println("    [柜台] " + Thread.currentThread().getName()
                + " 取款成功，当前余额 " + balance + "，离开隔间");
        notifyAll(); // 余额变了：广播唤醒其他等待线程（比如也在等钱的取款线程）
    }

    /**
     * 等待余额至少达到 target（waitUntilAtLeast）：条件不满足就 wait 暂挂
     * 演示纯"条件等待"：线程进入管程只看条件，不做任何修改操作。
     *
     * @param target 期望的最低余额（元）
     * @return 条件满足时的当前余额（元）
     * @throws InterruptedException 等待期间线程被中断
     */
    public synchronized int waitUntilAtLeast(int target) throws InterruptedException {
        visitCount++;
        System.out.println("    [柜台] " + Thread.currentThread().getName()
                + " 进入柜台隔间，等待余额达到 " + target + " 元（当前余额 " + balance + "）");
        while (balance < target) { // 守护条件：余额 >= target
            System.out.println("    [柜台] 条件不满足，" + Thread.currentThread().getName()
                    + " 释放锁，回到等候室睡觉等待（wait）...");
            wait(); // 释放锁并等待，直到某个线程修改余额后 notifyAll
        }
        System.out.println("    [柜台] 条件满足！" + Thread.currentThread().getName()
                + " 看到余额 " + balance + " >= " + target + "，离开隔间");
        return balance;
    }

    /**
     * 查询当前余额（只读操作同样 synchronized：防止读到修改了一半的脏数据）
     *
     * @return 当前余额（元）
     */
    public synchronized int getBalance() {
        return balance;
    }

    /**
     * 查询累计进入隔间次数：把"互斥"量化成数字
     *
     * @return 累计进隔间办理业务的次数
     */
    public synchronized int getVisitCount() {
        return visitCount;
    }
}
