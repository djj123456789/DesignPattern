package com.example.designpattern.microkernel;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【微内核模式】(Microkernel，架构模式)——微内核：只做"服务注册 + 按名调度 + 统一日志/异常处理"三件最基础的事
 * 意图：把系统收缩成一个最小化的稳定内核——内核不写任何具体业务，只维护一张"服务名→服务"的注册表，
 *      统一调度、统一打日志、统一兜住异常；所有业务功能作为外部服务（插件）挂在外面。
 * 角色：微内核（Microkernel）——微内核模式的核心角色，服务的注册中心与调度枢纽。
 * 类结构：持有 Map&lt;String, ExternalService&gt; 服务注册表；registerService() 注册服务、
 *         executeService() 按名调度（执行前后统一打日志、捕获异常兜底）、hasService() 查询注册情况；
 *         被客户端（MicrokernelDemo）调用，与各外部服务协作。
 * 设计思路：内核只面向 ExternalService 接口编程，不认识任何具体服务——新增功能
 *         只需"新写一个服务类 + 一行注册"，内核一行不改（开闭原则：对扩展开放、对修改关闭）。
 *         统一日志与异常处理放在内核里，所有服务自动获得"调度留痕 + 故障兜底"能力
 *         （故障隔离：一个服务抛异常被内核兜住，不影响其他服务）。注册表用 LinkedHashMap，
 *         保证遍历输出顺序与注册顺序一致（演示输出稳定）。
 * 适用场景：操作系统内核（调度/内存管理最小化，浏览器等是外部应用）、插件化应用平台。
 * 框架对照：OSGi 规范（核心框架只管 bundle 生命周期与注册，功能全部插件化）、
 *          Eclipse（内核只提供扩展点注册表，一切功能是插件）、VS Code（核心极薄，功能全靠扩展）。
 * 通俗理解：本类就是"公司总机"——总机只干三件事：记下各部门分机号（注册表）、
 *         按名字转接（调度）、每次转接都做通话记录并兜住占线（统一日志/异常处理）。
 *         新部门成立，来总机登记一下分机号就行，总机本身不用改造。
 */
public class Microkernel {

    /** 服务注册表：服务名 → 服务实例；内核只保存接口引用，不关心具体服务类 */
    private final Map<String, ExternalService> services = new LinkedHashMap<String, ExternalService>();

    /**
     * 注册外部服务：把服务按名字登记进内核的服务注册表
     * @param name    服务名（调度时按这个名字查找）
     * @param service 外部服务实例
     */
    public void registerService(String name, ExternalService service) {
        // 登记服务：内核只保存 ExternalService 接口引用——这就是"功能插件化"的落地动作
        services.put(name, service);
        System.out.println("  [内核] 已注册外部服务：\"" + name + "\"（" + service.getClass().getSimpleName() + "）");
    }

    /**
     * 按名调度服务：从注册表查找服务并执行，统一打调度日志、统一兜住异常
     * @param name     要调度的服务名
     * @param argument 传给服务的业务参数
     */
    public void executeService(String name, String argument) {
        // 统一调度日志（调度前）：内核给每次调度留痕，服务自身不需要写这类通用日志
        System.out.println("  [内核] 调度前：准备执行服务 \"" + name + "\"，参数：" + argument);
        ExternalService service = services.get(name);
        if (service == null) {
            // 统一容错：未注册的服务给出统一错误提示，内核不崩溃（兜底处理）
            System.out.println("  [内核] 调度失败：服务 \"" + name + "\" 未注册（请先 registerService 登记）");
            return;
        }
        try {
            // 委托执行：内核不写业务，把请求转发给服务对象的多态实现
            service.execute(argument);
            System.out.println("  [内核] 调度后：服务 \"" + name + "\" 执行成功");
        } catch (RuntimeException e) {
            // 统一异常处理（故障隔离）：服务抛异常由内核兜住，不影响其他服务继续调度
            System.out.println("  [内核] 统一异常处理：服务 \"" + name + "\" 执行失败，原因："
                    + e.getMessage() + "（内核兜底，其他服务不受影响）");
        }
    }

    /**
     * 查询指定名字的服务是否已注册
     * @param name 服务名
     * @return true=已注册，false=未注册
     */
    public boolean hasService(String name) {
        return services.containsKey(name);
    }
}
