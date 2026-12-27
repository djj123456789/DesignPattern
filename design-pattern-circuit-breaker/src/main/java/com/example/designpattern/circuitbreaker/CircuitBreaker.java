package com.example.designpattern.circuitbreaker;

import java.util.function.Supplier;

/**
 * 【断路器】（Circuit Breaker，架构类）——断路器状态机：连续失败熔断、冷却后半开探测、成功自动恢复
 * 角色：断路器（CircuitBreaker），断路器模式的核心角色。
 * 类结构：字段包括失败阈值 failureThreshold、冷却时间 cooldownMillis、
 *         当前状态 state、连续失败计数 failureCount、上次打开时间 lastOpenTime、
 *         探测在途标记 probeInFlight；核心方法 call(Supplier) 按状态分派：
 *         关闭——正常放行并统计成败，连续失败达阈值转打开；
 *         打开——冷却未结束直接快速失败，冷却结束转半开；
 *         半开——只放行一个探测请求，成功转关闭清零、失败转打开重新冷却。
 * 设计思路：真实分布式系统中，下游服务故障时若还傻傻地每次请求都等它超时，
 *         会拖垮调用方（线程耗尽、请求堆积）——断路器就是"止损闸"：
 *         连续失败证明故障存在，立即打开闸门快速失败（fail-fast，直接拒绝不白等），
 *         给故障服务喘息时间；冷却后放一个探测请求试探，恢复就重新放行，
 *         没好就继续冷却——避免"恢复前反复被请求打死"与"恢复后永久拒之门外"两个极端。
 * 适用场景：Resilience4j 的 CircuitBreaker、Spring Cloud Circuit Breaker
 *         （内部整合 resilience4j）正是本类的生产级实现，
 *         参数（阈值/冷却/半开探测数）一一对应。
 * 通俗理解：就像家里的"空气开关"——电器短路（连续失败）就跳闸（打开）保护线路，
 *         跳闸后先冷静一会儿（冷却），再试着推一下（半开探测）：
 *         推上没再跳（探测成功）就恢复供电（关闭），又跳了（探测失败）就继续拉闸（重新打开）。
 */
public class CircuitBreaker {

    /** 失败阈值：连续失败达到该次数即打开断路器 */
    private final int failureThreshold;

    /** 冷却时间（毫秒）：打开后经过该时长才允许进入半开状态 */
    private final long cooldownMillis;

    /** 当前状态：关闭/打开/半开 */
    private CircuitBreakerState state = CircuitBreakerState.CLOSED;

    /** 连续失败计数（仅在关闭状态下累计） */
    private int failureCount;

    /** 上次打开（进入打开状态）的时间戳（毫秒） */
    private long lastOpenTime;

    /** 探测在途标记：半开状态下同一时刻只放行一个探测请求 */
    private boolean probeInFlight;

    /**
     * 构造断路器
     * @param failureThreshold 失败阈值（连续失败多少次后打开）
     * @param cooldownMillis   冷却时间（打开后多久允许半开探测，单位毫秒）
     */
    public CircuitBreaker(int failureThreshold, long cooldownMillis) {
        this.failureThreshold = failureThreshold;
        this.cooldownMillis = cooldownMillis;
    }

    /**
     * 执行被保护的调用：按当前状态决定 放行 / 快速失败 / 放行探测
     * @param remoteCall 被保护的远程调用（Supplier 函数式接口：无参数、返回 Boolean 的函数）
     * @return 调用是否成功（快速失败时直接返回 false，且不会真实调用 remoteCall）
     */
    public boolean call(Supplier<Boolean> remoteCall) {
        // 打开状态：先看冷却时间到没到——没到就快速失败，到了转半开
        if (state == CircuitBreakerState.OPEN) {
            if (System.currentTimeMillis() - lastOpenTime < cooldownMillis) {
                System.out.println("  [断路器] 状态=打开(OPEN)：冷却未结束，快速失败——不调用远程服务，立即返回 false");
                return false;
            }
            toHalfOpen();
        }
        // 半开状态：只放行一个探测请求，其余请求仍快速失败
        if (state == CircuitBreakerState.HALF_OPEN) {
            if (probeInFlight) {
                System.out.println("  [断路器] 状态=半开(HALF_OPEN)：已有探测请求在途，本请求快速失败");
                return false;
            }
            probeInFlight = true;
            boolean probeSuccess = invokeRemote(remoteCall);
            probeInFlight = false;
            if (probeSuccess) {
                toClosed("探测请求成功，故障已恢复");
            } else {
                toOpen("探测请求失败，故障未恢复");
            }
            return probeSuccess;
        }
        // 关闭状态：正常放行，并统计连续失败次数
        boolean success = invokeRemote(remoteCall);
        if (success) {
            // 成功：连续失败计数清零（统计的是"连续"失败，不是累计失败）
            failureCount = 0;
            return true;
        }
        failureCount++;
        System.out.println("  [断路器] 状态=关闭(CLOSED)：记录第 " + failureCount + " 次连续失败");
        if (failureCount >= failureThreshold) {
            toOpen("连续失败达到阈值(" + failureThreshold + ")");
        }
        return false;
    }

    /**
     * 真实执行远程调用：把异常也折算成失败（真实项目里超时/网络异常都算失败）
     * @param remoteCall 被保护的远程调用
     * @return 调用是否成功
     */
    private boolean invokeRemote(Supplier<Boolean> remoteCall) {
        try {
            Boolean result = remoteCall.get();
            return result != null && result.booleanValue();
        } catch (RuntimeException e) {
            System.out.println("  [断路器] 远程调用抛出异常（" + e.getMessage() + "），按失败处理");
            return false;
        }
    }

    /**
     * 状态切换：任意状态 → 打开，记录打开时间开始冷却
     * @param reason 打开的原因（用于演示打印）
     */
    private void toOpen(String reason) {
        state = CircuitBreakerState.OPEN;
        failureCount = 0;
        lastOpenTime = System.currentTimeMillis();
        System.out.println("  [断路器] " + reason + " → 状态切换为 打开(OPEN)，开始冷却");
    }

    /**
     * 状态切换：打开 → 半开（仅发生在冷却时间已过之后）
     */
    private void toHalfOpen() {
        state = CircuitBreakerState.HALF_OPEN;
        System.out.println("  [断路器] 冷却时间已过 → 状态切换为 半开(HALF_OPEN)，放行一个探测请求");
    }

    /**
     * 状态切换：半开 → 关闭，连续失败计数清零
     * @param reason 恢复关闭的原因（用于演示打印）
     */
    private void toClosed(String reason) {
        state = CircuitBreakerState.CLOSED;
        failureCount = 0;
        System.out.println("  [断路器] " + reason + " → 状态切换为 关闭(CLOSED)，恢复正常放行");
    }

    /**
     * 读取当前状态
     * @return 当前断路器状态
     */
    public CircuitBreakerState getState() {
        return state;
    }

    /**
     * 读取当前连续失败计数
     * @return 连续失败次数
     */
    public int getFailureCount() {
        return failureCount;
    }
}
