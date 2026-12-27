package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——演示客户端：先看胖内核反例，再看微内核注册、调度、扩展、兜底全过程
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 HardcodedKernel（胖内核反例）、Microkernel（微内核）、LogService/AlertService/ReportService/FaultyService（服务插件）等模式角色组装起来跑一遍
 * 类结构：MicrokernelDemo 扮演编排者：变体一用胖内核 HardcodedKernel 演示"新增功能要改内核"的反例，
 *         变体二用微内核 Microkernel 注册 LogService/AlertService，再新增 ReportService、
 *         FaultyService 演示"插件化扩展 + 统一日志/异常处理"。
 * 设计思路：分六步演示——(1) 胖内核反例：调用两个已支持服务正常，调用未支持的"报表"抓瞎；
 *         (2) 微内核注册日志/告警两个插件；(3) 按名调度，看统一调度日志；
 *         (4) 新增报表插件一行注册、内核零改动（对照反例"改 if-else"）；
 *         (5) 故障插件演示内核统一异常处理与故障隔离；(6) 未注册服务名演示内核兜底容错。
 * 适用场景：教学演示，直观对比"胖内核硬编码"与"微内核插件化"两条路线。
 * 运行方式：java com.example.designpattern.microkernel.MicrokernelDemo
 * 通俗理解：看两家公司总机的对比——第一家（胖内核）所有业务都装在自己脑子里，来新业务得先改脑子；
 *         第二家（微内核）只记分机号：新部门来登记一下就能转接，谁出错总机兜着，其他部门照常运转。
 */
public class MicrokernelDemo {

    /**
     * 程序入口：演示微内核模式——注册制、按名调度、统一日志/异常处理、新增功能不改内核
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 微内核模式（Microkernel）演示 ==========");
        System.out.println("玩法：内核只做注册+调度+兜底三件事，业务全部插件化——先看胖内核反例，再看微内核\n");

        // 1. 变体一：胖内核反例——功能硬编码在内核里
        //    演示特征：反例的痛点——已支持的服务能调用，想支持"报表"就必须改内核代码（加 if-else 分支）
        System.out.println("【第一步】变体一：胖内核反例（业务功能硬编码在内核里）");
        HardcodedKernel fatKernel = new HardcodedKernel();
        fatKernel.executeService("日志", "用户登录成功");
        fatKernel.executeService("告警", "CPU 使用率超过 90%");
        fatKernel.executeService("报表", "季度销售报表"); // 反例：不识别——新增功能要改内核
        System.out.println("  >> 点评：功能与调度焊死，加功能=改内核，违背开闭原则（对扩展开放、对修改关闭）\n");

        // 2. 变体二：微内核——注册两个外部服务插件
        //    演示特征：内核稳定最小化——内核只按名登记服务接口引用，不关心也不认识具体实现类
        System.out.println("【第二步】变体二：微内核——只做注册与调度，注册两个插件");
        Microkernel kernel = new Microkernel();
        kernel.registerService("日志", new LogService());
        kernel.registerService("告警", new AlertService());
        System.out.println();

        // 3. 按名调度执行：内核统一打调度日志（调度前/调度后），服务只写业务
        //    演示特征：内核统一调度——所有服务自动获得"调度留痕"能力，业务与通用能力分离
        System.out.println("【第三步】内核按名调度服务（统一调度日志）");
        kernel.executeService("日志", "订单支付成功");
        kernel.executeService("告警", "磁盘空间不足");
        System.out.println();

        // 4. 新增服务不改内核：只新写 ReportService 类 + 一行注册
        //    演示特征：功能插件化——对比第一步"胖内核要改 if-else"，微内核新增功能
        //    只需新插件 + registerService 一行，内核与已有插件一行不改（开闭原则）
        System.out.println("【第四步】新增报表服务：一行注册，内核零修改");
        kernel.registerService("报表", new ReportService());
        kernel.executeService("报表", "季度销售报表");
        System.out.println();

        // 5. 统一异常处理：注册一个会抛异常的故障服务并调度
        //    演示特征：内核统一兜底 + 故障隔离——故障插件抛出的异常被内核捕获并给出统一提示，
        //    内核不崩溃，之后其他服务照常调度
        System.out.println("【第五步】统一异常处理：故障插件抛异常，内核兜底");
        kernel.registerService("故障演示", new FaultyService());
        kernel.executeService("故障演示", "随便什么参数");
        kernel.executeService("日志", "故障之后的日志服务照常工作（故障隔离）");
        System.out.println();

        // 6. 未注册服务名：内核给出统一错误提示，不崩溃
        //    演示特征：内核兜底容错——未知服务名得到统一友好的失败提示，而不是直接抛异常
        System.out.println("【第六步】调度未注册的服务名：内核统一容错提示");
        kernel.executeService("不存在的服务", "测试参数");
        System.out.println("  >> hasService(\"日志\") = " + kernel.hasService("日志")
                + "，hasService(\"不存在的服务\") = " + kernel.hasService("不存在的服务") + "\n");

        // 7. 对照讲解：微内核与 plugin 模式、真实框架
        //    演示特征：模式边界的厘清——微内核强调"内核统一调度 + 故障隔离"，
        //    plugin 模式强调"动态扩展/热插拔"，两者侧重点不同但常配合使用
        System.out.println("【第七步】对照真实世界");
        System.out.println("  - OSGi：核心框架只做 bundle 生命周期与注册，功能全部插件化");
        System.out.println("  - Eclipse/VS Code：内核极薄，一切功能都是插件，通过扩展点注册表挂载");
        System.out.println("  - 与 plugin 模式对比：微内核强调内核统一调度与隔离（日志/异常全兜底），");
        System.out.println("    plugin 强调动态扩展（运行时热插拔）；本模块注册表 + 接口插件即两者公共基础");

        System.out.println("\n==================================================");
        System.out.println("总结：微内核=内核稳定最小化（注册+调度+兜底），功能插件化（新功能只加插件不改内核）");
    }
}
