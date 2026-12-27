package com.example.designpattern.servicetoworker;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【服务到工作者】(Service to Worker,J2EE 模式)模式演示:前端控制器+分派器+视图助手 完整链路。
 * <p>
 * 类结构:本演示类作为程序入口(客户端 Client 角色),创建 Request 后交给前端控制器 FrontServlet,
 *         链路依次为 前端控制器 → 分派器 → 视图 → 助手。
 * <p>
 * 设计思路:先用 /user 请求走完"日志认证 → 路由 → 渲染(助手备数据)"的完整链路;
 *         再用 /order 请求演示"每页一套 视图+助手"的可扩展性;
 *         随后演示非法 url 的错误页兜底;
 *         最后与分派视图(Dispatcher View)对比,点明本模式是组合套路、视图数据准备外包给助手。
 * <p>
 * 适用场景:对照 Spring MVC 的 DispatcherServlet + HandlerMapping + 视图渲染的完整请求处理链路。
 * <p>
 * 通俗理解:酒店一条龙——前台(前端控制器)登记、指路员(分派器)领路、
 *         部门杂工(助手)备料、柜台(视图)展示,客人全程只报需求,每个环节各干各的。
 * <p>
 * 运行方式:java com.example.designpattern.servicetoworker.ServiceToWorkerDemo
 */
public class ServiceToWorkerDemo {

    /**
     * 程序入口:演示完整链路、第二组 视图+助手、错误兜底及与分派视图的对比。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 服务到工作者（Service to Worker）演示 ==========");

        // 1. 组合套路入口:前端控制器
        //    演示特征:Service to Worker = 前端控制器 + 分派器 + 视图助手 的组合套路,
        //    所有请求先进前端控制器做公共处理(日志/认证集中一处)
        System.out.println("--- 1. 构建统一入口:前端控制器 ---");
        FrontServlet frontServlet = new FrontServlet();

        // 2. 请求 /user:完整链路演示
        //    演示特征:请求 → 前端控制器(日志+认证) → 分派器(路由) → 视图(渲染),
        //    视图的数据准备外包给助手——视图只管展示
        System.out.println("--- 2. 请求 /user:用户页完整链路 ---");
        frontServlet.service(new Request("/user", buildParams("id", "101", "vip", "1")));

        // 3. 请求 /order:第二条 视图+助手 组合
        //    演示特征:复用同一个前端控制器与分派器,新增页面只需新增 视图+助手 一对类
        //    加一条路由分支,体现组合套路的可扩展性
        System.out.println("--- 3. 请求 /order:订单页完整链路 ---");
        frontServlet.service(new Request("/order", buildParams("id", "101")));

        // 4. 非法 url 兜底
        //    演示特征:分派器对未知 url 输出错误页,链路对任意请求都有归宿
        System.out.println("--- 4. 非法 url 的错误页兜底 ---");
        frontServlet.service(new Request("/none", new LinkedHashMap<String, String>()));

        // 5. 与分派视图(Dispatcher View)对比
        //    演示特征辨析:分派视图=视图自带处理,适合视图逻辑简单;
        //    Service to Worker=视图的数据加工外包给助手,视图只管展示,
        //    加工逻辑可独立复用与测试,适合页面逻辑复杂/需要复用的场景
        System.out.println("--- 5. 与分派视图(Dispatcher View)的对比 ---");
        System.out.println("  分派视图:数据准备写在视图里,页面逻辑集中但难复用;");
        System.out.println("  Service to Worker:数据准备外包给助手,视图纯展示,助手可独立测试、多处复用;");
        System.out.println("  改业务规则(如 VIP 判定标准)时:Service to Worker 只改助手一处,视图零改动。");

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
