package com.example.designpattern.interceptingfilter;

/**
 * 【拦截过滤器模式】（Intercepting Filter，J2EE 模式）——认证过滤器：在请求进入业务处理前完成身份校验
 * 意图：在请求进入业务处理前完成身份校验。
 * 角色：过滤器 Filter（具体实现）——拦截过滤链上的一个环节。
 *
 * 类结构：
 * - 实现 Filter 接口，由过滤链 FilterChain 持有引用并依序调用；
 * - 与 DebugFilter、Target 协作：FilterChain 先执行本过滤器，再执行后续过滤器，
 *   全部通过后才把请求交给目标 Target，本过滤器是业务处理之前的安全防线。
 *
 * 设计思路：把"身份认证"这一横切关注点做成独立组件，认证逻辑只写一处，
 * 请求一律先过认证再谈业务，避免每个业务方法里重复编写校验代码。
 *
 * 适用场景：登录校验、权限检查、Token 鉴权（凭登录时发放的令牌验证身份）等请求前置校验；
 * 对应 Spring Security 的 UsernamePasswordAuthenticationFilter、Servlet 中自定义的认证 Filter。
 *
 * 通俗理解：机场安检通道——本过滤器是证件检查台：每位旅客（请求）过通道时先在这里验明身份
 * （认证），验不过的旅客当场拦下，到不了后面的关卡，更到不了登机口。
 */
public class AuthenticationFilter implements Filter {

    /**
     * 执行认证过滤：校验请求的访问权限（本演示仅输出日志模拟校验过程）
     * @param request 进入过滤链的请求内容
     */
    @Override
    public void execute(String request) {
        System.out.println("认证过滤器：校验请求 " + request + " 的访问权限");
    }
}
