package com.example.designpattern.scheduler;

/**
 * 【调度器模式】（Scheduler，架构类）——调度登记条目：调度表里的一行（任务 + 延迟 + 周期 + 下次执行时刻）
 * <p>
 * 意图：把一次调度登记所需的信息打包成一行"值班表记录"——
 *      干什么（task）、等多久开干（delayMs）、干完隔多久再干（periodMs）、下次何时干（nextRunAt）。
 * 角色：调度登记条目（Schedule Entry）——调度器的内部数据单元（非模式核心角色，仅为支撑实现）。
 * 类结构：包级私有类（只给 Scheduler 用），字段 final 表示登记后不可改；
 *         nextRunAt 由 Scheduler 在执行后更新（周期任务往后排下一次）。
 * 设计思路：用一行的结构把"延迟任务"与"周期任务"统一表达——
 *         periodMs &gt; 0 表示周期任务（反复执行），periodMs = -1 表示一次性任务（执行一次即移除）；
 *         nextRunAt 记录下次到期时刻，调度线程每到点就比对它决定是否触发。
 * 适用场景：调度器内部实现；真实框架对照：Quartz 的 Trigger 对象、JDK ScheduledThreadPoolExecutor
 *         内部用 DelayQueue 里的延迟节点（记录任务 + 下次执行时刻）。
 * 通俗理解：本类就是值班表上的"一行"——某值班人（task）、几点第一次值班（delay）、
 *         隔几天值一次（period）、下一次值班是哪天（nextRunAt）。
 */
class SchedulerEntry {

    /** 被调度的任务：执行什么 */
    final ScheduledTask task;

    /** 首次执行延迟：登记后等多少毫秒才第一次执行 */
    final long delayMs;

    /** 执行周期：上次执行后隔多少毫秒再执行；-1 表示一次性任务（只执行一次） */
    final long periodMs;

    /** 下次执行的时刻（毫秒时间戳）：调度线程每到点就与当前时间比对 */
    long nextRunAt;

    /**
     * 构造一条调度登记
     * @param task     被调度的任务
     * @param delayMs  首次执行前的延迟（毫秒，不小于 0）
     * @param periodMs 执行周期（毫秒，大于 0 表示周期任务，-1 表示一次性任务）
     */
    SchedulerEntry(ScheduledTask task, long delayMs, long periodMs) {
        this.task = task;
        this.delayMs = delayMs;
        this.periodMs = periodMs;
        this.nextRunAt = System.currentTimeMillis() + delayMs; // 登记时刻 + 延迟 = 首次到期时刻
    }
}
