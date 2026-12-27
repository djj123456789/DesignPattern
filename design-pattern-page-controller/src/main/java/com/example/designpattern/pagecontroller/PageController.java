package com.example.designpattern.pagecontroller;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)——页面控制器接口:每个页面对应一个实现类,统一处理动作。
 * <p>
 * 类结构:该接口扮演"页面控制器 Page Controller"角色,
 *         HomePageController、ProductPageController 等实现它,
 *         注册表 PageRegistry 只面向该接口编程,不关心具体页面。
 * <p>
 * 设计思路:把"处理一个页面请求"统一为一个接口方法 process(Request)→响应字符串,
 *         每个页面控制器只内聚自己页面的逻辑(取数据、拼响应),
 *         页面之间互不干扰——这是"多入口"设计:每个 url 有独立的控制器入口。
 * <p>
 * 适用场景:页面数量不多、每个页面逻辑独立且简单的 Web 场景;
 *         对照 Spring MVC 早期的 MultiActionController(一个控制器类处理一个模块多个页面请求的早期思想)。
 * <p>
 * 通俗理解:每个科室独立挂号窗口——每个窗口(页面控制器)只管自己科室(页面)的业务,
 *         病人按科室名找窗口,窗口之间互不打听。
 */
public interface PageController {

    /**
     * 处理本页面对应的请求:完成本页面的数据准备与响应组装。
     * @param request 本次请求(控制器从中读取 url 与参数)
     * @return 渲染好的页面响应字符串
     */
    String process(Request request);
}
