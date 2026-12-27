package com.example.designpattern.componentconfigurator;

import java.util.Map;

/**
 * 【组件配置器模式】(Component Configurator，架构类)——日志组件：一个可热插拔、可热调参的功能单元
 * 意图：演示组件配置器托管的第一个具体组件——启动即开始写日志，运行时能改
 *       "日志级别/输出路径"，停止即收工；全程不重启进程。
 * 角色：具体组件（Concrete Component，日志）——实现 Component 生命周期契约 + Reconfigurable 能力。
 * 类结构：持有 logLevel（日志级别）与 logPath（输出路径）两个可调参数；start()/stop()
 *         履行生命周期契约，reconfigure(Map) 运行时改参数，log(String) 输出一条日志
 *         （演示组件干活时的行为，也让"重配置后行为变化"看得见）；被 ComponentConfigurator 托管。
 * 设计思路：参数是组件自己私有状态，改参数必须走 reconfigure——这样配置器才能统一
 *         留痕、校验、兜底；组件被 unload 后再 log 会拒绝服务（演示生命周期严肃性：
 *         停了就是停了，不会半死不活）。
 * 适用场景（真实框架对照）：应用里一切"可开关、可调参"的功能单元——如日志框架的
 *         Logger 级别（Logback 运行时改 root logger 级别不用重启）、连接池参数动态调整。
 * 通俗理解：机房里的一块"可调亮度指示灯"——管理员按开（start）它就亮（开始写日志），
 *         拧亮度旋钮（reconfigure 改级别/路径）它马上变，按关（stop）它就灭；
 *         灯的内部构造（级别、路径）旁人只能通过旋钮调。
 */
public class LogComponent implements Component, Reconfigurable {

    /** 日志级别：默认 INFO（可被 reconfigure 运行时修改） */
    private String logLevel = "INFO";

    /** 日志输出路径：默认 /logs/app.log（可被 reconfigure 运行时修改） */
    private String logPath = "/logs/app.log";

    /** 运行状态：true=已启动（start 置 true，stop 置 false，演示生命周期严肃性） */
    private boolean running;

    /**
     * 启动日志组件：进入工作状态，之后 log() 才真正写日志
     */
    @Override
    public void start() {
        running = true;
        System.out.println("  [日志组件] 启动完成：开始写日志 → " + logPath + "（级别 " + logLevel + "）");
    }

    /**
     * 停止日志组件：收工离场，之后 log() 拒绝服务（演示"卸载后组件不再可用"）
     */
    @Override
    public void stop() {
        running = false;
        System.out.println("  [日志组件] 停止完成：关闭文件句柄、停止写日志（已离场，进程照常运行）");
    }

    /**
     * 运行时重配置：不改代码不重启，把新参数应用到组件
     *
     * @param params 新参数表：支持 logLevel（日志级别）与 logPath（输出路径）两个键
     * @param String 参数表 Map 的键与值类型均为 String（参数名与参数值都是文本）
     */
    @Override
    public void reconfigure(Map<String, String> params) {
        String newLevel = params.get("logLevel");
        String newPath = params.get("logPath");
        if (newLevel != null) {
            logLevel = newLevel;    // 应用新级别
        }
        if (newPath != null) {
            logPath = newPath;      // 应用新路径
        }
        System.out.println("  [日志组件] 已应用新参数：级别 " + logLevel + "，路径 " + logPath);
    }

    /**
     * 输出一条日志（演示组件干活时的行为；重配置后从这里能看到行为已变化）
     *
     * @param message 日志内容
     */
    public void log(String message) {
        if (!running) {
            System.out.println("  [日志组件] 拒绝写日志：组件已停止（先 start 才能干活——生命周期契约生效）");
            return;
        }
        System.out.println("  [日志组件] " + logLevel + " → " + logPath + "：" + message);
    }
}
