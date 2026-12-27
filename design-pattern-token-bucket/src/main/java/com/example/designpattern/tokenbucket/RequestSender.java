package com.example.designpattern.tokenbucket;

/**
 * 【令牌桶限流模式】(Token Bucket，并发模式)——请求发送方（RequestSender）：模拟突发流量
 * 职责：以固定小间隔连续发出 totalRequests 个请求，每个请求先向限流器
 *      申请许可（tryAcquire），拿到许可算"通过"，拿不到算"被拒绝"，
 *      最后统计并打印两种结果的数量。
 * 角色：请求方（Client）——被限流保护对象的上游流量来源。
 * 类结构：实现 Runnable，持有限流器接口、限流器名字（输出用）、请求总数、请求间隔。
 * 设计思路：只面向 RateLimiter 接口编程——换限流算法不用改本类一行代码；
 *      通过/拒绝计数是线程私有局部变量，无需同步。
 * 适用场景：模拟秒杀、抢票、突发爬虫等真实流量尖峰。
 * 通俗理解：一车游客涌向景区大门——每个人到门口先看篮子里有没有号牌
 *      （tryAcquire），有号牌就进（通过），没号牌就被保安劝退（拒绝）。
 */
public class RequestSender implements Runnable {

    /** 限流器名字：输出时标注用的是哪种限流器 */
    private final String limiterName;

    /** 限流器：每个请求先向它申请许可 */
    private final RateLimiter limiter;

    /** 要发送的请求总数 */
    private final int totalRequests;

    /** 相邻请求的间隔（毫秒）：模拟持续到来的流量 */
    private final long intervalMillis;

    /**
     * 构造请求发送方
     *
     * @param limiterName    限流器名字（输出用）
     * @param limiter        限流器（申请许可的对象）
     * @param totalRequests  请求总数
     * @param intervalMillis 相邻请求间隔（毫秒）
     */
    public RequestSender(String limiterName, RateLimiter limiter,
                         int totalRequests, long intervalMillis) {
        this.limiterName = limiterName;
        this.limiter = limiter;
        this.totalRequests = totalRequests;
        this.intervalMillis = intervalMillis;
    }

    /**
     * 线程执行体：逐个发送请求并申请许可，最后打印通过/拒绝统计
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        int passed = 0;
        int denied = 0;
        for (int i = 1; i <= totalRequests; i++) {
            boolean ok = limiter.tryAcquire(); // 每个请求先申请许可：拿到才放行
            if (ok) {
                passed++;
                System.out.println("    [" + limiterName + "] " + name + " 第 " + i + " 个请求：通过（放行）");
            } else {
                denied++;
                System.out.println("    [" + limiterName + "] " + name + " 第 " + i + " 个请求：被拒绝（号牌已发完）");
            }
            try {
                Thread.sleep(intervalMillis); // 请求间隔：模拟持续到来的流量
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
                break;
            }
        }
        System.out.println("    [" + limiterName + "] " + name + " 统计：共 " + totalRequests
                + " 个请求，通过 " + passed + " 个，拒绝 " + denied + " 个");
    }
}
