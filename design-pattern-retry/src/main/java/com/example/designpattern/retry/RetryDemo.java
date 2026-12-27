package com.example.designpattern.retry;

/**
 * 【重试】（Retry，架构类）——演示：固定间隔重试 / 指数退避重试 / 重试耗尽 三种情形
 * 角色：客户端（Client），重试模式的演示入口。
 * 类结构：变体一用 FixedRetryPolicy（3 次、间隔 500ms）+ 失败 2 次的服务；
 *         变体二用 ExponentialBackoffRetryPolicy（4 次、初始 100ms）+ 失败 3 次的服务；
 *         变体三用固定策略（3 次、间隔 200ms）+ 一直失败的服务展示"重试耗尽"。
 * 设计思路：三个场景共用同一个执行器 RetryExecutor，只换策略与服务——
 *         体现"执行流程固定、重试规则可换"的设计；
 *         打印每次尝试的成败与等待时长，让初学者看清重试的完整节奏。
 * 适用场景：对照 Spring Retry（@Retryable 注解、RetryTemplate）与 Guava Retryer。
 * 通俗理解：就像"快递派件"——第一次没人（失败）按规则隔一会再派（重试）：
 *         固定间隔是"每隔半小时派一次"，指数退避是"隔 1 小时、再隔 2 小时、再隔 4 小时"，
 *         派满规定次数还没人就退回（耗尽）。
 * 运行方式：java com.example.designpattern.retry.RetryDemo
 */
public class RetryDemo {

    /**
     * 程序入口：三个场景演示重试的两种策略与耗尽情形
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 重试（Retry）演示 ==========");
        System.out.println("核心问题：服务偶发故障，怎么自动再试几次又不至于死磕到底？\n");
        RetryExecutor executor = new RetryExecutor();

        // ================= 变体一：固定间隔重试 =================
        // 演示特征：固定次数（3 次）+ 固定间隔（500ms）——规则简单、行为可预期
        System.out.println("--- 变体一：固定间隔重试（最多 3 次，每次间隔 500ms） ---");
        // 第 1 步：服务前 2 次失败、第 3 次成功——观察执行器失败 2 次、每次等 500ms 后第 3 次成功
        System.out.println("  1. 服务故障 2 次后好转：");
        RetryPolicy fixedPolicy = new FixedRetryPolicy(3, 500);
        boolean fixedResult = executor.execute(new UnreliableService(2), fixedPolicy);
        System.out.println("  最终结果：" + (fixedResult ? "成功" : "失败") + "（共尝试 3 次，其中 2 次各等待 500ms）\n");

        // ================= 变体二：指数退避重试 =================
        // 演示特征：间隔随失败次数翻倍（100→200→400ms）——越失败越有耐心，给故障服务更多恢复时间
        System.out.println("--- 变体二：指数退避重试（最多 4 次，间隔 100/200/400ms 逐次翻倍） ---");
        // 第 2 步：服务前 3 次失败、第 4 次成功——观察等待时间 100→200→400 逐次翻倍
        System.out.println("  2. 服务故障 3 次后好转：");
        RetryPolicy backoffPolicy = new ExponentialBackoffRetryPolicy(4, 100);
        boolean backoffResult = executor.execute(new UnreliableService(3), backoffPolicy);
        System.out.println("  最终结果：" + (backoffResult ? "成功" : "失败") + "（共尝试 4 次，等待间隔逐次翻倍）\n");

        // ================= 变体三：重试耗尽 =================
        // 演示特征：达到最大尝试次数仍失败——策略说"放弃"，执行器快速失败返回，把问题交给上层
        System.out.println("--- 变体三：重试耗尽（最多 3 次，服务一直失败） ---");
        // 第 3 步：服务前 5 次全失败——3 次尝试全部失败后执行器放弃（不再无休止重试）
        System.out.println("  3. 服务持续故障（前 5 次全失败）：");
        RetryPolicy exhaustedPolicy = new FixedRetryPolicy(3, 200);
        boolean exhaustedResult = executor.execute(new UnreliableService(5), exhaustedPolicy);
        System.out.println("  最终结果：" + (exhaustedResult ? "成功" : "失败") + "（3 次尝试全部失败，执行器放弃——避免死磕到底）\n");

        // ================= 小结 =================
        // 演示特征：执行流程固定（执行→失败→按策略等待→再执行），重试规则可换（固定/指数退避）
        System.out.println("--- 小结 ---");
        System.out.println("  执行器与策略分离：换策略不换执行器；固定间隔简单可预期，指数退避更适合持久故障；");
        System.out.println("  对照 Spring Retry（@Retryable 注解、RetryTemplate）与 Guava Retryer。");
        System.out.println("==================================================");
    }
}
