package com.example.designpattern.servicetoworker;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)——前端控制器:所有请求的统一入口,先公共处理再交分派器。
 * <p>
 * 类结构:该前端控制器扮演"前端控制器 Front Controller"角色,
 *         持有 Dispatcher(分派器)引用,是"请求 → 前端控制器 → 分派器 → 视图(助手)"链路的起点。
 * <p>
 * 设计思路:服务到工作者是"前端控制器 + 分派器 + 视图助手"三个模式的组合套路,
 *         前端控制器负责认证、日志等所有请求都要做的公共处理,
 *         让公共逻辑只有一份,而不是散落在每个页面入口里;
 *         路由与数据加工分别交给分派器与助手,三部分各司其职。
 * <p>
 * 适用场景:Web 应用需要统一处理日志、认证、编码、权限时;
 *         对照 Spring MVC 的 DispatcherServlet(所有请求先过它再做分发)。
 * <p>
 * 通俗理解:酒店大堂前台——客人进门统一登记、核对身份(公共处理),
 *         再把客人交给指路员(分派器)领去对应部门,保证每位客人都被登记过。
 */
public class FrontServlet {

    /** 分派器:前端控制器把路由职责转交给它,自身不关心具体页面 */
    private Dispatcher dispatcher = new Dispatcher();

    /**
     * 处理请求:先记日志、再认证,通过后交给分派器路由,
     * 体现"公共处理在前、业务路由在后"的管道式设计。
     * @param request 本次请求(前端控制器只做公共处理,路由交给分派器)
     */
    public void service(Request request) {
        System.out.println("[前端控制器] 记录请求日志:url=" + request.getUrl());
        System.out.println("[前端控制器] 身份认证通过(模拟)");
        dispatcher.dispatch(request);
    }
}
