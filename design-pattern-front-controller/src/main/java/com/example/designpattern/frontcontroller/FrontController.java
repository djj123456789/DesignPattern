package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,J2EE 模式)——前端控制器,所有请求的统一入口。
 * <p>
 * 类结构:该前端控制器在本模式中扮演核心角色"前端控制器 FrontController",
 * 持有 Dispatcher(分发器)引用,是外部请求进入系统的第一道关卡,
 * 位于"客户端 → 前端控制器 → 分发器 → 视图"调用链的最前端。
 * <p>
 * 设计思路:把认证、日志等所有请求都要做的公共处理集中到唯一入口,
 * 避免每个视图各自重复这些逻辑(重复代码与不一致的风险);
 * 通过后再把路由职责转交给独立的 Dispatcher,自身不关心具体视图,
 * 解决"公共逻辑散落各处、请求入口多而难管控"的痛点。
 * <p>
 * 适用场景:Web 应用中需要统一处理认证、日志、编码、权限等横切关注点时;
 * 对应实际框架中的 Spring MVC 的 DispatcherServlet、Struts 的 ActionServlet、
 * J2EE 中的前端控制器 Servlet 等。
 * <p>
 * 通俗理解:酒店大堂前台——所有客人进门都先到前台(唯一入口),
 *         前台先统一登记、核对身份(日志、认证),再告诉你去几楼找哪个部门(交给分发器);
 *         客人不用自己满楼找,酒店也能保证每位客人都被登记过。
 */
public class FrontController {

    /** 分发器:负责请求路由,前端控制器自身不处理具体页面逻辑 */
    private Dispatcher dispatcher = new Dispatcher();

    /**
     * 请求认证:模拟校验身份,失败则拒绝。
     * 认证逻辑被集中在这里,意味着所有请求都会且只会执行这一份校验代码。
     * @return 认证是否通过(演示中恒为 true,真实场景会校验会话/令牌等)
     */
    private boolean isAuthenticated() {
        System.out.println("用户身份认证通过");
        return true;
    }

    /**
     * 请求日志:记录本次请求。
     * 日志同样被集中到统一入口,保证每个请求都有且仅有一条入口日志。
     * @param request 请求类型字符串
     */
    private void trackRequest(String request) {
        System.out.println("记录请求日志：" + request);
    }

    /**
     * 统一分发入口:先记日志、再认证、最后交给分发器路由,
     * 三步顺序体现了"公共处理在前、业务路由在后"的管道式设计。
     * @param request 请求类型(HOME / STUDENT / 其他非法请求)
     */
    public void dispatchRequest(String request) {
        trackRequest(request);
        if (isAuthenticated()) {
            dispatcher.dispatch(request);
        }
    }
}
