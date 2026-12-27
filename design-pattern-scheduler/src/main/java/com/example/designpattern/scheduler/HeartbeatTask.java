package com.example.designpattern.scheduler;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 【调度器模式】（Scheduler，架构类）——心跳任务：周期性被调度执行的"发心跳"任务（模拟每小时/每分钟向监控中心报平安）
 * <p>
 * 意图：演示周期任务——每隔固定时间自动执行一次，模拟真实系统中"向监控中心发送心跳报文
 * （心跳报文：定时发送的'我还活着'信号，超时未收到就判定机器故障）"。
 * 角色：具体任务（Concrete Task）——调度器模式中"执行什么"的例子之一。
 * 类结构：实现 ScheduledTask 契约，run() 打印一条带时间的心跳消息；
 *         被 SchedulerDemo 以"延迟 500ms、周期 500ms"登记后由 Scheduler 反复调用。
 * 设计思路：任务类只关心"发心跳"这个动作本身，周期多少、执行几次全由调度器登记时决定——
 *         这正是"执行什么"与"何时执行"分离：本类里找不到任何关于时间的代码。
 * 适用场景：健康检查心跳、缓存定期刷新、会话定期清理等周期任务；
 *         真实框架对照：Spring @Scheduled(fixedRate=5000) 方法、Quartz 的 CronTrigger（按时间表达式触发）。
 * 通俗理解：本类就是值班表上的"每小时巡视机房"——值班人每次巡视都照章检查一遍、
 *         喊一声"机房正常"；一小时一趟是排班表定的，跟值班人自己没关系。
 */
public class HeartbeatTask implements ScheduledTask {

    /** 时间格式器：让心跳消息带上可读的当前时间（仅任务自己使用） */
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss.SSS");

    /**
     * 执行心跳：打印一条带时间的心跳消息（模拟向监控中心发"我还活着"信号）
     */
    @Override
    public void run() {
        System.out.println("      [HeartbeatTask] 咚咚... 发送心跳：系统运行正常（时刻 " + timeFormat.format(new Date()) + "）");
    }
}
