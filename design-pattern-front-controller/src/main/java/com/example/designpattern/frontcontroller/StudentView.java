package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,前端控制器模式,J2EE 模式)——学生视图,展示学生页面内容。
 * <p>
 * 类结构:该学生视图在本模式中扮演"视图 View"角色,
 * 与 HomeView 并列作为 Dispatcher 可选路由的目标之一,
 * 只被 Dispatcher 调用,处于调用链最末端,不感知控制器与分发器的存在。
 * <p>
 * 设计思路:与 HomeView 结构相同、内容不同,
 * 体现"视图可自由增删替换而路由与控制逻辑不受影响"的扩展性:
 * 新增一个页面只需要新增一个这样的视图类并注册到分发器。
 * <p>
 * 适用场景:页面对应独立视图组件、由统一框架路由到具体视图时;
 * 对应实际框架中的 JSP/Thymeleaf 模板、Spring MVC 的 View 接口实现等。
 * <p>
 * 通俗理解:酒店的另一个部门(比如健身房)——和大堂吧各管各的,
 *         新增一个部门只要挂个牌子、再把指路员的路标更新一下即可,
 *         大堂前台和指路员的规则都不用改。
 */
public class StudentView {

    /**
     * 学生页展示入口:输出学生页面内容,模拟一次页面渲染。
     */
    public void show() {
        System.out.println("显示学生页面（Student View）");
    }
}
