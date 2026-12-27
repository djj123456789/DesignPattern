package com.example.designpattern.componentconfigurator;

import java.util.Map;

/**
 * 【组件配置器模式】(Component Configurator，架构类)——监控组件：第二个可热插拔、可热调参的功能单元
 * 意图：演示配置器同时托管多个组件、各自独立装卸互不影响——监控组件与日志组件
 *      同契约、不同能力，重配置改的是"上报间隔"。
 * 角色：具体组件（Concrete Component，监控）——实现 Component 生命周期契约 + Reconfigurable 能力。
 * 类结构：持有 reportIntervalSeconds（上报间隔，默认 10 秒）参数；start()/stop() 履行
 *         生命周期契约，reconfigure(Map) 运行时改间隔，report() 输出一次监控上报
 *         （演示干活行为）；被 ComponentConfigurator 托管，与 LogComponent 并列。
 * 设计思路：与日志组件共享同一份生命周期契约（Component），能力声明却互不干扰——
 *         这正是配置器能"一视同仁又区别对待"的前提：统一按契约装卸，按能力调参。
 * 适用场景（真实框架对照）：应用里的监控探针、指标采集器——如 Micrometer 的
 *         MeterRegistry（运行时注册/注销 meter，改上报周期不用重启）。
 * 通俗理解：机房里的"温度计"——与指示灯（日志组件）一样只有开和关两个键，
 *         但它多一个"多久报一次数"的旋钮（上报间隔）；管理员按开关管它上下岗，拧旋钮管它节奏。
 */
public class MetricComponent implements Component, Reconfigurable {

    /** 上报间隔（秒）：默认 10 秒，可被 reconfigure 运行时修改 */
    private int reportIntervalSeconds = 10;

    /** 运行状态：true=已启动 */
    private boolean running;

    /**
     * 启动监控组件：开始周期性采集指标
     */
    @Override
    public void start() {
        running = true;
        System.out.println("  [监控组件] 启动完成：开始采集指标，每 " + reportIntervalSeconds + " 秒上报一次");
    }

    /**
     * 停止监控组件：停止采集、离场（正在进行的采集安全收尾）
     */
    @Override
    public void stop() {
        running = false;
        System.out.println("  [监控组件] 停止完成：停止采集并做最后一批数据上报（热卸载，进程照常运行）");
    }

    /**
     * 运行时重配置：修改上报间隔等参数，无需重启
     *
     * @param params 新参数表：支持 reportInterval（上报间隔秒数）
     * @param String 参数表 Map 的键与值类型均为 String（参数名与参数值都是文本）
     */
    @Override
    public void reconfigure(Map<String, String> params) {
        String newInterval = params.get("reportInterval");
        if (newInterval != null) {
            reportIntervalSeconds = Integer.parseInt(newInterval);   // 应用新间隔
        }
        System.out.println("  [监控组件] 已应用新参数：上报间隔 " + reportIntervalSeconds + " 秒");
    }

    /**
     * 执行一次监控上报（演示组件干活行为，重配置后间隔变化从这里能看到）
     */
    public void report() {
        if (!running) {
            System.out.println("  [监控组件] 拒绝上报：组件已停止（热卸载后不再产生数据——生命周期契约生效）");
            return;
        }
        System.out.println("  [监控组件] 上报指标：CPU 45%、内存 62%（按每 " + reportIntervalSeconds + " 秒一次的节奏）");
    }
}
