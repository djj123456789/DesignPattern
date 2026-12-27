package com.example.designpattern.tokenbucket;

/**
 * 【令牌桶限流模式】(Token Bucket，并发模式)——令牌桶（TokenBucket）：匀速发牌、允许小突发的限流器
 * 职责：桶里最多放 capacity 个令牌，以 refillPerSecond 个/秒的速度匀速补充；
 *      请求先拿令牌再放行，拿不到就拒绝——把突发流量摊平成匀速流量。
 * 角色：令牌桶（TokenBucket）——RateLimiter 的令牌桶算法实现，本模式核心。
 * 类结构：capacity（桶容量）、refillPerSecond（补充速率）、tokens（当前令牌数）、
 *      lastRefillMillis（上次补充时刻）；方法全部 synchronized，保证并发拿令牌安全。
 * 设计思路：补充采用"惰性计算"（白话：不用计时器线程盯着，谁来取牌才结算这段时间
 *      该补多少）——根据两次取牌的时间差一次性补足，省掉一个后台线程；
 *      桶初始是满的，所以刚开张时允许一波"开场小突发"（最多 capacity 个连续通过），
 *      随后流量被"容量封顶 + 速率限速"双重约束，输出呈现
 *      "先放一批、之后匀速一个个放"的平滑曲线。
 * 适用场景：Guava RateLimiter（Java 世界最常用的限流器，RateLimiter.create(2.0)
 *      的用法与本节几乎一致）、Spring Cloud Gateway / Sentinel 限流、
 *      API 网关保护下游服务、防爬虫。
 * 通俗理解：景区售票处匀速放号——售票员按固定速度往篮子里放号牌（补充令牌），
 *      篮子最多放 capacity 个（容量封顶）；游客凭号入园，篮子里有号就能进
 *      （tryAcquire 成功），没号就等下一批——再大的客流也被号牌发放速度压成匀速。
 */
public class TokenBucket implements RateLimiter {

    /** 桶容量：最多能攒多少个令牌（决定允许的突发规模） */
    private final long capacity;

    /** 补充速率：每秒补多少个令牌（决定长期平均放行速度） */
    private final double refillPerSecond;

    /** 当前令牌数：桶里现有的号牌 */
    private double tokens;

    /** 上次补充时间（毫秒）：惰性补充的依据 */
    private long lastRefillMillis;

    /**
     * 创建令牌桶：初始满桶（允许开场小突发）
     *
     * @param capacity        桶容量（最大令牌数）
     * @param refillPerSecond 每秒补充速率（令牌/秒）
     */
    public TokenBucket(long capacity, double refillPerSecond) {
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.tokens = capacity; // 满桶开场：允许一开始的小突发
        this.lastRefillMillis = System.currentTimeMillis();
    }

    /**
     * 尝试获取 1 个令牌（立即返回）：synchronized 保证并发下每个令牌只被发一次
     *
     * @return true=拿到令牌放行；false=令牌不足拒绝
     */
    @Override
    public synchronized boolean tryAcquire() {
        refill(); // 先按流逝时间补充令牌（惰性计算）
        if (tokens >= 1) { // 篮子里有号牌吗？
            tokens -= 1;   // 拿走一个号牌
            return true;
        }
        return false; // 没号牌：拒绝，请稍后再试
    }

    /**
     * 按时间惰性补充令牌：根据"距上次补充过了多久"一次性算出该补多少
     * 注意：必须在 synchronized 方法内调用，避免并发补充算重。
     */
    private void refill() {
        long now = System.currentTimeMillis();
        double elapsedSeconds = (now - lastRefillMillis) / 1000.0;
        if (elapsedSeconds > 0) {
            tokens = Math.min(capacity, tokens + elapsedSeconds * refillPerSecond);
            // 不能超过桶容量：桶装不下的号牌作废
            lastRefillMillis = now;
        }
    }

    /**
     * 查询当前令牌数（观察输出用）
     *
     * @return 当前令牌数（可能带小数：补充是按时间连续计算的）
     */
    public synchronized double getTokens() {
        refill();
        return tokens;
    }
}
