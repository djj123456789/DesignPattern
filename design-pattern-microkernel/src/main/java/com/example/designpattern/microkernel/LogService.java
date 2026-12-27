package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——外部服务（插件）：日志服务，把收到的内容记录成日志
 * 意图：提供"记录日志"这个具体业务功能，是挂在微内核外的第一个示例插件。
 * 角色：具体外部服务（ConcreteExternalService）——实现 ExternalService 契约的一个插件。
 * 类结构：实现 ExternalService 接口的 execute()；不持有状态；被微内核 Microkernel 注册后按名调度。
 * 设计思路：服务只写自己的业务逻辑（打印一条日志），调度留痕、异常兜底等通用能力
 *         全交给内核统一处理——插件保持"薄"，职责单一。
 * 适用场景：应用里的日志记录、审计留痕等功能组件。
 * 通俗理解：公司里的"日志专员"——总机（内核）把事项转接给他，他只管记一笔日志，
 *         通话记录（调度日志）由总机统一负责，两人各干各的。
 */
public class LogService implements ExternalService {

    /**
     * 执行业务：记录一条日志
     * @param argument 要记录的内容
     */
    @Override
    public void execute(String argument) {
        // 业务实现：服务只写自己的业务，通用调度日志由内核统一打印
        System.out.println("    [日志服务] 已记录日志：" + argument);
    }
}
