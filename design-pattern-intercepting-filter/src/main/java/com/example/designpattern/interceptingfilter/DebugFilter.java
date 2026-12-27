package com.example.designpattern.interceptingfilter;

/**
 * 【拦截过滤器模式】（Intercepting Filter，J2EE 模式）——调试过滤器：记录请求日志，方便排查与监控
 * 意图：记录请求日志，方便排查与监控。
 * 角色：过滤器 Filter（具体实现）——拦截过滤链上的一个环节。
 *
 * 类结构：
 * - 实现 Filter 接口，由过滤链 FilterChain 持有引用并依序调用；
 * - 与 AuthenticationFilter、Target 协作：被 FilterChain 加在认证过滤器之后，
 *   认证通过后记录本次请求的调试日志，最后请求才到达目标 Target。
 *
 * 设计思路：把"日志记录"这一横切关注点做成独立过滤器，
 * 与业务代码彻底解耦，调试期间可随时挂载、上线后也可随时摘除，
 * 解决"日志代码侵入业务方法、难以统一开关"的痛点。
 *
 * 适用场景：请求追踪、性能统计、审计日志（记录谁在何时做了什么操作、便于事后追查）等非功能性处理；
 * 对应 Spring Boot 的 OncePerRequestFilter 日志过滤器、网关中的访问日志拦截器。
 *
 * 通俗理解：机场安检通道——本过滤器是安检记录仪：每位旅客（请求）过检时把信息记下来
 * （打调试日志），不拦人也不放行，只为事后排查"谁在什么时候过了检"提供依据。
 */
public class DebugFilter implements Filter {

    /**
     * 执行调试过滤：记录请求的调试日志（本演示仅输出日志模拟记录过程）
     * @param request 进入过滤链的请求内容
     */
    @Override
    public void execute(String request) {
        System.out.println("调试过滤器：记录请求 " + request + " 的调试日志");
    }
}
