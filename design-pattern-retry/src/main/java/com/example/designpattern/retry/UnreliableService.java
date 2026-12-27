package com.example.designpattern.retry;

import java.util.concurrent.Callable;

/**
 * 【重试】（Retry，架构类）——不可靠服务：前 N 次调用失败（抛异常），之后成功（构造可控）
 * 角色：被调用者（Callee），重试模式中"时好时坏"的服务。
 * 类结构：实现 JDK 的 Callable<Boolean>（可抛出受检异常的任务接口），
 *         构造时传入 failTimes——前 failTimes 次 call 抛出 IllegalStateException，
 *         之后返回成功；getCallCount 统计真实调用次数。
 * 设计思路：演示要可预期，失败次数由构造参数控制——传 2 就是"失败两次后好转"；
 *         刻意用 Callable（而非 Runnable）是因为它可以抛出异常，
 *         正好让 RetryPolicy.shouldRetry 的 Exception 参数有真实来源。
 * 适用场景：模拟生产环境中"偶发故障"的下游接口/数据库。
 * 通俗理解：就像"有时会犯迷糊的店员"——前 2 次结账（调用）算错账（抛异常），
 *         第 3 次终于算对（成功）；老板（执行器）不放弃，按规则让他重算（重试）。
 */
public class UnreliableService implements Callable<Boolean> {

    /** 前多少次调用失败（可控参数） */
    private final int failTimes;

    /** 真实调用次数计数 */
    private int callCount;

    /**
     * 构造不可靠服务
     * @param failTimes 前多少次调用失败（之后调用全部成功）
     */
    public UnreliableService(int failTimes) {
        this.failTimes = failTimes;
    }

    /**
     * 执行业务：前 failTimes 次抛异常（失败），之后成功
     * @return 调用结果（成功返回 TRUE）
     * @throws IllegalStateException 前 failTimes 次调用时抛出，模拟服务故障
     */
    @Override
    public Boolean call() throws Exception {
        callCount++;
        if (callCount <= failTimes) {
            System.out.println("    [不可靠服务] 第 " + callCount + " 次调用：处理失败，抛出异常");
            throw new IllegalStateException("服务暂时不可用（第 " + callCount + " 次调用）");
        }
        System.out.println("    [不可靠服务] 第 " + callCount + " 次调用：处理成功");
        return Boolean.TRUE;
    }

    /**
     * 读取真实调用总次数（演示用）
     * @return 已发生的真实调用次数
     */
    public int getCallCount() {
        return callCount;
    }
}
