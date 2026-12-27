package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,J2EE 模式)模式演示:
 * 三类请求全部先过统一入口再分发。
 * <p>
 * 类结构:本演示类作为程序入口,直接创建并调用 FrontController,
 * 模拟"客户端/浏览器发出请求"的角色,演示"客户端 → 前端控制器 → 分发器 → 视图"完整链路。
 * <p>
 * 设计思路:通过 HOME、STUDENT、UNKNOWN 三类请求(含非法请求),
 * 一次性演示统一入口的公共处理(日志、认证)与分发器路由(含错误兜底)两种能力,
 * 突出"所有请求必经一个入口"的集中控制特征。
 * <p>
 * 适用场景:对应实际 Web 应用中用户访问不同 URL 的流程;
 * 类似 Spring MVC 中所有请求先进入 DispatcherServlet 再分发到 Controller 的过程。
 * <p>
 * 通俗理解:一位客人连提三种需求——"看首页"、"看学生页"、"看不存在的页面":
 *         每次都先到酒店大堂前台(前端控制器)登记,
 *         再被指路员分派到对应部门,找不到部门时得到一句礼貌的"查无此服务"。
 * <p>
 * 运行方式:java com.example.designpattern.frontcontroller.FrontControllerDemo
 */
public class FrontControllerDemo {

    /**
     * 程序入口:按步骤演示前端控制器模式的统一入口与路由分发。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 前端控制器（Front Controller）演示 ==========");

        // 统一入口:所有请求都必须经过前端控制器——这是本模式最核心的结构特征
        FrontController frontController = new FrontController();

        // 请求 HOME:展示"日志 → 认证 → 路由到首页视图"的完整处理管线
        System.out.println("[请求：HOME]");
        frontController.dispatchRequest("HOME");

        // 请求 STUDENT:同一入口把请求路由到学生视图,证明入口对各类请求是通用的
        System.out.println("[请求：STUDENT]");
        frontController.dispatchRequest("STUDENT");

        // 非法请求 UNKNOWN:分发器无法匹配时输出错误页,展示路由兜底能力
        System.out.println("[非法请求：UNKNOWN]");
        frontController.dispatchRequest("UNKNOWN");

        // 4.【新增演示】新增关于页:只需新增 AboutView 视图类与 ExtendedDispatcher 路由分支,
        // 原有 FrontController、Dispatcher、HomeView、StudentView 等类零改动——
        // 演示"新页面只需加视图+路由",前端控制器统一入口照旧
        System.out.println("[请求：ABOUT（新增页面）]");
        new ExtendedDispatcher().dispatch("ABOUT");

        // 5.【新增演示】扩展后的路由与原路由并存:老请求仍能正常分发,
        // 证明新增页面不影响既有路由(路由表可增量扩展、可自由增删)
        System.out.println("[请求：STUDENT（验证原路由不受影响）]");
        new ExtendedDispatcher().dispatch("STUDENT");

        System.out.println("==================================================");
    }
}
