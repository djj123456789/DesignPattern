package com.example.designpattern.interceptingfilter;

import java.util.ArrayList;
import java.util.List;

/**
 * 【拦截过滤器模式】（Intercepting Filter，J2EE 模式）——过滤链：按序串联所有过滤器并把请求最终交给目标
 * 意图：按添加顺序依次执行所有过滤器，最后把请求交给目标处理器。
 * 角色：过滤链 FilterChain——持有过滤器列表与目标引用，是链路的中枢。
 *
 * 类结构：
 * - 持有 List&lt;Filter&gt; 过滤器列表与目标 Target 的引用；
 * - 由客户端（演示类）组装：先 addFilter 添加过滤器、setTarget 指定终点，再调用本类的 execute 发起请求；
 *   位于"客户端 → 过滤链 → 过滤器 → 目标"链路的中枢。
 *
 * 设计思路：把多个独立过滤器组合成一条有序流水线，顺序与组合方式由客户端灵活配置，
 * 而不是硬编码在业务代码里；请求必须依次通过整条链才能到达目标，
 * 实现"集中式请求预处理"——预处理逻辑一处配置、全程生效。
 *
 * 适用场景：需要按顺序叠加多个前置处理步骤的场合；
 * 对应 Servlet 的 FilterChain（doFilter 链）、Spring Security 的 SecurityFilterChain、Netty 的 ChannelPipeline。
 *
 * 通俗理解：机场安检通道——本类就是整条安检通道本身：把证件检查台、安检记录仪等关卡（过滤器）
 * 按登记顺序串成一条流水线，旅客（请求）必须按这个固定顺序挨个过关，全过才放行到登机口（目标）。
 */
public class FilterChain {

    /** 过滤器列表：保持添加顺序 */
    private List<Filter> filters = new ArrayList<Filter>();

    /** 目标处理器：过滤链的最终业务落脚点 */
    private Target target;

    /**
     * 追加一个过滤器到链尾：链的组成由客户端按需配置，体现可插拔性
     * @param filter 要加入链尾的过滤器
     */
    public void addFilter(Filter filter) {
        filters.add(filter);
    }

    /**
     * 设置目标处理器：过滤链的终点，所有过滤器通过后才轮到它执行业务
     * @param target 目标处理器
     */
    public void setTarget(Target target) {
        this.target = target;
    }

    /**
     * 依次执行全部过滤器，最后调用目标处理器处理业务
     * @param request 进入过滤链的请求内容
     */
    public void execute(String request) {
        // 按添加顺序逐个执行过滤器（认证→日志），形成有序的预处理流水线
        for (Filter filter : filters) {
            filter.execute(request);
        }
        // 全部过滤器通过后才放行到目标：保证任何请求都无法绕过前置处理
        target.execute(request);
    }
}
