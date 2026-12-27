package com.example.designpattern.scheduler;

/**
 * 【调度器模式】（Scheduler，架构类）——报表任务：延迟一次性被调度执行的"生成报表"任务（模拟每天下班后自动生成销售日报）
 * <p>
 * 意图：演示延迟任务——登记后先等一段时间，到点执行且只执行一次
 *      （模拟真实系统中"每天 18 点下班后自动生成当天销售报表"这种过了点才干的活）。
 * 角色：具体任务（Concrete Task）——调度器模式中"执行什么"的例子之二。
 * 类结构：实现 ScheduledTask 契约，run() 打印生成报表的完整过程；
 *         被 SchedulerDemo 以"延迟 700ms、一次性"登记后由 Scheduler 恰好调用一次。
 * 设计思路：与 HeartbeatTask 形成周期/一次性两种任务形态的对照——
 *         同样是"写清楚干什么"，周期任务是"反复干"，一次性任务是"到点干一次就撤"；
 *         差别全部由调度器的登记参数决定，任务类写法完全一样。
 * 适用场景：夜间批处理（每天一次的数据备份/报表/对账）、延迟重试、定时清理等一次性任务；
 *         真实框架对照：Spring @Scheduled(initialDelay=..., fixedDelay=...) 与 cron "0 0 18 * * ?" 表达式。
 * 通俗理解：本类就是值班表上的"每天下班后备份数据库"——值班人只管把备份动作练熟；
 *         是每晚一次还是每小时一次，全是排班表说了算，值班人一个字都不改。
 */
public class ReportTask implements ScheduledTask {

    /**
     * 执行报表任务：打印生成销售日报的完整过程（模拟查库、统计、落盘三步）
     */
    @Override
    public void run() {
        System.out.println("      [ReportTask] 开始生成今日销售日报...");
        System.out.println("      [ReportTask] 已汇总 128 笔订单，销售额合计 8,888.8 元");
        System.out.println("      [ReportTask] 报表已落盘：reports/sales-2026-08-23.txt");
    }
}
