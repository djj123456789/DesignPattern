package com.example.designpattern.servicetoworker;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)——订单页视图:第二个"视图+助手"组合,同样只负责渲染。
 * <p>
 * 类结构:该订单页视图扮演"视图 View"角色,持有 OrderHelper(订单视图助手)引用,
 *         与 UserView 并列,是分派器路由的第二个目标。
 * <p>
 * 设计思路:复用同一套"前端控制器+分派器"组合套路,新增页面只需新增 视图+助手 一对类,
 *         并追加一条路由分支——组合套路对页面扩展是开放的;
 *         本视图与 UserView 同构:只展示、不加工。
 * <p>
 * 适用场景:同一系统内多个页面都采用"视图+助手"结构时;
 *         对照 Spring MVC 中多个 Controller 方法各自准备 Model 再跳转页面的写法。
 * <p>
 * 通俗理解:酒店里另一个部门——同样由指路员领客上门,部门内同样是"杂工备料、柜台展示"的分工。
 */
public class OrderView {

    /** 订单视图助手:本视图的数据准备工作全部外包给它 */
    private OrderHelper orderHelper = new OrderHelper();

    /**
     * 渲染订单页:先向助手要加工好的数据,再原样展示,自身不写任何加工逻辑。
     * @param request 本次请求(原样转交给助手,视图自己不解析参数)
     */
    public void render(Request request) {
        // 数据准备外包:视图向助手索取成品数据,拿到什么就展示什么
        String preparedData = orderHelper.prepareData(request);
        System.out.println("  [订单页视图] 渲染页面(只做展示,业务加工全部在助手里完成)");
        System.out.println("  " + preparedData);
    }
}
