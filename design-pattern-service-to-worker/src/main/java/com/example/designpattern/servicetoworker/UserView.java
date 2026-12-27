package com.example.designpattern.servicetoworker;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)——用户页视图:只负责渲染,数据准备外包给助手。
 * <p>
 * 类结构:该用户页视图扮演"视图 View"角色,持有 UserHelper(视图助手)引用,
 *         由分派器路由后调用 render(),处于链路最末端。
 * <p>
 * 设计思路:视图退化为"纯展示"——渲染前先向助手要加工好的数据,拿到什么就显示什么,
 *         自己不解析参数、不算业务(与"分派视图"中视图自带处理形成对比);
 *         改页面样式只改本类,改业务规则只改助手,互不牵连。
 * <p>
 * 适用场景:页面需要复杂数据加工、且加工逻辑可能被多个页面复用时;
 *         对照 Thymeleaf/FreeMarker 模板思想:模板只写展示结构,数据进入模板前已由服务层准备好。
 * <p>
 * 通俗理解:相框——相框(视图)只负责装裱展示,照片由修图师(助手)在幕后修好递来,
 *         相框自己既不会冲印也不会修图。
 */
public class UserView {

    /** 视图助手:本视图的数据准备工作全部外包给它 */
    private UserHelper userHelper = new UserHelper();

    /**
     * 渲染用户页:先向助手要加工好的数据,再原样展示;
     * 本方法不写任何业务加工逻辑(视图只管展示,这是与分派视图的关键区别)。
     * @param request 本次请求(原样转交给助手,视图自己不解析参数)
     */
    public void render(Request request) {
        // 数据准备外包:视图向助手索取成品数据,拿到什么就展示什么
        String preparedData = userHelper.prepareData(request);
        System.out.println("  [用户页视图] 渲染页面(只做展示,业务加工全部在助手里完成)");
        System.out.println("  " + preparedData);
    }
}
