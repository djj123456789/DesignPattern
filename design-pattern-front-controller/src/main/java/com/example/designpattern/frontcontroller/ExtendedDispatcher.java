package com.example.designpattern.frontcontroller;

/**
 * 【前端控制器】(Front Controller,前端控制器模式,J2EE 模式)——扩展分发器,在原路由规则上追加 ABOUT 关于页分支。
 * <p>
 * 类结构:该扩展分发器在本模式中扮演"调度器 Dispatcher"的扩展角色,
 * 继承 Dispatcher 并重写 dispatch() 方法,额外持有 AboutView 视图对象,
 * 与原分发器并列存在于路由层,只被需要支持新页面的调用方使用。
 * <p>
 * 设计思路:通过继承而非修改原类来扩展路由表——新增 "ABOUT" 分支后,
 * 原有 HOME/STUDENT 分支与错误兜底仍委托 super 处理,Dispatcher 原类一行未改,
 * 体现了"对扩展开放、对修改封闭"的开闭原则;
 * 真实框架(Spring MVC)中这一步等价于新增一个 @Controller 方法与视图模板,统一入口 DispatcherServlet 自动生效。
 * <p>
 * 适用场景:请求类型与视图的映射需要持续增加、而既有路由与调用方必须保持稳定时;
 * 对应实际框架中新增 HandlerMapping 映射、前端路由库(Vue Router、React Router)追加一条路由规则。
 * <p>
 * 通俗理解:指路员的路标"增补牌"——老路标(原路由规则)照旧指路,
 * 新开的咨询台只在增补牌上登记,问路时先看增补牌、没有再去查老路标,
 * 老路标一个字都不用改。
 */
public class ExtendedDispatcher extends Dispatcher {

    /** 新增的关于页视图:扩展路由的新目标,原分发器中的两个视图不受影响 */
    private AboutView aboutView = new AboutView();

    /**
     * 根据请求类型分发给不同视图:在原路由规则之上追加 ABOUT 分支,其余类型仍走原逻辑。
     * @param request 请求类型(HOME / STUDENT / ABOUT / 其他非法请求)
     */
    @Override
    public void dispatch(String request) {
        // 新增分支:请求为 ABOUT 时路由到新增的关于页视图,这是"新页面加路由"的唯一定位改动
        if ("ABOUT".equalsIgnoreCase(request)) {
            aboutView.show();
        } else {
            // 原有类型不变:其余请求全部委托父类原路由规则处理(含错误兜底),保证老行为一字不改
            super.dispatch(request);
        }
    }
}
