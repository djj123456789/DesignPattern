package com.example.designpattern.retry;

import java.util.concurrent.Callable;

/**
 * 【重试】（Retry，架构类）——重试执行器：按策略循环执行任务，失败即等待后重试
 * 角色：执行器（Executor），重试模式中"跑流程"的角色（与策略分离）。
 * 类结构：唯一核心方法 execute(task, policy)——循环执行任务，
 *         成功返回结果；失败则询问策略"还试吗、等多久"，按策略等待后继续，
 *         策略说放弃就返回失败；每次尝试的成败与等待都打印出来供演示观察。
 * 设计思路：执行器只管固定流程（执行→成败分流→按策略等待→循环），
 *         规则细节全部交给策略——这正是策略模式（把可变的规则封装成可替换的对象）在重试场景的运用；
 *         真实框架还支持按异常类型筛选（某些异常不值得重试）、重试回调、超时等增强。
 * 适用场景：Spring Retry 的 RetryTemplate、Guava Retryer 的 Retryer 即生产级"执行器"；
 *         Spring 的 @Retryable 注解底层同样由 RetryTemplate 驱动。
 * 通俗理解：就像"不轻言放弃的跑腿员"——任务失败先看规则手册（策略）：
 *         手册说"再试、等 X 秒"就掐表等着再跑一趟；手册说"到此为止"就放弃回去交差。
 */
public class RetryExecutor {

    /**
     * 按策略执行任务：循环尝试直到成功或策略放弃
     * @param task   待执行的任务（可能抛出异常）
     * @param policy 重试策略（决定是否重试与等待时长）
     * @return 最终是否成功（true 表示某次尝试成功，false 表示重试耗尽仍失败）
     */
    public boolean execute(Callable<Boolean> task, RetryPolicy policy) {
        int attempt = 1;
        while (true) {
            try {
                // 尝试执行：成功直接返回结果
                Boolean result = task.call();
                System.out.println("  [重试执行器] 第 " + attempt + " 次尝试成功，任务完成");
                return result != null && result.booleanValue();
            } catch (Exception e) {
                // 尝试失败：先向策略请示"还试吗、等多久"
                System.out.println("  [重试执行器] 第 " + attempt + " 次尝试失败：" + e.getMessage());
                if (policy.shouldRetry(attempt, e)) {
                    long delay = policy.getDelayMs(attempt);
                    System.out.println("  [重试执行器] 策略决定重试：等待 " + delay + " 毫秒后发起第 " + (attempt + 1) + " 次尝试");
                    sleepMillis(delay);
                    attempt++;
                } else {
                    System.out.println("  [重试执行器] 策略决定放弃（已达最大尝试次数），任务最终失败");
                    return false;
                }
            }
        }
    }

    /**
     * 睡眠指定毫秒数（重试间隔用）
     * @param millis 睡眠时长（毫秒）
     */
    private void sleepMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
