package com.example.designpattern.componentconfigurator;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【组件配置器模式】(Component Configurator，架构类)——演示客户端：先看无配置器的散乱管理，再看配置器在线装卸调参
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ComponentConfigurator（配置器）、LogComponent/MetricComponent（组件）等模式角色组装起来跑一遍
 * 类结构：ComponentConfiguratorDemo 扮演编排者：变体一直接 new 组件手动 start/stop
 *         （无统一管理，散乱易漏）；变体二创建配置器 ComponentConfigurator，在线加载
 *         日志/监控两个组件、运行时重配置参数、热卸载监控组件——进程从头到尾不重启；
 *         与 Component/Reconfigurable/LogComponent/MetricComponent 协作演示。
 * 设计思路：分七步演示——(1) 变体一（反例）：组件各自为政，手动 new + 手动 start/stop，
 *         没人统一留痕、容易漏关；(2) 配置器上岗（进程内核就绪）；(3) load 日志组件：
 *         登记即启动；(4) load 监控组件：注册表里两个组件并存、互不干扰；
 *         (5) reconfigure 两个组件：在线调参不停机，参数立即生效（组件行为可见变化）；
 *         (6) unload 监控组件：热卸载，日志组件照常干活；(7) 对照 OSGi/JDK 动态加载等真实框架。
 * 适用场景：教学演示，直观感受"组件可在运行时加载/卸载/重配置，不用重启进程"。
 * 运行方式：java com.example.designpattern.componentconfigurator.ComponentConfiguratorDemo
 * 通俗理解：看两种机房管理——第一种（变体一）：没有管理员，谁用硬盘谁自己插自己拔，
 *         插没插、拔没拔没人记账，早晚漏拔；第二种（变体二）：管理员（配置器）上岗，
 *         插硬盘（load）、拧旋钮（reconfigure）、拔硬盘（unload）全程记账、服务器从不关机。
 */
public class ComponentConfiguratorDemo {

    /**
     * 程序入口：演示组件配置器模式——组件在线加载/卸载/重配置，进程不重启
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 组件配置器模式（Component Configurator）演示 ==========");
        System.out.println("玩法：进程（内核）一直开着，组件像硬盘一样在线插拔、在线调参\n");

        // 1. 变体一：没有配置器——组件各自为政（反例）
        //    演示特征：手动管理的痛点——每个组件自己 new、自己 start/stop，
        //    没有统一登记、统一留痕，组件一多就散乱，漏关漏启动全靠自觉
        System.out.println("【第一步】变体一：没有配置器——手动 new + 手动 start/stop（散乱反例）");
        LogComponent manualLog = new LogComponent();
        manualLog.start();
        manualLog.log("手动管理的日志");
        manualLog.stop();
        System.out.println("  >> 点评：生命周期全靠调用方自觉，没有统一台账，组件一多就散乱、易漏关\n");

        // 2. 组件配置器上岗
        //    演示特征：统一托管中枢就位——之后一切装卸调参都走配置器，进程内核不重启
        System.out.println("【第二步】组件配置器上岗（机房管理员就位，服务器持续运行不关机）");
        ComponentConfigurator configurator = new ComponentConfigurator();
        System.out.println();

        // 3. 运行时加载日志组件
        //    演示特征：在线加载——load 一步完成"登记 + start"，组件随加载立刻上岗，
        //    进程没有重启（对照传统做法：改配置→重启→生效）
        System.out.println("【第三步】加载日志组件（在线插上一块“硬盘”）");
        LogComponent log = new LogComponent();
        configurator.load("日志", log);
        log.log("加载即上岗：第一条日志");
        System.out.println();

        // 4. 再加载监控组件：两个组件并存
        //    演示特征：注册表统一管理多个组件——两个组件同契约（Component）、
        //    各自独立，配置器只认接口不认识具体类（开闭原则：对扩展开放、对修改关闭）
        System.out.println("【第四步】再加载监控组件（注册表里两块“硬盘”并存，互不干扰）");
        MetricComponent metric = new MetricComponent();
        configurator.load("监控", metric);
        metric.report();
        System.out.println("  >> 当前状态：日志已加载 = " + configurator.isLoaded("日志")
                + "，监控已加载 = " + configurator.isLoaded("监控") + "\n");

        // 5. 运行时重配置两个组件
        //    演示特征：在线调参——组件不停机、进程不重启，新参数立即生效；
        //    重配置走配置器统一办理（留痕 + 能力探测），组件行为立即可见变化
        System.out.println("【第五步】运行时重配置参数（在线拧旋钮：不停组件、不重启进程）");
        Map<String, String> logParams = new LinkedHashMap<String, String>();
        logParams.put("logLevel", "DEBUG");
        logParams.put("logPath", "/logs/debug.log");
        configurator.reconfigure("日志", logParams);
        log.log("重配置后的第一条日志（级别与路径已变）");
        Map<String, String> metricParams = new LinkedHashMap<String, String>();
        metricParams.put("reportInterval", "3");
        configurator.reconfigure("监控", metricParams);
        metric.report();
        System.out.println();

        // 6. 热卸载监控组件
        //    演示特征：热卸载——unload 一步完成"stop + 移除"，只摘掉监控这一个组件，
        //    日志组件与进程照常运行；卸载后的组件拒绝干活（生命周期契约生效）
        System.out.println("【第六步】热卸载监控组件（在线拔掉一块“硬盘”）");
        configurator.unload("监控");
        metric.report();    // 已卸载：拒绝上报——生命周期契约生效
        log.log("监控组件卸载后，日志组件照常干活（热卸载互不影响）");
        System.out.println("  >> 当前状态：日志已加载 = " + configurator.isLoaded("日志")
                + "，监控已加载 = " + configurator.isLoaded("监控") + "（进程始终未重启）\n");

        // 7. 对照真实框架
        //    演示特征：模式的真实落地——组件生命周期全程在线管理，是插件化框架的公共基础
        System.out.println("【第七步】对照真实世界");
        System.out.println("  - OSGi：bundle 在线 install/start/stop/update——组件生命周期全程在线管理");
        System.out.println("  - JDK 动态加载：ClassLoader 运行时加载新类，配合反射实例化即“运行时装上新组件”");
        System.out.println("  - Spring：SmartLifecycle 的 start/stop 回调 + @RefreshScope 运行时刷配置——同一思想");
        System.out.println("  - 与微内核/插件对比：配置器强调生命周期管理（装卸+调参），");
        System.out.println("    微内核强调统一调度，插件强调动态扩展——本模块的注册表+接口是三家的公共基础");

        System.out.println("\n==================================================");
        System.out.println("总结：组件配置器=注册表+统一生命周期托管——组件可在线加载/卸载/重配置，进程不重启");
    }
}
