package com.example.designpattern.retry;

/**
 * 【重试】（Retry，架构类）——重试策略接口：决定"要不要再试"与"隔多久再试"
 * 角色：策略（Strategy），重试模式的核心角色（两个策略问题：是否重试、间隔多久）。
 * 类结构：声明两个方法——shouldRetry(attempt, e) 判断第 attempt 次失败后是否继续重试、
 *         getDelayMs(attempt) 给出下一次重试前的等待毫秒数；
 *         被 FixedRetryPolicy（固定次数+固定间隔）与
 *         ExponentialBackoffRetryPolicy（指数退避间隔）两个变体实现。
 * 设计思路：把"重试规则"从执行逻辑中抽出来做成策略——
 *         执行器（RetryExecutor）只负责"执行→失败→问策略→等待→再执行"的固定流程，
 *         具体重试几次、隔多久全由策略决定；换策略不换执行器，规则自由组合。
 * 适用场景：Spring Retry 的 RetryPolicy 接口（SimpleRetryPolicy、ExponentialBackOffPolicy）
 *         与本接口几乎同名同形；Guava Retryer 的停止/等待策略同理。
 * 通俗理解：就像"外卖超时补贴规则"——超时（失败）后要不要继续等（是否重试）、
 *         每次等多久（间隔）不写死在外卖员身上（执行器），
 *         而是印在规则手册（策略）里，换活动换手册即可。
 */
public interface RetryPolicy {

    /**
     * 判断第 attempt 次尝试失败后，是否还应该重试
     * @param attempt 已失败的尝试次数（从 1 开始计数）
     * @param e       本次失败抛出的异常（策略可依据异常类型决定是否重试）
     * @return true 表示继续重试，false 表示放弃
     */
    boolean shouldRetry(int attempt, Exception e);

    /**
     * 给出第 attempt 次失败后、下一次重试前的等待时长
     * @param attempt 已失败的尝试次数（从 1 开始计数）
     * @return 等待时长（毫秒）
     */
    long getDelayMs(int attempt);
}
