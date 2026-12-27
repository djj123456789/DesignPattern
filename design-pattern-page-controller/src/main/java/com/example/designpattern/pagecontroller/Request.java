package com.example.designpattern.pagecontroller;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【页面控制器】(Page Controller,J2EE 模式)——请求对象:封装一次 HTTP 请求的 url 与参数。
 * <p>
 * 类结构:该请求对象扮演"请求 Request"角色,由客户端创建,
 *         经注册表 PageRegistry 按 url 解析后交给对应页面控制器处理。
 * <p>
 * 设计思路:url 与参数打包成一个对象,注册表只看 url 找控制器,
 *         控制器只看参数准备响应,各取所需、互不干扰。
 * <p>
 * 适用场景:任何"按 url 找控制器处理"的 Web 场景;
 *         对照实际框架中的 Servlet request 对象、Spring MVC 的 HttpServletRequest。
 * <p>
 * 通俗理解:一张挂号单——上面写着"挂哪个科(url)"和病人的基本资料(参数),
 *         导诊台(注册表)按科室名指路,诊室(页面控制器)按资料看病。
 */
public class Request {

    /** 请求的 url:注册表据此查找对应的页面控制器 */
    private final String url;

    /** 请求参数表:url 后面携带的键值对,如 ?id=5 */
    private final Map<String, String> params;

    /**
     * 构造请求对象:一次给定 url 与参数表,构造后字段不再改变。
     * @param url 请求路径,如 "/product"
     * @param params 请求参数键值对,可为空表但不允许为 null
     */
    public Request(String url, Map<String, String> params) {
        this.url = url;
        this.params = new LinkedHashMap<String, String>(params);
    }

    /**
     * 获取请求的 url,注册表查找控制器的依据。
     * @return 请求路径,如 "/product"
     */
    public String getUrl() {
        return url;
    }

    /**
     * 获取全部请求参数。
     * @return 参数键值对表(演示中只读使用)
     */
    public Map<String, String> getParams() {
        return params;
    }

    /**
     * 按参数名取值:参数不存在时返回 null。
     * @param key 参数名,如 "id"
     * @return 参数值;参数不存在时为 null
     */
    public String getParam(String key) {
        return params.get(key);
    }
}
