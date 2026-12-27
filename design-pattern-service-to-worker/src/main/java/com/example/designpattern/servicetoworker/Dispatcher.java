package com.example.designpattern.servicetoworker;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)——分派器:按 url 选择视图并触发渲染。
 * <p>
 * 类结构:该分派器扮演"分派器 Dispatcher"角色,
 *         持有 UserView 与 OrderView 两个视图对象,
 *         位于前端控制器与视图之间,只被 FrontServlet 调用。
 * <p>
 * 设计思路:把"请求到视图"的路由规则独立成类,前端控制器负责公共处理、分派器负责路由决策;
 *         新增页面时只需新增"视图+助手"一对类,并在此追加一条路由分支,
 *         前端控制器与既有页面保持稳定。
 * <p>
 * 适用场景:请求类型与视图存在映射关系、且映射可能变化时;
 *         对照 Spring MVC 的 HandlerMapping 与 ViewResolver、前端路由库(Vue Router、React Router)。
 * <p>
 * 通俗理解:酒店大堂的指路员——前台办完手续后把客人交给他,
 *         他说"住店去 3 楼、吃饭去 2 楼"(按 url 路由到对应视图);
 *         来了一伙没预约的(未知请求),他就礼貌地告知"查无此服务"。
 */
public class Dispatcher {

    /** 两个候选视图:预先创建好,分发时直接调用,模拟路由表中的目标处理器 */
    private UserView userView = new UserView();
    private OrderView orderView = new OrderView();

    /**
     * 分发请求:按 url 匹配目标视图并调用其 render();无匹配时输出错误页,模拟 404。
     * @param request 本次请求(只用其 url 做路由决策)
     */
    public void dispatch(Request request) {
        if ("/user".equals(request.getUrl())) {
            System.out.println("[分派器] url=" + request.getUrl() + " → 路由到 UserView");
            userView.render(request);
        } else if ("/order".equals(request.getUrl())) {
            System.out.println("[分派器] url=" + request.getUrl() + " → 路由到 OrderView");
            orderView.render(request);
        } else {
            System.out.println("[分派器] 错误页面:未知 url=" + request.getUrl() + ",无法路由");
        }
    }
}
