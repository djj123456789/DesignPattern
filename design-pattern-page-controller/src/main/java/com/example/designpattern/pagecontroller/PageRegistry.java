package com.example.designpattern.pagecontroller;

import java.util.HashMap;
import java.util.Map;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)——页面注册表:维护 url 与页面控制器的一一映射。
 * <p>
 * 类结构:该注册表扮演"注册表 Registry"角色,持有 Map&lt;String, PageController&gt;,
 *         是 url 到页面控制器的映射中心,客户端通过它按 url 找到对应控制器。
 * <p>
 * 设计思路:把 url 与控制器的一一映射集中管理——新增页面只需实现一个控制器类 + register 一行,
 *         既有控制器与注册表代码零改动(开闭原则);
 *         与前端控制器(单入口)相比,本模式是多入口:每个页面控制器独立、互不牵连。
 * <p>
 * 适用场景:页面数量可预期、按 url 直接映射控制器的 Web 场景;
 *         对照 Spring MVC 的 HandlerMapping(把 url 映射到处理器方法)。
 * <p>
 * 通俗理解:科室导览表——表上写着"几号窗口看什么科"(url → 控制器),
 *         新科室开张只需在表上加一行,老窗口照常营业。
 */
public class PageRegistry {

    /** 注册表:url → 页面控制器 的一一映射 */
    private final Map<String, PageController> controllers = new HashMap<String, PageController>();

    /**
     * 注册页面控制器:建立 url 与控制器的一一映射关系。
     * @param url 页面路径,如 "/home"
     * @param controller 处理该页面的控制器
     */
    public void register(String url, PageController controller) {
        controllers.put(url, controller);
    }

    /**
     * 按 url 解析页面控制器:找不到时返回 null(由调用方做 404 兜底)。
     * @param url 页面路径
     * @return 对应的页面控制器;未注册时为 null
     */
    public PageController resolve(String url) {
        return controllers.get(url);
    }
}
