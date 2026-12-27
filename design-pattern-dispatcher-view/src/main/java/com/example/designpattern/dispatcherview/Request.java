package com.example.designpattern.dispatcherview;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)——请求对象:封装一次 HTTP 请求的 url 与参数。
 * <p>
 * 类结构:该请求对象扮演"请求 Request"角色,是客户端与分发器之间的数据载体;
 *         由演示客户端创建,经分发器(DispatcherView / MapDispatcherView)路由后交给具体视图(View)消费。
 * <p>
 * 设计思路:把 url(路由依据)与参数(业务数据)打包成一个对象传递,
 *         分发器只需读 url 决定路由,视图只需读参数准备数据,
 *         路由逻辑与业务数据互不干扰,结构清晰。
 * <p>
 * 适用场景:任何"按 url 决定展示哪个页面"的 Web 场景;
 *         对照实际框架中的 Servlet request 对象、Spring MVC 的 HttpServletRequest。
 * <p>
 * 通俗理解:一张挂号单——上面写着"挂哪个科(url)"和病人的基本资料(参数),
 *         分诊台(分发器)和诊室(视图)都只看这张单子办事。
 */
public class Request {

    /** 请求的 url:分发器据此决定路由到哪个视图 */
    private final String url;

    /** 请求参数表:url 后面携带的键值对,如 ?id=1&name=张三 */
    private final Map<String, String> params;

    /**
     * 构造请求对象:一次给定 url 与参数表,构造后字段不再改变。
     * @param url 请求路径,如 "/user"
     * @param params 请求参数键值对,可为空表但不允许为 null
     */
    public Request(String url, Map<String, String> params) {
        this.url = url;
        this.params = new LinkedHashMap<String, String>(params);
    }

    /**
     * 获取请求的 url,分发器路由的唯一依据。
     * @return 请求路径,如 "/user"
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
