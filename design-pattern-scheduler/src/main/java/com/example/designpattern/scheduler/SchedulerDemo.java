package com.example.designpattern.scheduler;

/**
 * 【调度器模式】（Scheduler，架构类）——演示客户端：周期心跳任务 + 延迟一次性报表任务 + 优雅停机
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Scheduler（调度器）、HeartbeatTask（周期任务）、ReportTask（延迟一次性任务）等模式角色组装起来跑一遍
 * <p>
 * 意图：直观演示"何时执行（调度器管）与执行什么（任务管）分离"——
 *      同一个调度器里，心跳任务每 500ms 自动跑一次（周期），报表任务延迟 700ms 跑一次就撤（一次性），
 *      最后优雅停机，调度线程干净退出、不再触发任何任务。
 * 类结构：SchedulerDemo 扮演编排者：创建 Scheduler，登记 HeartbeatTask（变体一：周期）
 *         与 ReportTask（变体二：延迟一次性），start() 后主线程观察 2100ms，
 *         shutdown() 优雅停机，再观察 600ms 验证停机生效。
 * 设计思路：时间轴刻意安排得可预期——心跳每 500ms 一次（约在 500/1000/1500/2000ms 各跑一次，
 *         共 4 次），报表延迟 700ms 只跑一次（夹在第 1、2 次心跳之间）；
 *         观察 2100ms 后停机，此时离第 5 次心跳（2500ms）还有余量，输出确定性高。
 * 适用场景：教学演示，直观感受"到点自动执行、无需人盯"的调度价值。
 * 运行方式：java com.example.designpattern.scheduler.SchedulerDemo
 * 通俗理解：给公司立一张值班表——心跳值班人每 500ms 巡一次、报表值班人 700ms 后上工一次就撤；
 *         值班表自己看表喊人（到点自动执行），下班把表撤了（优雅停机），谁也不用站旁边盯着。
 */
public class SchedulerDemo {

    /**
     * 程序入口：登记周期任务与一次性延迟任务，启动调度器观察 2100ms，优雅停机后验证不再执行
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程睡眠被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 调度器模式（Scheduler）演示 ==========");
        System.out.println("核心思想：把" + "\"何时执行\"" + "（调度器管）与" + "\"执行什么\"" + "（任务管）分离，到点自动执行，无需人盯\n");

        // ---- 场景一：创建调度器（立一张值班表） ----
        // 演示特征：调度器是"值班表"，只管何时喊人干活，自己不知道任务具体干什么
        System.out.println("【场景一】创建调度器（公司值班表）...");
        Scheduler scheduler = new Scheduler();

        // ---- 场景二：登记周期任务（变体一）——心跳任务，每 500ms 自动执行一次 ----
        // 演示特征：任务类只写了"发心跳"这个动作，"隔多久发一次"完全由登记参数决定——
        //          "何时执行"与"执行什么"分离：HeartbeatTask 里找不到任何关于时间的代码
        System.out.println("\n【场景二】登记周期任务（变体一）：心跳任务，延迟 500ms、周期 500ms（从 500ms 起每 500ms 自动跑一次）...");
        scheduler.schedule(new HeartbeatTask(), 500L, 500L);

        // ---- 场景三：登记延迟一次性任务（变体二）——报表任务，延迟 700ms 只执行一次 ----
        // 演示特征：同一个调度器同时支持周期任务与一次性任务两种形态——差别只在登记参数，
        //          任务类写法完全一样（ReportTask 与 HeartbeatTask 同样只实现 run()）
        System.out.println("\n【场景三】登记延迟一次性任务（变体二）：报表任务，延迟 700ms，只执行 1 次...");
        scheduler.schedule(new ReportTask(), 700L);

        // ---- 场景四：启动调度器——调度线程开始"看表办事" ----
        // 演示特征：start() 创建后台调度线程，之后的一切执行都自动发生，主线程无需再插手
        System.out.println("\n【场景四】启动调度器（值班表开始自动喊人）...");
        scheduler.start();

        // ---- 场景五：主线程观察 2100ms——周期任务与一次性任务自动交替上演 ----
        // 演示特征：无需任何人盯守，到点自动执行——
        //          心跳约在 500/1000/1500/2000ms 各执行一次（共 4 次），报表约在 700ms 执行一次后自动撤下
        System.out.println("\n【场景五】主线程观察 2100ms（预期：心跳 4 次 ≈500/1000/1500/2000ms，报表 1 次 ≈700ms）...");
        Thread.sleep(2100);

        // ---- 场景六：优雅停机——唤醒调度线程并等待它自然退出 ----
        // 演示特征：shutdown() 置停机标志并唤醒线程，join 等待其把手上这批任务收尾后退出——
        //          不是简单粗暴地杀死线程，而是"把手头的活干完再关门"
        System.out.println("\n【场景六】优雅停机（下班撤值班表）...");
        scheduler.shutdown();

        // ---- 场景七：停机后再观察 600ms——验证不再有任何任务执行 ----
        // 演示特征：停机后调度线程已退出，即使再等一个心跳周期（500ms），也不会有新任务被触发
        System.out.println("\n【场景七】停机后再观察 600ms（预期：没有任何任务再执行）...");
        Thread.sleep(600);
        System.out.println("  观察窗口结束，调度器运行状态：" + (scheduler.isRunning() ? "运行中" : "已停机"));

        System.out.println("\n==================================================");
        System.out.println("总结：调度器把" + "\"何时执行\"" + "与" + "\"执行什么\"" + "分离——任务只写 run()，登记参数定节奏；到点自动执行，停机干净利落");
        System.out.println("真实框架对照：JDK ScheduledExecutorService（生产首选，底层 DelayQueue 实现）、");
        System.out.println("              Spring @Scheduled（注解版定时任务）、Quartz（支持 Cron 表达式的专业调度框架）");
    }
}
