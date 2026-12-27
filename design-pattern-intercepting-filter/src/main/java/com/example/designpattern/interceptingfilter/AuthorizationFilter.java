package com.example.designpattern.interceptingfilter;

/**
 * 【拦截过滤器模式】（Intercepting Filter，J2EE 模式）——授权过滤器：认证之后校验请求是否有权执行对应操作
 * 意图：校验请求是否有权执行对应操作（能做什么），与认证（你是谁）形成互补。
 * 角色：过滤器 Filter（具体实现）——拦截过滤链上的一个环节。
 *
 * 类结构：
 * - 实现 Filter 接口，由过滤链 FilterChain 持有引用并依序调用；
 * - 与 AuthenticationFilter、DebugFilter 并列，可被客户端按需插到链上任意位置（通常跟在认证过滤器之后），
 *   全部通过后才把请求交给目标 Target。
 *
 * 设计思路：把"权限检查"这一横切关注点做成独立过滤器，新增本类即可为任意链增加授权能力，
 * 链的增删组合完全由客户端配置，既有过滤器与目标代码零改动，
 * 体现拦截过滤器模式"过滤链可插拔增删"的核心价值。
 *
 * 适用场景：操作级权限校验（如只有管理员能删除数据）、接口鉴权、RBAC（基于角色的访问控制）等场景；
 * 对应 Spring Security 过滤器链中的 AuthorizationFilter / FilterSecurityInterceptor。
 *
 * 通俗理解：机场安检通道——本过滤器是登机牌查验台：证件检查台（认证）验明你是谁之后，
 * 这里再查你有没有买这趟航班的票（有无权限）；关卡可整条通道增删，旅客与登机口都不受影响。
 */
public class AuthorizationFilter implements Filter {

    /**
     * 执行授权过滤：校验请求是否具备执行对应操作的权限（本演示仅输出日志模拟校验过程）
     * @param request 进入过滤链的请求内容
     */
    @Override
    public void execute(String request) {
        System.out.println("授权过滤器：检查请求 " + request + " 的操作权限");
    }
}
