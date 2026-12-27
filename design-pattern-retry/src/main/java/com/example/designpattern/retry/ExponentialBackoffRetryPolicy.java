package com.example.designpattern.retry;

/**
 * 【重试】（Retry，架构类）——变体二：指数退避重试策略（间隔 100ms、200ms、400ms…逐次翻倍）
 * 角色：具体策略（ConcreteStrategy），重试模式的一种重试规则。
 * 类结构：构造时传入最大尝试次数 maxAttempts 与初始间隔 initialDelayMs；
 *         getDelayMs 按 initialDelayMs × 2^(attempt-1) 计算（100→200→400→800…），
 *         shouldRetry 与固定策略相同按次数判断。
 * 设计思路：指数退避（exponential backoff，间隔随失败次数指数级翻倍的等待策略）的动机是
 *         "越失败越怀疑故障严重，越要给服务留更多恢复时间"——
 *         故障短时，第一次重试就成功，总耗时不长；
 *         故障持久时，重试越来越稀疏，避免高频重试给已过载的服务雪上加霜（防止"重试风暴"）。
 * 适用场景：Spring Retry 的 ExponentialBackOffPolicy、Guava Retryer 的 exponentialWait；
 *         云服务 SDK（如 AWS SDK 默认重试）与分布式系统的标准做法。
 * 通俗理解：就像"越来越有耐心的敲门"——第一次没人应隔 1 分钟再敲，还没人隔 2 分钟、
 *         再没人隔 4 分钟……越敲越慢，既不死缠烂打（给故障服务喘息），又不轻易放弃（保持希望）。
 */
public class ExponentialBackoffRetryPolicy implements RetryPolicy {

    /** 最大尝试次数 */
    private final int maxAttempts;

    /** 初始重试间隔（毫秒） */
    private final long initialDelayMs;

    /**
     * 构造指数退避重试策略
     * @param maxAttempts    最大尝试次数
     * @param initialDelayMs 初始重试间隔（毫秒），之后每次翻倍
     */
    public ExponentialBackoffRetryPolicy(int maxAttempts, long initialDelayMs) {
        this.maxAttempts = maxAttempts;
        this.initialDelayMs = initialDelayMs;
    }

    /**
     * 判断是否继续重试：已失败次数未达到上限就继续
     * @param attempt 已失败的尝试次数（从 1 开始计数）
     * @param e       本次失败抛出的异常（本策略不区分异常类型，一律按次数判断）
     * @return attempt < maxAttempts 时返回 true
     */
    @Override
    public boolean shouldRetry(int attempt, Exception e) {
        return attempt < maxAttempts;
    }

    /**
     * 重试间隔：按指数退避计算——initialDelayMs × 2^(attempt-1)，即 100→200→400→800…
     * @param attempt 已失败的尝试次数（从 1 开始计数）
     * @return 本次重试的等待时长（毫秒）
     */
    @Override
    public long getDelayMs(int attempt) {
        // 左移一位即乘以 2：第 1 次失败后 100ms、第 2 次 200ms、第 3 次 400ms……
        // （教学简化：生产实现需防 attempt 过大导致的数值溢出）
        return initialDelayMs * (1L << (attempt - 1));
    }
}
