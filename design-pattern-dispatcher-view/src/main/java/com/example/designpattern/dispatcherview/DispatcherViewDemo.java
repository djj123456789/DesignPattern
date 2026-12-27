package com.example.designpattern.dispatcherview;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【分派视图】(Dispatcher View,J2EE 模式)模式演示:分发器直接选视图,视图自带数据准备。
 * <p>
 * 类结构:本演示类作为程序入口(客户端 Client 角色),创建 Request 后交给两种分派器变体分发,
 *         协作对象为 Request(请求)、DispatcherView / MapDispatcherView(分派器)、UserView / OrderView(视图)。
 * <p>
 * 设计思路:先演示变体一 if/else 分派器完成两个 url 的派发与 404 兜底;
 *         再演示变体二 Map 注册表分派器实现同一功能,对比两种路由实现的取舍;
 *         最后与"视图助手"模式对照:本模式视图自带处理,适合视图逻辑简单的场景。
 * <p>
 * 适用场景:对照 Spring MVC 的 ViewResolver(按逻辑视图名解析出真正的 View 对象再渲染)。
 * <p>
 * 通俗理解:两家分诊台——一家把科室贴在墙上(if/else),一家用活页夹(Map),
 *         病人按挂号单上的科室名被领到对应诊室,诊室(视图)自己既备料又接诊。
 * <p>
 * 运行方式:java com.example.designpattern.dispatcherview.DispatcherViewDemo
 */
public class DispatcherViewDemo {

    /**
     * 程序入口:演示两种分派器变体的路由与视图自带数据处理。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 分派视图（Dispatcher View）演示 ==========");

        // 1. 构造请求
        //    演示特征:请求对象把 url(路由依据)与参数(业务数据)打包在一起
        System.out.println("--- 1. 构造两个请求 ---");
        Request userRequest = new Request("/user", buildParams("id", "101", "vip", "1"));
        Request orderRequest = new Request("/order", buildParams("id", "101"));
        System.out.println("  [客户端] 发出请求:url=" + userRequest.getUrl() + " 参数=" + userRequest.getParams());
        System.out.println("  [客户端] 发出请求:url=" + orderRequest.getUrl() + " 参数=" + orderRequest.getParams());

        // 2. 变体一:if/else 分派器
        //    演示特征:请求到达后由分发器直接选择对应视图处理,视图自带数据准备逻辑
        System.out.println("--- 2. 变体一:if/else 分派器(DispatcherView) ---");
        DispatcherView dispatcherView = new DispatcherView();
        dispatcherView.dispatch(userRequest);
        dispatcherView.dispatch(orderRequest);

        // 3. 非法 url 兜底
        //    演示特征:路由不到任何视图时输出 404,分发器给所有请求一个明确归宿
        System.out.println("--- 3. 非法 url 的 404 兜底 ---");
        dispatcherView.dispatch(new Request("/none", new LinkedHashMap<String, String>()));

        // 4. 变体二:Map 注册表分派器
        //    演示特征:同一路由目标、另一种实现——路由表存进 Map,
        //    新增页面只需 register 一行,不用改路由判断代码(开闭原则)
        System.out.println("--- 4. 变体二:Map 注册表分派器(MapDispatcherView) ---");
        MapDispatcherView mapDispatcherView = new MapDispatcherView();
        mapDispatcherView.register("/user", new UserView());
        mapDispatcherView.register("/order", new OrderView());
        mapDispatcherView.dispatch(userRequest);
        mapDispatcherView.dispatch(orderRequest);

        // 5. 与"视图助手(View Helper)"模式的对比
        //    演示特征辨析:分派视图=每个视图自带处理,适合视图逻辑简单的场景;
        //    视图助手=视图的数据加工外包给助手类,适合页面复杂、逻辑需复用的场景;
        //    而 Service to Worker(服务到工作者)模式更进一步:前端控制器+分派器+视图助手 三者组合
        System.out.println("--- 5. 与视图助手(View Helper)模式的对比 ---");
        System.out.println("  分派视图:数据准备写在视图里——页面逻辑集中,但复杂页面难复用难测试;");
        System.out.println("  视图助手:数据准备外包给助手——视图只管展示,加工逻辑可独立复用;");
        System.out.println("  取舍:视图逻辑简单选分派视图;视图逻辑复杂/多页复用选视图助手。");
        System.out.println("  框架对照:Spring MVC 中 ViewResolver 按视图名解析出 View 对象,与本模式同思路。");

        System.out.println("==================================================");
    }

    /**
     * 构造参数表的便捷方法:按 名,值,名,值... 的顺序成对放入。
     * @param keyValues 参数名与参数值交替排列,如 "id","101","vip","1"
     * @return 组装好的参数表
     */
    private static Map<String, String> buildParams(String... keyValues) {
        Map<String, String> params = new LinkedHashMap<String, String>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            params.put(keyValues[i], keyValues[i + 1]);
        }
        return params;
    }
}
