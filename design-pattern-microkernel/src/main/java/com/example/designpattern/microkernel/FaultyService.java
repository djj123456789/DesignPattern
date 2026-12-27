package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——外部服务（插件）：故障服务，执行时故意抛异常，演示内核的统一异常处理
 * 意图：模拟一个"执行时出故障"的插件，用于验证微内核的统一异常处理（兜底 + 故障隔离）能力。
 * 角色：具体外部服务（ConcreteExternalService）——实现 ExternalService 契约的一个"坏"插件。
 * 类结构：实现 ExternalService 接口的 execute()，方法体内抛出运行时异常；被内核注册后调度，
 *         由内核的 try-catch 统一兜住。
 * 设计思路：真实系统里插件难免出错（数据库连不上、第三方接口超时）——把异常兜底放在内核里，
 *         所有插件自动获得统一的故障处理，且一个插件出错不影响其他插件继续服务（故障隔离）。
 * 适用场景：教学演示与健壮性测试——验证平台对"坏插件"的容忍能力。
 * 通俗理解：公司里那个"一干活就掉链子的部门"——总机（内核）照常转接，但通话记录和
 *         故障善后（统一异常处理）由总机兜着，其他部门照常运转，不受拖累。
 */
public class FaultyService implements ExternalService {

    /**
     * 执行业务：打印开工信息后故意抛出异常（模拟业务故障）
     * @param argument 业务参数（本演示不使用）
     * @throws IllegalStateException 故意抛出的业务故障（由内核统一捕获兜底）
     */
    @Override
    public void execute(String argument) {
        System.out.println("    [故障服务] 尝试执行...");
        // 故意抛异常：模拟真实插件故障（如数据库连接失败），验证内核的 try-catch 兜底
        throw new IllegalStateException("故障服务数据库连接失败（模拟业务故障）");
    }
}
