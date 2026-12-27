package com.example.designpattern.tokenbucket;

/**
 * 【令牌桶限流模式】(Token Bucket，并发模式)——固定窗口限流器（FixedWindowRateLimiter）：对照变体
 * 职责：把时间切成固定长度的窗口（如 1 秒），每个窗口内最多放行 limit 个请求，
 *      窗口一到点计数清零重来——另一种限流算法，用来和令牌桶对比优缺点。
 * 角色：限流器变体（Limiter）——RateLimiter 的固定窗口算法实现。
 * 类结构：limit（每窗口上限）、windowMillis（窗口长度）、windowStart（当前窗口起点）、
 *      count（本窗口已放行数）；tryAcquire() synchronized。
 * 设计思路：实现最简单（一个计数器 + 一个窗口起点），但有两个著名缺陷：
 *      一是"突刺效应"——窗口切换的瞬间，上一窗口末尾与下一窗口开头的请求
 *      会连成一片，实际放行可能达到 2 倍限额；
 *      二是窗口内的请求可能挤在开头瞬间全部放行，流量并不平滑。
 *      令牌桶用"持续匀速补充 + 桶容量封顶"克服了这两点，这是它更常用的原因。
 * 适用场景：简单场景的粗略限流；教学对照用途——理解令牌桶"平滑"优势的参照物。
 * 通俗理解：景区另一种管法——保安按"每小时最多 100 人"数人头，
 *      每个整点清零重数；整点前后两拨人可能一下涌进 200 人（突刺），
 *      不如匀速发号牌（令牌桶）来得平稳。
 */
public class FixedWindowRateLimiter implements RateLimiter {

    /** 每窗口放行上限：一个窗口内最多通过多少个请求 */
    private final int limit;

    /** 窗口长度（毫秒）：窗口一到点，计数清零重来 */
    private final long windowMillis;

    /** 当前窗口起点（毫秒时间戳） */
    private long windowStart;

    /** 本窗口已放行数 */
    private int count;

    /**
     * 创建固定窗口限流器
     *
     * @param limit        每窗口放行上限
     * @param windowMillis 窗口长度（毫秒）
     */
    public FixedWindowRateLimiter(int limit, long windowMillis) {
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.windowStart = System.currentTimeMillis();
        this.count = 0;
    }

    /**
     * 尝试获取一个许可：窗口到期先清零重开，未到上限才放行
     *
     * @return true=放行；false=本窗口名额已满，拒绝
     */
    @Override
    public synchronized boolean tryAcquire() {
        long now = System.currentTimeMillis();
        if (now - windowStart >= windowMillis) {
            // 窗口到期：开启新窗口，计数清零重来（放行是"整批切换"而非匀速）
            System.out.println("    [固定窗口] 窗口切换：计数清零，重新放行");
            windowStart = now;
            count = 0;
        }
        if (count < limit) { // 本窗口还有名额吗？
            count++;
            return true;
        }
        return false; // 本窗口名额已满：拒绝
    }

    /**
     * 查询本窗口已放行数（观察输出用）
     *
     * @return 本窗口已放行数
     */
    public synchronized int getCount() {
        return count;
    }
}
