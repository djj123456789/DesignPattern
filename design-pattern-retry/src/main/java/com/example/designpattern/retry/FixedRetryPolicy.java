package com.example.designpattern.retry;

/**
 * 【重试】（Retry，架构类）——变体一：固定重试策略（固定次数 + 固定间隔）
 * 角色：具体策略（ConcreteStrategy），重试模式的一种重试规则。
 * 类结构：构造时传入最大尝试次数 maxAttempts 与固定间隔 delayMs；
 *         shouldRetry 在 attempt < maxAttempts 时继续，getDelayMs 恒返回固定间隔。
 * 设计思路：固定间隔适合"故障是短暂抖动"的场景（如网络闪断）——
 *         规则简单、行为可预期；缺点是故障较久时会以固定节奏反复"敲门"，
 *         对故障服务压力平稳但可能偏多。
 * 适用场景：Spring Retry 的 SimpleRetryPolicy + FixedBackOffPolicy 组合；
 *         大部分业务系统的"重试 3 次、每次隔 500ms"默认配置。
 * 通俗理解：就像"固定节奏的敲门"——快递没人应门，就每隔 30 秒敲一次（固定间隔），
 *         敲满 3 次（固定次数）还没人就放门口（放弃）。
 */
public class FixedRetryPolicy implements RetryPolicy {

    /** 最大尝试次数（第 maxAttempts 次仍失败即放弃） */
    private final int maxAttempts;

    /** 固定重试间隔（毫秒） */
    private final long delayMs;

    /**
     * 构造固定重试策略
     * @param maxAttempts 最大尝试次数
     * @param delayMs     每次重试的固定间隔（毫秒）
     */
    public FixedRetryPolicy(int maxAttempts, long delayMs) {
        this.maxAttempts = maxAttempts;
        this.delayMs = delayMs;
    }

    /**
     * 判断是否继续重试：已失败次数未达到上限就继续
     * @param attempt 已失败的尝试次数（从 1 开始计数）
     * @param e       本次失败抛出的异常（固定策略不区分异常类型，一律按次数判断）
     * @return attempt < maxAttempts 时返回 true
     */
    @Override
    public boolean shouldRetry(int attempt, Exception e) {
        return attempt < maxAttempts;
    }

    /**
     * 重试间隔：恒为固定值
     * @param attempt 已失败的尝试次数（固定策略与次数无关）
     * @return 固定间隔（毫秒）
     */
    @Override
    public long getDelayMs(int attempt) {
        return delayMs;
    }
}
