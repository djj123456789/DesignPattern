package com.example.designpattern.interceptingfilter;

/**
 * 【拦截过滤器模式】（Intercepting Filter，J2EE 模式）模式演示：请求依次过认证→日志过滤链后才进入业务处理
 * 意图：演示"客户端只与过滤链打交道、预处理逻辑对客户端透明（客户端感知不到、无需关心）"的完整流程。
 *
 * 类结构：
 * - 角色：客户端 Client（演示入口）——组装 FilterChain（添加 AuthenticationFilter、DebugFilter），
 *   设置终点 Target 并发起请求；目标处理器 Target 由同包独立类 Target 承担（角色见其类注释）。
 *
 * 设计思路：客户端只需关心"把请求交给链"，无需知道链上有哪些过滤器、各自做了什么，
 * 增删过滤器不影响客户端代码，体现拦截过滤器模式的核心价值——关注点分离与可插拔。
 *
 * 适用场景：Web 应用中请求进入 Servlet/Controller 前需要统一做鉴权、日志、编码转换、性能统计等处理的场景。
 * 通俗理解：机场安检通道——旅客（请求）必须依次通过安检、验票等关卡（过滤器），
 * 全部通过后才能到达登机口（目标处理器）；关卡增删改，旅客的行程都不受影响。
 * 运行方式：java com.example.designpattern.interceptingfilter.InterceptingFilterDemo
 */
public class InterceptingFilterDemo {

    /**
     * 程序入口：演示请求必须依次通过"认证→日志"整条过滤链后，才能进入目标处理器
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 拦截过滤器（Intercepting Filter）演示 ==========");

        // 1. 构建过滤链：先认证、再调试日志（链的组成完全由客户端配置，体现可插拔性）
        FilterChain chain = new FilterChain();
        chain.addFilter(new AuthenticationFilter());
        chain.addFilter(new DebugFilter());

        // 2. 设置过滤链终点：目标处理器（全部过滤器通过后才轮到它执行业务）
        chain.setTarget(new Target());

        // 3. 客户端只向链发起一次调用，即可依次触发认证与日志两个前置过滤器，体现"集中式预处理"
        System.out.println("[客户端请求：查询用户列表]");
        chain.execute("查询用户列表");

        // 4.【新增演示】新增授权过滤器:AuthorizationFilter 是独立新类,
        // 在已有链尾追加即可让后续请求多过一道权限检查,无需改动任何既有过滤器与目标——
        // 演示"过滤链可插拔增删"之"增"(链的组成完全由客户端按需配置)
        System.out.println("[客户端请求：删除用户（链上新增授权过滤器）]");
        chain.addFilter(new AuthorizationFilter());
        chain.execute("删除用户");

        // 5.【新增演示】新链自由组合:只用授权过滤器搭一条全新过滤链(不挂认证与调试过滤器),
        // 演示"过滤链可插拔增删"之"减/重组"——同一批过滤器可任意组合成不同链路,过滤器本身零改动
        System.out.println("[客户端请求：查询公开信息（仅授权过滤器的新链）]");
        FilterChain authOnlyChain = new FilterChain();
        authOnlyChain.addFilter(new AuthorizationFilter());
        authOnlyChain.setTarget(new Target());
        authOnlyChain.execute("查询公开信息");

        System.out.println("==================================================");
    }
}
