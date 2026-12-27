package com.example.designpattern.tokenbucket;

/**
 * 【令牌桶限流模式】(Token Bucket，并发模式)——限流器（RateLimiter）：限流算法统一入口
 * 职责：抽象"发一个请求许可"这个动作——通过返回 true/false 告知请求是否被放行，
 *      具体算法（令牌桶/固定窗口）由实现类决定。
 * 角色：限流器抽象（Limiter）——所有限流算法的共同契约。
 * 类结构：只有一个方法 tryAcquire()：拿得到许可返回 true，拿不到返回 false。
 * 设计思路：把"限流算法"和"请求方"解耦——RequestSender 只面向本接口编程，
 *      换一种算法（比如把固定窗口换成令牌桶）请求方一行代码都不用改，
 *      这正是策略化限流的基础。
 * 适用场景：网关限流、接口防刷、下游保护等所有"控制请求速率"的场景；
 *      Guava RateLimiter、Sentinel、网关限流插件都是这个角色的实现。
 * 通俗理解：景区大门上的"放行规则"公告牌——游客（请求）到门口先看规则，
 *      规则说放行就进，规则说等就等；具体是"发号"还是"数人头"，游客不用管。
 */
public interface RateLimiter {

    /**
     * 尝试获取一个许可：立即返回，不等待
     *
     * @return true=放行（拿到许可）；false=拒绝（许可已发完，请稍后再试）
     */
    boolean tryAcquire();
}
