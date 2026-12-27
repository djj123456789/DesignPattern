package com.example.designpattern.servicestub;

/**
 * 【服务桩模式】(Service Stub,架构类)——可配置服务桩:返回值/是否抛异常可预设,用来演练真实环境难制造的分支
 * 角色:服务桩(Stub)的可配置变体——与 StubPaymentService 形成"固定桩 vs 可配置桩"的变体对比。
 * 类结构:构造时传入预设返回值 presetResult 与预设异常 presetFailure;pay() 若预设了异常就抛它,否则返回预设结果。
 * 设计思路:真实网关"支付失败"的分支(余额不足、网络超时、风控拦截)在真实环境里难以随时制造;
 *         可配置桩把"这次调用成功还是失败"变成构造参数,业务代码的失败补偿逻辑
 *         不用等真实网关就能提前演练(变体对比:固定桩只覆盖成功路径,可配置桩成功失败都能演)。
 * 适用场景:演练超时、降级、补偿等异常分支;更复杂的编排(按调用次数返回不同结果)
 *         就走向 Mock 框架(Mockito 的 thenReturn/thenThrow)了,思想同源。
 * 通俗理解:样板间里的"故障演练开关"——按一下灯就坏(抛异常),再按一下恢复;
 *         真楼里灯坏了要等电工,样板间里想什么时候坏就什么时候坏,逃生演练(失败补偿)随时可做。
 */
public class ConfigurableStubPaymentService implements PaymentService {

    /** 预设的返回结果:成功场景时原样返回 */
    private final String presetResult;

    /** 预设的失败异常:非 null 时 pay() 直接抛出,模拟失败场景 */
    private final RuntimeException presetFailure;

    /**
     * 构造可配置桩(成功场景):只预设返回值
     * @param presetResult 固定要返回的结果描述
     */
    public ConfigurableStubPaymentService(String presetResult) {
        this(presetResult, null);
    }

    /**
     * 构造可配置桩(可成功可失败):预设返回值 + 预设失败异常
     * @param presetResult 成功时返回的结果描述(预设了异常时不会被返回)
     * @param presetFailure 要模拟的失败异常,传 null 表示只走成功路径
     */
    public ConfigurableStubPaymentService(String presetResult, RuntimeException presetFailure) {
        this.presetResult = presetResult;
        this.presetFailure = presetFailure;
    }

    /**
     * 执行桩支付:按预设决定成功还是失败——成功返回预设结果,失败抛出预设异常
     * @param amount 支付金额(元)
     * @return 预设的成功结果描述
     */
    @Override
    public String pay(int amount) {
        if (presetFailure != null) {
            System.out.println("  【可配置桩】按预设模拟失败:抛出 " + presetFailure.getClass().getSimpleName());
            throw presetFailure;
        }
        System.out.println("  【可配置桩】收到支付请求 " + amount + " 元,返回预设结果");
        return presetResult;
    }
}
