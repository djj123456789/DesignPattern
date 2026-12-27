package com.example.designpattern.componentconfigurator;

import java.util.Map;

/**
 * 【组件配置器模式】(Component Configurator，架构类)——可重配置接口：声明组件支持"运行时改参数"这一可选能力
 * 意图：把"能不能改参数"从 Component 基础契约里剥离成独立能力——不是每个组件都
 *      需要可重配置，支持才声明，配置器按能力精准调用。
 * 角色：可重配置能力（Reconfigurable）——组件的可选能力标记（能力接口：用接口标记对象"还具备"某项能力）。
 * 类结构：只有一个方法 reconfigure(Map&lt;String, String&gt; params)；被 LogComponent 与
 *         MetricComponent 实现；ComponentConfigurator.reconfigure 先做 instanceof 能力
 *         探测（判断对象是否具备某接口能力），具备才调用。
 * 设计思路：POSA2 原书中组件配置器就把 Component 与 Reconfigurable 拆成两个接口——
 *         生命周期是所有组件的共同底线，可重配置只是部分组件的加分项；拆开后，
 *         不支持改参数的组件照样能被配置器托管（只是拒绝重配置而已）。
 * 适用场景（真实框架对照）：OSGi 的 ManagedService（声明式"我接受配置推送"）、
 *         Spring Cloud Config 的 @RefreshScope bean——都是"组件声明可重配置能力"的套路。
 * 通俗理解：机房里不是每块设备都能热调参——硬盘只能开和关，风扇却能调转速；
 *         "可调转速"（Reconfigurable）是风扇的额外能力标签，管理员看到标签才敢去拧旋钮。
 */
public interface Reconfigurable {

    /**
     * 运行时重配置：组件不停止的情况下应用新参数（如日志组件改级别、监控组件改上报间隔）
     *
     * @param params 新参数表（键值对：参数名 → 新值）
     */
    void reconfigure(Map<String, String> params);
}
