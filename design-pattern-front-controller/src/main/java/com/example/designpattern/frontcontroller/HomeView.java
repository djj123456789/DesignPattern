package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,前端控制器模式,J2EE 模式)——首页视图,展示首页内容。
 * <p>
 * 类结构:该首页视图在本模式中扮演"视图 View"角色,
 * 是 Dispatcher 可选路由的目标之一,
 * 只被 Dispatcher 调用,处于调用链最末端,不感知控制器与分发器的存在。
 * <p>
 * 设计思路:视图被拆成独立的极小类,只负责"渲染自身内容",
 * 不包含任何路由、认证、日志等控制逻辑——把视图与控制彻底分离,
 * 便于单独替换或扩展某个页面而不影响路由框架。
 * <p>
 * 适用场景:页面对应独立视图组件、由统一框架路由到具体视图时;
 * 对应实际框架中的 JSP/Thymeleaf 模板、Spring MVC 的 View 接口实现等。
 * <p>
 * 通俗理解:酒店的大堂吧(部门之一)——客人被指路员领到门口,
 *         它就只管接待(渲染自己的页面),
 *         至于客人是怎么来的、登记过没有,一概不问。
 */
public class HomeView {

    /**
     * 首页展示入口:输出首页内容,模拟一次页面渲染。
     */
    public void show() {
        System.out.println("显示首页（Home View）");
    }
}
