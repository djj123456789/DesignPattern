package com.example.designpattern.interceptingfilter;

/**
 * 【拦截过滤器模式】（Intercepting Filter，J2EE 模式；拦截：在请求到达真正处理者之前先过一遍检查）——过滤器接口（接口：约定类必须提供哪些方法的合同）：定义请求（客户端发给服务器的一次调用）预处理/后处理的统一契约
 * 意图：定义请求预处理契约，过滤链（把多个过滤器串成流水线、按顺序依次执行）上的每个环节都实现它。
 * 角色：过滤器接口 Filter——所有具体过滤器的统一抽象。
 *
 * 类结构：
 * - 本接口是整条过滤链的"零件"规格，具体过滤器 AuthenticationFilter、DebugFilter 实现它；
 * - 过滤链 FilterChain 持有 List&lt;Filter&gt; 引用并依序调用 execute，
 *   本接口处于"客户端 → 过滤链 → 过滤器 → 目标 Target（请求真正要到达的业务处理对象）"请求链路的前置处理层。
 *
 * 设计思路：把认证、日志等横切关注点从业务代码中剥离成可插拔组件（组件像插件一样随时可装上、可拆下），
 * 新增/移除一项预处理能力只需增删一个过滤器实现，目标业务逻辑零改动，
 * 解决"预处理逻辑散落并耦合在业务层、难以统一维护"的痛点。
 *
 * 适用场景：任何需要对请求做统一前置处理的场合；
 * 对应 Servlet Filter 接口、Spring MVC 的 HandlerInterceptor、Spring Security 过滤器链中的 Filter。
 *
 * 通俗理解：机场安检通道——本接口是安检关卡的统一标准，规定每个关卡都必须具备"检查"这个动作
 * （execute 方法）；证件检查台（AuthenticationFilter）、安检记录仪（DebugFilter）等具体关卡
 * 都照这个标准打造，整条安检通道才能把它们当成同类关卡串起来、按顺序挨个检查旅客（请求）。
 */
public interface Filter {

    /**
     * 对请求执行过滤处理（预处理/后处理），由过滤链 FilterChain 在链上依序调用
     * @param request 进入过滤链的请求内容（字符串模拟）
     */
    void execute(String request);
}
