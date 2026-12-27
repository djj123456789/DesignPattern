package com.example.designpattern.servicestub;

/**
 * 【服务桩模式】(Service Stub,架构类)——固定服务桩:返回固定预置结果的支付替身,响应快且可预期
 * 角色:服务桩(Stub)——本模式核心角色;与真实服务同一接口,但内部没有任何真实逻辑。
 * 类结构:实现 PaymentService;pay() 打印一行"桩处理"日志并立即返回固定字符串
 *         "桩支付成功,交易号 STUB-001"——零网络、零随机、零耗时。
 * 设计思路:桩的价值在于"可预期":固定返回值让联调结果 100% 可复现,
 *         断言(白话:检查结果是否等于预期值)才写得出来;真实网关的随机流水号与网络延迟
 *         会让同一段业务代码每次运行结果都不同,根本没法调试。
 * 与 Mock 对比:桩返回固定预置数据、不关心被怎么调用;Mock(白话:会记账的替身)还能断言
 *         "pay 被调用了几次、参数是什么"(Mockito 的 verify),教学演示从简只做桩。
 * 适用场景:联调阶段替身;Dubbo 本地存根、WireMock 预设响应、前端 mock 接口都是同族。
 * 通俗理解:工地验收的样板间——摆设、灯光、动线全部固定(固定返回值),
 *         看一百遍都一模一样(可预期、可复现),客户当天就能体验全流程(联调跑通)。
 */
public class StubPaymentService implements PaymentService {

    /** 桩的固定交易号:每次返回都一模一样,联调断言全靠这份"可预期" */
    private static final String STUB_TXN_NO = "STUB-001";

    /**
     * 执行桩支付:不做任何真实处理,直接返回固定预置结果
     * @param amount 支付金额(元,桩不校验、不扣款,原样接受)
     * @return 固定结果字符串"桩支付成功,交易号 STUB-001"
     */
    @Override
    public String pay(int amount) {
        System.out.println("  【支付服务桩】收到支付请求 " + amount + " 元,立即返回固定结果(零网络、零耗时)");
        return "桩支付成功,交易号 " + STUB_TXN_NO;
    }
}
