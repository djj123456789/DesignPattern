package com.example.designpattern.dispatcherview;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)——视图接口:所有具体视图的统一入口,负责渲染一个页面。
 * <p>
 * 类结构:该接口扮演"视图 View"角色,是本模式的核心抽象;
 *         UserView、OrderView 等具体视图实现它,分发器只面向该接口编程,
 *         不关心具体是哪个视图。
 * <p>
 * 设计思路:用接口统一"渲染"这一动作,分发器与具体页面解耦(解耦:互不依赖对方的内部细节);
 *         新增页面只需新写一个实现类并注册到分发器,分发器代码结构不变。
 * <p>
 * 适用场景:页面类型多、且页面可能不断增删的 Web 场景;
 *         对照 Spring MVC 的 View 接口(InternalResourceView、ThymeleafView 等都是其实现)。
 * <p>
 * 通俗理解:诊室的统一接诊窗口——不管来的是什么科的病人,窗口都是同一套"接诊(render)"流程,
 *         分诊台(分发器)只认"窗口"这个身份,不必认识每个医生。
 */
public interface View {

    /**
     * 渲染本视图对应的页面:由各实现类自带数据准备与展示逻辑。
     * @param request 本次请求(视图从中读取 url 与参数来准备数据)
     */
    void render(Request request);
}
