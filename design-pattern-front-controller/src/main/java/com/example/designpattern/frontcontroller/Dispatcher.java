package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,前端控制器模式,J2EE 模式)——分发器,按请求类型路由到对应视图。
 * <p>
 * 类结构:该分发器在本模式中扮演"调度器 Dispatcher"角色,
 * 持有 HomeView 与 StudentView 两个视图对象,
 * 只被 FrontController 调用,位于前端控制器与具体视图之间。
 * <p>
 * 设计思路:把"请求到视图"的路由规则从控制器中剥离出来独立成类,
 * 前端控制器负责公共处理、分发器负责路由决策,各司其职;
 * 新增视图时只需改分发器一处,前端控制器保持稳定,符合单一职责与开闭原则。
 * <p>
 * 适用场景:请求类型与视图存在映射关系、且映射可能频繁变化时;
 * 对应实际框架中 Spring MVC 的 HandlerMapping 与 ViewResolver、
 * 前端路由库(Vue Router、React Router)等路由机制。
 * <p>
 * 通俗理解:酒店大堂的指路员——前台办完手续后把客人交给他,
 *         他说"住店去 3 楼、吃饭去 2 楼"(按请求类型路由到对应视图);
 *         来了一伙没预约的(未知请求),他就礼貌地告知"查无此服务"。
 */
public class Dispatcher {

    /** 两个候选视图:预先创建好,分发时直接调用,模拟路由表中的目标处理器 */
    private HomeView homeView = new HomeView();
    private StudentView studentView = new StudentView();

    /**
     * 根据请求类型分发给不同视图:忽略大小写匹配请求类型,
     * 无法匹配时给出错误提示,模拟 404 错误页。
     * @param request 请求类型(HOME / STUDENT / 其他非法请求)
     */
    public void dispatch(String request) {
        if ("HOME".equalsIgnoreCase(request)) {
            homeView.show();
        } else if ("STUDENT".equalsIgnoreCase(request)) {
            studentView.show();
        } else {
            System.out.println("错误页面：未知请求 " + request + "，无法路由");
        }
    }
}
