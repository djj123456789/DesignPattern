package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,前端控制器模式,J2EE 模式)——关于页视图,展示关于页内容。
 * <p>
 * 类结构:该关于页视图在本模式中扮演"视图 View"角色,
 * 与 HomeView、StudentView 并列,是 ExtendedDispatcher 新增路由的目标之一,
 * 只被分发器调用,处于调用链最末端,不感知控制器与分发器的存在。
 * <p>
 * 设计思路:演示"新页面只需加视图+路由"——新增一个页面时,
 * 只需新增本视图类并在分发器中追加一条路由分支(此处经 ExtendedDispatcher 继承扩展,
 * 原 Dispatcher 一字未改),前端控制器统一入口与既有视图零改动,
 * 体现视图可自由增删而路由与控制框架保持稳定的扩展性。
 * <p>
 * 适用场景:页面对应独立视图组件、由统一框架路由到具体视图时;
 * 对应实际框架中的 JSP/Thymeleaf 模板、Spring MVC 的 View 接口实现等。
 * <p>
 * 通俗理解:酒店新开的"咨询台"——与大堂吧(HomeView)、健身房(StudentView)各管各的,
 * 挂个牌子(新增视图)、指路员路标补一行(新增路由)即可营业,
 * 大堂前台(前端控制器)与指路员的旧路标(原路由)都不用改。
 */
public class AboutView {

    /**
     * 关于页展示入口:输出关于页内容,模拟一次页面渲染。
     */
    public void show() {
        System.out.println("显示关于页（About View）");
    }
}
