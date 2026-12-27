package com.example.designpattern.pagecontroller;

import java.util.HashMap;
import java.util.Map;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)——商品页控制器:处理 "/product" 页面的全部逻辑。
 * <p>
 * 类结构:该商品页控制器扮演"页面控制器 Page Controller"角色,实现 PageController 接口,
 *         与 url "/product" 一一映射,持有演示用商品表。
 * <p>
 * 设计思路:商品查询、参数分支(有 id 查详情/无 id 列列表)全部内聚在本类,
 *         与首页控制器的逻辑互不共享也互不影响;
 *         若商品页逻辑变复杂,也只膨胀本类,不会拖累其他页面。
 * <p>
 * 适用场景:页面逻辑独立且可预期时;
 *         对照 Spring MVC 中一个 @Controller 处理一个模块的请求(如 ProductController)。
 * <p>
 * 通俗理解:骨科窗口——病人拿的号单上写没写"id"(参数),窗口按单子决定
 *         给看具体病情(详情)还是给个科室介绍(列表),反正别家窗口的事不归它管。
 */
public class ProductPageController implements PageController {

    /** 商品表:商品 id → 商品名与价格(演示用内存表,真实项目里是数据库) */
    private static final Map<String, String> PRODUCT_TABLE = new HashMap<String, String>();

    static {
        PRODUCT_TABLE.put("5", "机械键盘 599 元");
        PRODUCT_TABLE.put("6", "显示器 899 元");
        PRODUCT_TABLE.put("7", "鼠标 99 元");
    }

    /**
     * 处理商品页请求:按参数 id 查商品表组装响应;缺 id 时返回商品列表。
     * @param request 本次请求,从中读取商品 id 参数
     * @return 商品页响应文本
     */
    @Override
    public String process(Request request) {
        String id = request.getParam("id");
        if (id == null) {
            System.out.println("  [商品页控制器] 执行 /product 页面逻辑:无 id 参数,返回商品列表");
            return "[响应] 商品列表:" + PRODUCT_TABLE.values();
        }
        String product = PRODUCT_TABLE.get(id);
        System.out.println("  [商品页控制器] 执行 /product 页面逻辑:按 id=" + id + " 查询商品");
        return "[响应] 商品详情:" + (product == null ? "查无此商品(id=" + id + ")" : product);
    }
}
