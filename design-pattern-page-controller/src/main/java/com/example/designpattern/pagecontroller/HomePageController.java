package com.example.designpattern.pagecontroller;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)——首页控制器:处理 "/home" 页面的全部逻辑。
 * <p>
 * 类结构:该首页控制器扮演"页面控制器 Page Controller"角色,实现 PageController 接口,
 *         与 url "/home" 一一映射,由注册表按 url 找到并调用。
 * <p>
 * 设计思路:首页要查什么数据、拼什么响应,全部内聚在本类,
 *         改首页只动这一个类,不影响商品页——页面之间高度解耦(解耦:互不依赖对方的内部细节)。
 * <p>
 * 适用场景:每个页面逻辑独立、不需要共享公共处理时;
 *         对照 Spring MVC 中一个 @Controller 类对应一个页面模块的写法。
 * <p>
 * 通俗理解:内科窗口——只管内科的挂号问诊(首页逻辑),骨科的事(其他页面)一概不沾。
 */
public class HomePageController implements PageController {

    /**
     * 处理首页请求:本页面专属逻辑(模拟查询首页数据并组装响应)。
     * @param request 本次请求(首页不依赖参数,演示中仅打印其 url)
     * @return 首页响应文本
     */
    @Override
    public String process(Request request) {
        System.out.println("  [首页控制器] 执行 /home 页面逻辑:查询公告、热门商品...(模拟)");
        return "[响应] 首页:欢迎回来!今日公告:全场满 1000 减 100";
    }
}
