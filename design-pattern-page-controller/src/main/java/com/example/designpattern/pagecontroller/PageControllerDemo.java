package com.example.designpattern.pagecontroller;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)模式演示:每页一控制器,url 与控制器一一映射。
 * <p>
 * 类结构:本演示类作为程序入口(客户端 Client 角色),装配 PageRegistry(注册表)并注册三个页面控制器,
 *         按 url 解析控制器处理请求。
 * <p>
 * 设计思路:先演示 首页/商品页 两个控制器的正常处理与参数传递;
 *         再演示新增 关于页 只需"新增控制器类+注册一行"(开闭原则);
 *         随后演示未注册 url 的 404 兜底;
 *         最后与前端控制器(单入口)对比:本模式多入口、逻辑内聚但公共逻辑易重复。
 * <p>
 * 适用场景:对照 Spring MVC 早期的 MultiActionController(一个控制器类处理一个模块多个页面请求的早期思想)。
 * <p>
 * 通俗理解:每个科室独立挂号窗口——各窗口(页面控制器)管各自业务,导览表(注册表)负责指路;
 *         新科室开张只加窗口和一行导览,别的窗口不受影响。
 * <p>
 * 运行方式:java com.example.designpattern.pagecontroller.PageControllerDemo
 */
public class PageControllerDemo {

    /**
     * 程序入口:演示页面控制器的注册、解析、处理与扩展。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 页面控制器（Page Controller）演示 ==========");

        // 1. 装配注册表
        //    演示特征:url 与控制器一一映射,注册表集中管理映射关系
        System.out.println("--- 1. 装配页面注册表(注册两个页面控制器) ---");
        PageRegistry registry = new PageRegistry();
        registry.register("/home", new HomePageController());
        registry.register("/product", new ProductPageController());

        // 2. 请求 /home
        //    演示特征:按 url 找到对应控制器并处理——每页一控制器,逻辑内聚、简单直观
        System.out.println("--- 2. 请求 /home:首页控制器处理 ---");
        Request homeRequest = new Request("/home", new LinkedHashMap<String, String>());
        System.out.println("  [客户端] 请求 url=" + homeRequest.getUrl());
        System.out.println("  " + registry.resolve(homeRequest.getUrl()).process(homeRequest));

        // 3. 请求 /product?id=5
        //    演示特征:请求参数随 Request 传入控制器,控制器按参数走不同分支(详情/列表)
        System.out.println("--- 3. 请求 /product?id=5:商品页控制器处理(带参数) ---");
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("id", "5");
        Request productRequest = new Request("/product", params);
        System.out.println("  [客户端] 请求 url=" + productRequest.getUrl() + " 参数=" + productRequest.getParams());
        System.out.println("  " + registry.resolve(productRequest.getUrl()).process(productRequest));

        // 4. 新增页面:注册第三控制器
        //    演示特征:新增页面只需 实现一个控制器类 + register 一行,
        //    既有控制器与注册表零改动(开闭原则:对扩展开放、对修改封闭)
        System.out.println("--- 4. 新增 /about 页面:只需注册一行 ---");
        registry.register("/about", new AboutPageController());
        Request aboutRequest = new Request("/about", new LinkedHashMap<String, String>());
        System.out.println("  [客户端] 请求 url=" + aboutRequest.getUrl());
        System.out.println("  " + registry.resolve(aboutRequest.getUrl()).process(aboutRequest));

        // 5. 未注册 url 兜底
        //    演示特征:注册表解析不到控制器时返回 null,调用方做 404 兜底
        System.out.println("--- 5. 未注册 url 的 404 兜底 ---");
        Request unknownRequest = new Request("/none", new LinkedHashMap<String, String>());
        PageController controller = registry.resolve(unknownRequest.getUrl());
        if (controller == null) {
            System.out.println("  [客户端] 404:url=" + unknownRequest.getUrl() + " 未注册任何页面控制器");
        }

        // 6. 与前端控制器(Front Controller)对比
        //    演示特征辨析:页面控制器=多入口,每页独立、逻辑内聚,但日志/认证等公共逻辑
        //    要在每个控制器里重复;前端控制器=单入口,公共逻辑集中一处,页面逻辑再分发
        System.out.println("--- 6. 与前端控制器(Front Controller)的对比 ---");
        System.out.println("  页面控制器(多入口):每个 url 直达自己的控制器,简单直观、逻辑内聚;");
        System.out.println("    代价:日志/认证等公共逻辑要在每个控制器里各写一遍,易重复不一致;");
        System.out.println("  前端控制器(单入口):所有请求先过唯一入口做公共处理,再分发到具体页面;");
        System.out.println("  框架对照:Spring MVC 早期的 MultiActionController 类似多方法集中处理,后续演化为按方法映射。");

        System.out.println("==================================================");
    }
}
