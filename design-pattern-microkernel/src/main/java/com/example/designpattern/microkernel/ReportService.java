package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——外部服务（插件）：报表服务，演示"新增功能不改内核"的新插件
 * 意图：提供"生成报表"这个业务功能——它是演示中途"新开发"的第三个插件，
 *      用于证明：微内核新增功能只需新写一个服务类 + 一行注册，内核代码一行不改。
 * 角色：具体外部服务（ConcreteExternalService）——实现 ExternalService 契约的插件。
 * 类结构：实现 ExternalService 接口的 execute()；不持有状态；在演示中通过
 *         registerService("报表", new ReportService()) 一行注册后即可被内核调度。
 * 设计思路：本类与日志/告警服务同构，但内核、已有服务对它一无所知——插件化扩展的
 *         全部成本就是"新写本类 + 一行注册"，对比胖内核（HardcodedKernel）必须改 if-else 分支。
 * 适用场景：业务持续演进的系统——新报表、新通知、新对接渠道都按"新插件 + 注册"方式上线。
 * 通俗理解：公司新成立的"报表组"——到总机（内核）登记一下分机号（注册），
 *         立刻就能被转接调度，总机和老部门都不用为此做任何改造。
 */
public class ReportService implements ExternalService {

    /**
     * 执行业务：生成一份报表
     * @param argument 报表名称或说明
     */
    @Override
    public void execute(String argument) {
        System.out.println("    [报表服务] 已生成报表：" + argument);
    }
}
