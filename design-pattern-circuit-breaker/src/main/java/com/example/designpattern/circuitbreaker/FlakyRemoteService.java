package com.example.designpattern.circuitbreaker;

/**
 * 【断路器】（Circuit Breaker，架构类）——变体一：可预期故障的远程服务（前 N 次失败，之后一直成功）
 * 角色：具体被保护服务（ConcreteProtectedService），断路器模式下被保护的外部服务实现。
 * 类结构：构造时传入失败次数 failFirstTimes，内部计数——前 N 次 call 返回失败，
 *         之后全部成功；getCallCount 供演示统计"真实调用次数"。
 * 设计思路：演示要可预期，所以失败序列由构造参数控制——
 *         想演示"连续失败触发熔断"就传 3（前 3 次失败），
 *         想演示"熔断后服务已恢复"就让它之后全成功；
 *         对比真实环境的随机故障，可控故障让每一步演示结果都确定。
 * 适用场景：教学演示、单元测试中模拟"故障一段时间后恢复"的服务。
 * 通俗理解：就像"按剧本表演故障的服务员"——导演（构造参数）说前 3 桌必须上错菜（失败），
 *         之后恢复正常（成功）；观众（演示）能准确看到每一次的结果，不会被随机性干扰。
 */
public class FlakyRemoteService implements RemoteService {

    /** 前多少次调用失败（可控参数） */
    private final int failFirstTimes;

    /** 真实调用次数计数 */
    private int callCount;

    /**
     * 构造可预期故障服务
     * @param failFirstTimes 前多少次调用失败（之后调用全部成功）
     */
    public FlakyRemoteService(int failFirstTimes) {
        this.failFirstTimes = failFirstTimes;
    }

    /**
     * 调用服务：前 failFirstTimes 次失败，之后成功
     * @param request 请求内容（仅用于打印）
     * @return 调用是否成功
     */
    @Override
    public boolean call(String request) {
        callCount++;
        if (callCount <= failFirstTimes) {
            System.out.println("    【远程服务】真实调用 #" + callCount + "：" + request + " → 处理失败（服务故障中）");
            return false;
        }
        System.out.println("    【远程服务】真实调用 #" + callCount + "：" + request + " → 处理成功（故障已恢复）");
        return true;
    }

    /**
     * 读取真实调用总次数（演示中用于证明"快速失败没有真实调用远程服务"）
     * @return 已发生的真实调用次数
     */
    public int getCallCount() {
        return callCount;
    }
}
