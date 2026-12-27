package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——外部服务（插件）：告警服务，把收到的内容作为告警发出
 * 意图：提供"发出告警"这个具体业务功能，是挂在微内核外的第二个示例插件。
 * 角色：具体外部服务（ConcreteExternalService）——实现 ExternalService 契约的一个插件。
 * 类结构：实现 ExternalService 接口的 execute()；不持有状态；被微内核 Microkernel 注册后按名调度。
 * 设计思路：与日志服务完全同构（都只实现 ExternalService 契约）——插件之间地位平等、
 *         互不依赖，这正是内核可以按统一方式调度所有插件的基础。
 * 适用场景：监控告警、异常通知等功能组件。
 * 通俗理解：公司里的"报警专员"——总机（内核）转接过来，他只管拉响警报（发告警），
 *         不管电话是怎么接进来的。
 */
public class AlertService implements ExternalService {

    /**
     * 执行业务：发出一份告警
     * @param argument 告警内容
     */
    @Override
    public void execute(String argument) {
        System.out.println("    [告警服务] 已发出告警：" + argument);
    }
}
