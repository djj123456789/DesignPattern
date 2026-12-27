package com.example.designpattern.dispatcherview;

import java.util.HashMap;
import java.util.Map;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)——分派器(变体二:注册表路由):用 Map 保存 url 与视图的映射。
 * <p>
 * 类结构:该分派器扮演"分发器 Dispatcher"角色的另一种实现变体,
 *         持有 Map&lt;String, View&gt; 路由注册表,与变体一(DispatcherView)目标相同、实现不同。
 * <p>
 * 设计思路:把"url → 视图"的映射存进 Map,新增页面只需 register(...) 一行,
 *         无需改动路由判断代码——对扩展开放、对修改封闭(开闭原则:软件实体应可扩展而无需修改);
 *         与变体一的 if/else 对比:页面多时 Map 查找更简洁,且路由表可在运行时动态增删。
 * <p>
 * 适用场景:页面数量多、会持续新增的 Web 场景;
 *         对照 Spring MVC 的 HandlerMapping(把 url 映射到处理器)、前端路由库(Vue Router、React Router)的路由表。
 * <p>
 * 通俗理解:大医院的分诊台——墙上的科室表是活页夹(Map 路由表),
 *         新增科室只需插一张卡(register),不必重印整张表(改 if/else 代码)。
 */
public class MapDispatcherView {

    /** 路由注册表:url → 视图 的映射,分发时直接按 url 取视图 */
    private final Map<String, View> viewRegistry = new HashMap<String, View>();

    /**
     * 注册视图:把 url 与视图的映射写入路由表。
     * @param url 请求路径,如 "/user"
     * @param view 对应的视图实现
     */
    public void register(String url, View view) {
        viewRegistry.put(url, view);
    }

    /**
     * 分发请求:从注册表按 url 取视图并渲染;取不到时输出 404 提示。
     * @param request 本次请求(分发器只用其 url 查路由表)
     */
    public void dispatch(Request request) {
        View view = viewRegistry.get(request.getUrl());
        if (view == null) {
            System.out.println("  [分派器] 404:找不到 url=" + request.getUrl() + " 对应的视图");
            return;
        }
        System.out.println("  [分派器] url=" + request.getUrl() + " → 路由到 " + view.getClass().getSimpleName());
        view.render(request);
    }
}
