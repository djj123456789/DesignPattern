package com.example.designpattern.circuitbreaker;

/**
 * 【断路器】（Circuit Breaker，架构类）——断路器状态枚举：关闭/打开/半开 三种状态
 * 角色：状态（State），断路器状态机的三种取值。
 * 类结构：三个枚举常量 CLOSED（关闭）、OPEN（打开）、HALF_OPEN（半开），
 *         各带一个中文显示名；被 CircuitBreaker 用作状态字段的类型。
 * 设计思路：状态机（系统在有限个状态间切换、每种状态有不同行为的模型）用枚举表达最清晰——
 *         枚举常量天然有限、类型安全，switch 覆盖全部取值时编译器还会提醒漏分支；
 *         断路器正是三状态状态机：关闭时正常放行、打开时快速失败、
 *         半开时只放行一个探测请求（probe，用来试探故障是否恢复的请求）。
 * 适用场景：Resilience4j 的 CircuitBreaker 状态（CLOSED/OPEN/HALF_OPEN）与本枚举一一对应；
 *         Spring Cloud Circuit Breaker 各实现同样遵循这三态模型。
 * 通俗理解：就像电闸的三种位置——推上（关闭状态）正常通电；
 *         跳闸（打开状态）断电保护；刚推回一点点试试会不会再跳（半开状态）只让一路小电流通过。
 */
public enum CircuitBreakerState {

    /** 关闭：正常放行所有请求，同时统计连续失败次数 */
    CLOSED("关闭"),

    /** 打开：快速失败（直接拒绝请求，不调用真实服务），直到冷却时间结束 */
    OPEN("打开"),

    /** 半开：冷却结束后放行一个探测请求，成功转关闭、失败转打开 */
    HALF_OPEN("半开");

    /** 状态的中文显示名 */
    private final String displayName;

    /**
     * 枚举构造器（枚举常量自带中文名）
     * @param displayName 状态的中文显示名
     */
    CircuitBreakerState(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 读取状态的中文显示名
     * @return 形如 关闭/打开/半开 的字符串
     */
    public String getDisplayName() {
        return displayName;
    }
}
