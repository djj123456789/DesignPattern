package com.example.designpattern.circuitbreaker;

/**
 * 【断路器】（Circuit Breaker，架构类）——演示：连续失败熔断 → 快速失败 → 冷却 → 半开探测 → 恢复
 * 角色：客户端（Client），断路器模式的演示入口。
 * 类结构：场景一用可预期故障的 FlakyRemoteService（前 3 次失败之后恢复）配合
 *         阈值 3、冷却 2 秒的断路器，完整走一遍"失败→打开→快速失败→冷却→半开→恢复"；
 *         场景二用周期性抖动的 PatternRemoteService（每 4 次失败 3 次）配合
 *         阈值 2、冷却 0.8 秒的断路器，观察断路器随服务好坏周期性打开与恢复。
 * 设计思路：所有故障序列都可预期（构造参数控制），每一步演示结果确定；
 *         用"远程服务真实调用次数不变"来证明快速失败确实没有真实调用——
 *         这是断路器保护下游故障服务的核心证据。
 * 适用场景：对照 Resilience4j / Spring Cloud Circuit Breaker——本演示中
 *         call() 的三种行为（放行/快速失败/探测）对应框架的对应状态语义。
 * 通俗理解：就像"连续 3 次打不通电话就挂机保护"——电话那头故障时（连续失败），
 *         先挂断不再浪费话费（快速失败），冷静 2 秒后拨一个试试（半开探测），
 *         通了就恢复正常通话（关闭），不通继续挂机（重新打开）。
 * 运行方式：java com.example.designpattern.circuitbreaker.CircuitBreakerDemo
 */
public class CircuitBreakerDemo {

    /**
     * 程序入口：两个场景演示断路器的完整状态流转
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 断路器（Circuit Breaker）演示 ==========");
        System.out.println("核心问题：下游服务故障时，怎么快速止损又不永久拒之门外？\n");

        // ================= 场景一：前 3 次失败之后恢复的服务 =================
        System.out.println("--- 场景一：服务前 3 次失败之后恢复；断路器 阈值=3、冷却=2 秒 ---");
        FlakyRemoteService flakyService = new FlakyRemoteService(3);
        CircuitBreaker breaker = new CircuitBreaker(3, 2000);

        // 第 1 步：连续 3 次调用全部失败——演示"关闭状态下统计连续失败"
        // （lambda，可写成匿名函数的表达式：把远程调用包装成 Supplier 交给断路器执行）
        System.out.println("  1. 连续调用 3 次（服务正在故障期，全部失败）：");
        for (int i = 1; i <= 3; i++) {
            breaker.call(() -> flakyService.call("查询订单"));
        }
        System.out.println("     → 当前状态：" + breaker.getState().getDisplayName()
                + "（连续失败达到阈值 3，断路器打开）");

        // 第 2 步：打开状态下再调用——演示"快速失败"：不真实调用远程服务，立即返回 false
        System.out.println("  2. 断路器打开后继续调用：");
        breaker.call(() -> flakyService.call("查询订单"));
        System.out.println("     → 远程服务真实调用次数仍为 " + flakyService.getCallCount()
                + "（快速失败没有真实调用——故障服务得到了喘息时间）");

        // 第 3 步：等待冷却时间结束（2 秒）
        System.out.println("  3. 等待 2.1 秒（冷却时间结束）...");
        sleepMillis(2100);

        // 第 4 步：冷却后再调用——演示"半开放行探测请求"，探测成功转关闭
        System.out.println("  4. 冷却结束后调用（断路器半开，放行探测请求）：");
        breaker.call(() -> flakyService.call("查询订单"));
        System.out.println("     → 当前状态：" + breaker.getState().getDisplayName()
                + "（探测成功——服务已恢复，断路器闭合）");

        // 第 5 步：恢复正常后再调用——演示"关闭状态全量放行"
        System.out.println("  5. 恢复后再调用：");
        breaker.call(() -> flakyService.call("查询订单"));
        System.out.println("     → 当前状态：" + breaker.getState().getDisplayName() + "（全量放行，一切如常）\n");

        // ================= 场景二：周期性抖动服务（每 4 次失败 3 次） =================
        // 演示特征：断路器随服务的周期性故障自动地 打开 → 半开 → 闭合 → 再打开，周而复始
        System.out.println("--- 场景二：周期性抖动服务（失败、失败、失败、成功循环）；断路器 阈值=2、冷却=0.8 秒 ---");
        PatternRemoteService patternService = new PatternRemoteService(new boolean[]{false, false, false, true});
        CircuitBreaker patternBreaker = new CircuitBreaker(2, 800);

        // 第 6 步：连续 2 次失败 → 达到阈值 2，断路器打开
        System.out.println("  6. 连续调用 2 次（均失败，连续失败达阈值 2 → 打开）：");
        patternBreaker.call(() -> patternService.call("查询库存"));
        patternBreaker.call(() -> patternService.call("查询库存"));
        System.out.println("     → 当前状态：" + patternBreaker.getState().getDisplayName());

        // 第 7 步：打开状态快速失败（远程调用计数不变——没有真实调用）
        System.out.println("  7. 打开状态再调用 → 快速失败：");
        patternBreaker.call(() -> patternService.call("查询库存"));
        System.out.println("     → 远程服务真实调用次数仍为 " + patternService.getCallCount() + "（快速失败没有真实调用）");

        // 第 8 步：冷却结束后探测——序列第三项仍是失败 → 探测失败，重新打开
        System.out.println("  8. 等待 0.9 秒后调用（半开探测，此时服务序列仍是失败项 → 重新打开）...");
        sleepMillis(900);
        patternBreaker.call(() -> patternService.call("查询库存"));
        System.out.println("     → 当前状态：" + patternBreaker.getState().getDisplayName() + "（探测失败，继续冷却）");

        // 第 9 步：再等冷却 → 探测到序列的"成功"项 → 恢复闭合
        System.out.println("  9. 再等 0.9 秒后调用（半开探测，服务序列轮到成功项 → 恢复闭合）...");
        sleepMillis(900);
        patternBreaker.call(() -> patternService.call("查询库存"));
        System.out.println("     → 当前状态：" + patternBreaker.getState().getDisplayName() + "（探测成功，断路器闭合）");

        // 第 10 步：闭合后继续调用 2 次——序列又是连续失败 → 再次打开（周期性守护）
        System.out.println("  10. 恢复后连续调用 2 次（服务序列又是连续失败 → 再次打开）：");
        patternBreaker.call(() -> patternService.call("查询库存"));
        patternBreaker.call(() -> patternService.call("查询库存"));
        System.out.println("     → 当前状态：" + patternBreaker.getState().getDisplayName() + "（断路器随服务抖动自动保护，周而复始）\n");

        // ================= 小结 =================
        // 演示特征：三态状态机——打开止损、半开试探、关闭放行，全程自动无需人工干预
        System.out.println("--- 小结 ---");
        System.out.println("  连续失败 → 打开（快速失败止损）→ 冷却 → 半开（探测）→ 成功闭合 / 失败再打开；");
        System.out.println("  对照 Resilience4j / Spring Cloud Circuit Breaker 的三态模型与阈值、冷却等参数。");
        System.out.println("==================================================");
    }

    /**
     * 睡眠指定毫秒数（演示冷却时间用）
     * @param millis 睡眠时长（毫秒）
     */
    private static void sleepMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
