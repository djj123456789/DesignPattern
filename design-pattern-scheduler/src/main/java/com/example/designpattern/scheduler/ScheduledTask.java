package com.example.designpattern.scheduler;

/**
 * 【调度器模式】（Scheduler，架构类）——被调度任务契约：凡是能被调度器自动执行的任务，都必须实现 run() 这一个动作
 * <p>
 * 意图：把"执行什么"（任务）与"何时执行"（调度器）彻底分离——任务只管把要干的活
 *      写在 run() 里，完全不知道也不关心自己什么时候被调、隔多久被调一次。
 * 角色：被调度任务契约（Scheduled Task）——调度器模式的执行单元。
 * 类结构：被 HeartbeatTask（心跳任务）、ReportTask（报表任务）实现；
 *         由 Scheduler 按登记的延迟/周期在调度线程中调用 run()。
 * 设计思路：任务只对"做什么"负责，调度只对"何时做"负责——两者靠接口对接、
 *         各自独立变化：加新任务不用改调度器，改调度策略不用改任务。
 * 适用场景：任何"到点要做的事"——Spring 的 @Scheduled 注解方法、
 *         Quartz 的 Job 接口、JDK ScheduledExecutorService 提交的 Runnable/Callable，
 *         都是同一个思想的真实实现（对照讲解）。
 * 通俗理解：本接口就是值班表上的"值班人"——公司把"每天下班备份数据库"写进值班表，
 *         到点自动喊值班人干活；值班人只练好自己的活，不操心上表、排班的事。
 */
public interface ScheduledTask {

    /**
     * 执行任务：把"要干的活"写在这里（由调度器到点自动调用）
     */
    void run();
}
