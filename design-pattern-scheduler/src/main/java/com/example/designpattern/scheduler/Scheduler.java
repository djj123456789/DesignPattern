package com.example.designpattern.scheduler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/**
 * 【调度器模式】（Scheduler，架构类）——调度器：公司值班表，登记任务后按延迟/周期到点自动执行，支持优雅停机
 * <p>
 * 意图：把"何时执行"与"执行什么"分离——任务类只写干什么，本类专管何时干：
 *      一张调度表登记所有任务，一个后台线程（调度线程）看表办事，到点触发、周而复始。
 * 角色：调度器（Scheduler）——调度器模式的核心角色，也是模式名本身。
 * 类结构：持有调度表 List&lt;SchedulerEntry&gt;、一把锁（lock）与一个调度线程；
 *         schedule() 两种重载分别登记周期任务与一次性延迟任务（变体）；
 *         start() 启动调度线程，shutdown() 优雅停机；被 SchedulerDemo 编排演示。
 * 设计思路：经典"等待-通知"循环——调度线程持锁检查调度表：有到点任务就取出（在锁外执行，
 *         避免任务执行期间卡住停机与登记），没有就 wait(距下次到期的时间) 睡到下一个到点；
 *         全部共享状态（调度表、停机标志、下次到期时刻）都在 lock 上同步，
 *         shutdown() 置停机标志并 notifyAll 唤醒线程，join 等待其自然退出（优雅停机）。
 * 真实框架对照（生产环境请直接用它们，本类仅演示原理）：
 *         JDK ScheduledExecutorService（用 DelayQueue 延迟队列实现到点触发）；
 *         Spring @Scheduled（注解版定时任务，底层同样基于 ScheduledExecutorService）；
 *         Quartz（专业调度框架，支持 Cron 表达式、集群、持久化）。
 * 适用场景：心跳保活、夜间批处理、缓存刷新、延迟重试等一切"到点要做"的活。
 * 通俗理解：本类就是公司的值班表——把"谁、几点、隔多久值一次"登记上表（schedule），
 *         值班表到点自动喊人（start 后自动执行），下班了把表撤了（shutdown）；
 *         没有这张表，每件"到点要做"的事都得派个人专门盯着闹钟。
 */
public class Scheduler {

    /** 调度表：登记的所有任务条目（"谁、几点、隔多久值一次"都记在这里） */
    private final List<SchedulerEntry> entries = new ArrayList<SchedulerEntry>();

    /** 锁：调度表、停机标志等全部共享状态的保护锁（synchronized 同步块的对象） */
    private final Object lock = new Object();

    /** 停机标志：volatile（易变关键字：保证修改对所有线程立即可见），true=运行中，false=已停机 */
    private volatile boolean running = false;

    /** 调度线程：start() 创建，循环看表办事，shutdown() 后自然退出 */
    private Thread workerThread;

    /** 时间格式器：打印"到点执行"时带上可读时刻 */
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss.SSS");

    /**
     * 登记周期任务（变体一）：每隔 periodMs 毫秒自动执行一次，永不停止（直到调度器停机）
     * @param task     被调度的任务
     * @param delayMs  首次执行前的延迟（毫秒，不小于 0；0 表示立即开始）
     * @param periodMs 执行周期（毫秒，必须大于 0）
     */
    public void schedule(ScheduledTask task, long delayMs, long periodMs) {
        if (delayMs < 0) {
            throw new IllegalArgumentException("延迟 delayMs 不能为负数");
        }
        if (periodMs <= 0) {
            throw new IllegalArgumentException("周期任务 periodMs 必须大于 0");
        }
        addEntry(new SchedulerEntry(task, delayMs, periodMs));
    }

    /**
     * 登记一次性延迟任务（变体二）：等 delayMs 毫秒后执行一次，执行完自动从调度表移除
     * @param task    被调度的任务
     * @param delayMs 执行前的延迟（毫秒，不小于 0）
     */
    public void schedule(ScheduledTask task, long delayMs) {
        if (delayMs < 0) {
            throw new IllegalArgumentException("延迟 delayMs 不能为负数");
        }
        addEntry(new SchedulerEntry(task, delayMs, -1L)); // periodMs = -1：一次性任务的标记
    }

    /**
     * 把登记条目加入调度表（内部公共步骤：登记后唤醒调度线程重新计算等待时间）
     * @param entry 要登记的调度条目
     */
    private void addEntry(SchedulerEntry entry) {
        synchronized (lock) {
            entries.add(entry);
            System.out.println("[调度器] 已登记任务：" + entry.task.getClass().getSimpleName()
                    + "（延迟 " + entry.delayMs + " ms，"
                    + (entry.periodMs > 0 ? "周期 " + entry.periodMs + " ms" : "一次性，只执行 1 次") + "）");
            lock.notifyAll(); // 唤醒调度线程：新任务可能比当前等待的任务更早到期，需要重新计算
        }
    }

