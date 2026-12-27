package com.example.designpattern.pagecontroller;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)——关于页控制器:演示"新增一个页面"只需新增一个控制器类。
 * <p>
 * 类结构:该关于页控制器扮演"页面控制器 Page Controller"角色,实现 PageController 接口,
 *         是演示中第三个页面控制器,与 url "/about" 一一映射。
 * <p>
 * 设计思路:新增页面 = 新写一个控制器类 + 在注册表 register 一行,
 *         既有控制器与注册表代码零改动——对扩展开放、对修改封闭(开闭原则);
 *         真实框架(Spring MVC)中这一步等价于新增一个 @Controller 类,既有代码同样零改动。
 * <p>
 * 适用场景:网站持续新增独立页面时;
 *         对照 Spring MVC 中为每个页面模块新增 @Controller 类的做法。
 * <p>
 * 通俗理解:医院新开的皮肤科——新窗口(新控制器)开张,导览表加一行(注册一行),
 *         内科骨科等老窗口照常营业,谁也不受影响。
 */
public class AboutPageController implements PageController {

    /**
     * 处理关于页请求:本页面专属逻辑(模拟读取站点介绍并组装响应)。
     * @param request 本次请求(关于页不依赖参数)
     * @return 关于页响应文本
     */
    @Override
    public String process(Request request) {
        System.out.println("  [关于页控制器] 执行 /about 页面逻辑:读取站点介绍...(模拟)");
        return "[响应] 关于我们:DesignPattern 教学项目,讲解 GoF 23 + J2EE 8 种设计模式";
    }
}
