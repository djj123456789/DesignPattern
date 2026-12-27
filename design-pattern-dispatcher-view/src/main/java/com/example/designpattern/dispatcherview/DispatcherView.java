package com.example.designpattern.dispatcherview;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)——分派器(变体一:if/else 路由):按 url 选择对应视图并触发渲染。
 * <p>
 * 类结构:该分派器扮演"分发器 Dispatcher"角色,持有 UserView 与 OrderView 两个具体视图;
 *         位于"客户端 → 分派器 → 视图"调用链中间,只面向 View 接口编程。
 * <p>
 * 设计思路:把"url 到视图"的路由规则集中在一处,视图自带数据准备,
 *         因此分发器只做"选视图 + 调 render"两步,不参与任何数据加工;
 *         变体一用 if/else 逐条判断路由规则,页面少时直观,页面多时分支会越来越长(与变体二注册表方式对比)。
 * <p>
 * 适用场景:页面数量少而固定的场景;
 *         对照 Spring MVC 中按 url 映射 Controller 的早期简化写法(正式框架用 ViewResolver 统一解析)。
 * <p>
 * 通俗理解:小诊所的分诊台——墙上贴着两三个科室(if/else 路由表),
 *         病人报科室名,分诊台指到对应诊室;科室多了,墙上的纸条就越贴越长。
 */
public class DispatcherView {

    /** 两个候选视图:路由的目标,分发器对它们的共同身份是 View 接口 */
    private UserView userView = new UserView();
    private OrderView orderView = new OrderView();

    /**
     * 分发请求:先按 url 解析出目标视图,再调用其 render() 渲染;
     * url 无对应视图时输出 404 提示(兜底:处理不了的请求也给出明确回应)。
     * @param request 本次请求(分发器只用其 url 做路由决策)
     */
    public void dispatch(Request request) {
        View view = resolve(request.getUrl());
        if (view == null) {
            System.out.println("  [分派器] 404:找不到 url=" + request.getUrl() + " 对应的视图");
            return;
        }
        System.out.println("  [分派器] url=" + request.getUrl() + " → 路由到 " + view.getClass().getSimpleName());
        view.render(request);
    }

    /**
     * 按 url 解析视图:变体一的实现——if/else 逐条匹配路由规则。
     * 为什么私有:路由规则是分发器内部细节,调用方只需 dispatch 即可。
     * @param url 请求路径
     * @return 匹配的视图;无匹配时为 null(由 dispatch 兜底为 404)
     */
    private View resolve(String url) {
        if ("/user".equals(url)) {
            return userView;
        }
        if ("/order".equals(url)) {
            return orderView;
        }
        return null;
    }
}