    /**
     * 启动调度器：创建并启动调度线程（调度线程是守护线程（后台线程：主线程结束就跟着结束，不拖住程序退出），
     * 程序正常依赖 shutdown() 优雅停机，守护只是兜底保险）
     */
    public void start() {
        synchronized (lock) {
            if (running) {
                System.out.println("[调度器] 已在运行中，无需重复启动");
                return;
            }
            running = true;
            workerThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    loop(); // 调度线程的全部工作：循环看表、到点执行
                }
            }, "scheduler-worker");
            workerThread.setDaemon(true);
            workerThread.start();
        }
        System.out.println("[调度器] 已启动：调度线程 " + workerThread.getName() + " 开始看表办事...");
    }

    /**
     * 调度线程主循环：看表 → 到点执行（锁外）→ 睡到下一个到点，周而复始，直到停机
     * <p>
     * 并发要点：调度表、停机标志的读写全部在 lock 上同步；任务执行放在锁外——
     * 这样任务跑得再久也不会卡住 shutdown() 与 schedule()（它们只需等锁，不需要等任务跑完）。
     */
    private void loop() {
        while (true) {
            List<ScheduledTask> dueTasks = new ArrayList<ScheduledTask>();
            synchronized (lock) {
                if (!running) {
                    return; // 停机检查：shutdown() 置 false 并唤醒后，线程到此退出循环
                }
                long now = System.currentTimeMillis();
                long minWait = Long.MAX_VALUE; // 距最近一个未到期任务还有多久
                Iterator<SchedulerEntry> it = entries.iterator();
                while (it.hasNext()) {
                    SchedulerEntry entry = it.next();
                    if (entry.nextRunAt <= now) {
                        // 到点（或过点）了：取出来准备执行
                        dueTasks.add(entry.task);
                        if (entry.periodMs > 0) {
                            entry.nextRunAt = entry.nextRunAt + entry.periodMs; // 周期任务：往后排下一次
                        } else {
                            it.remove(); // 一次性任务：执行一次后从调度表移除
                        }
                    } else {
                        minWait = Math.min(minWait, entry.nextRunAt - now); // 还没到点：记下还有多久
                    }
                }
                if (dueTasks.isEmpty()) {
                    // 没有到点任务：睡到最近一个任务的到期时刻（空表时睡 1 秒兜底，防止忙等空转）
                    long waitMs = (minWait == Long.MAX_VALUE) ? 1000L : minWait;
                    try {
                        lock.wait(waitMs); // wait 会释放锁，shutdown()/schedule() 的 notifyAll 能立刻唤醒它
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt(); // 恢复中断标记后退出（标准处理姿势）
                        return;
                    }
                    continue;
                }
            }
            // 在锁外执行到点任务：此刻不持锁，停机与登记都不会被卡住
            for (ScheduledTask task : dueTasks) {
                System.out.println("  [调度器] 到点执行任务：" + task.getClass().getSimpleName()
                        + "（时刻 " + timeFormat.format(new Date()) + "）");
                task.run(); // 多态调用：调度器只认契约 run()，不关心任务具体干什么
            }
        }
    }

    /**
     * 优雅停机：置停机标志并唤醒调度线程，等它把手头这批到点任务收尾后自然退出
     */
    public void shutdown() {
        synchronized (lock) {
            if (!running) {
                System.out.println("[调度器] 尚未启动或已停机，无需重复停机");
                return;
            }
            running = false;  // 停机标志：调度线程下一轮循环看到它就会退出
            lock.notifyAll(); // 唤醒可能在 wait 睡觉的调度线程，让它立刻醒来看到停机标志
        }
        System.out.println("[调度器] 收到停机指令，等待调度线程优雅退出...");
        try {
            workerThread.join(3000); // 优雅停机：等调度线程自然退出（正在跑的任务会跑完），最多等 3 秒
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt(); // 恢复中断标记（标准处理姿势）
        }
        System.out.println(workerThread.isAlive()
                ? "[调度器] 警告：调度线程 3 秒内未退出（可能有任务长时间阻塞）"
                : "[调度器] 已优雅停机：调度线程已退出，调度表不再触发任何任务");
    }

    /**
     * 查询是否运行中
     * @return true=调度线程运行中，false=未启动或已停机
     */
    public boolean isRunning() {
        return running;
    }
}
