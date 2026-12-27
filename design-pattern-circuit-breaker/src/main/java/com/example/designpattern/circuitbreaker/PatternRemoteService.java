package com.example.designpattern.circuitbreaker;

/**
 * 【断路器】（Circuit Breaker，架构类）——变体二：周期性不稳定服务（按固定成败序列循环，如每 4 次失败 3 次）
 * 角色：具体被保护服务（ConcreteProtectedService），断路器模式下被保护的外部服务实现。
 * 类结构：构造时传入成败序列 boolean[]（true 成功 / false 失败），
 *         每次 call 依次取序列下一项、取完循环——模拟"时好时坏"的不稳定服务。
 * 设计思路：周期性的故障（如定时任务高峰、外部依赖周期性抖动）是断路器最常见的用武之地；
 *         用固定序列代替随机数，演示依然可预期——默认序列"失败、失败、失败、成功"循环，
 *         即"每 4 次失败 3 次"，能清楚看到断路器随服务好坏周期性打开与恢复。
 * 适用场景：模拟生产环境中周期性抖动的第三方接口/数据库。
 * 通俗理解：就像"周期性抽风的路由器"——按照固定剧本（序列）好一阵坏一阵：
 *         连续 3 次连不上、第 4 次又好了，周而复始；断路器要能扛住这种抽风节奏。
 */
public class PatternRemoteService implements RemoteService {

    /** 成败序列：true 成功 / false 失败，按此循环 */
    private final boolean[] pattern;

    /** 真实调用次数计数 */
    private int callCount;

    /**
     * 构造周期性不稳定服务（示例序列：失败、失败、失败、成功 循环——每 4 次失败 3 次）
     * @param pattern 成败序列（true 成功 / false 失败），按此循环
     */
    public PatternRemoteService(boolean[] pattern) {
        this.pattern = pattern;
    }

    /**
     * 调用服务：按固定成败序列循环返回结果
     * @param request 请求内容（仅用于打印）
     * @return 调用是否成功（由序列当前位置决定）
     */
    @Override
    public boolean call(String request) {
        callCount++;
        // 按调用次数取序列下一项（下标 (callCount-1) % pattern.length 实现循环取用）
        boolean success = pattern[(callCount - 1) % pattern.length];
        if (success) {
            System.out.println("    【远程服务】真实调用 #" + callCount + "：" + request + " → 处理成功");
        } else {
            System.out.println("    【远程服务】真实调用 #" + callCount + "：" + request + " → 处理失败（周期性抖动）");
        }
        return success;
    }

    /**
     * 读取真实调用总次数（演示中用于证明"快速失败没有真实调用远程服务"）
     * @return 已发生的真实调用次数
     */
    public int getCallCount() {
        return callCount;
    }
}
