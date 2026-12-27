package com.example.designpattern.sidecar;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 【边车模式】（Sidecar，云原生架构类）——日志边车：挂在主应用旁边的"行车记录仪"，拦截请求并记录访问日志
 * <p>
 * 意图：把"记录访问日志"这件横切的事从主应用中剥离出来，装进独立组件——
 *      请求进来时记一笔（前置），请求处理完再记一笔（后置），主应用毫不知情。
 * 角色：日志边车（Log Sidecar）——边车模式中处理"日志"横切关注点的边车组件。
 * 类结构：提供 beforeRequest()（前置：请求到达时记访问日志）与
 *         afterRequest()（后置：处理完成时记结果日志）；
 *         被 SidecarContainer 挂在主应用旁边，在主应用处理的前后各执行一次。
 * 设计思路：前置/后置两个钩子（钩子：在固定时机被容器调用的方法）把"进来记一笔、
 *         出去记一笔"包圆；边车自己持有时间格式化工具，主应用不用 import 任何日志相关代码。
 * 适用场景：访问日志、审计日志等"每个请求都要记"的横切职责；
 *         真实框架对照：K8s Pod 中的日志采集边车（如 Fluentd/Fluent Bit 容器）、
 *         服务网格 Envoy 边车记录流量日志。
 * 通俗理解：本类就是摩托车边斗里装的行车记录仪——出发时开机（前置记一笔），
 *         到站时关机存录像（后置记一笔），驾驶员全程只管开车。
 */
public class LogSidecar {

    /** 时间格式器：把毫秒时间戳格式化成 "时:分:秒.毫秒" 的可读时间（仅边车自己使用） */
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss.SSS");

    /**
     * 前置拦截：请求到达主应用之前记录访问日志
     * @param request 即将交给主应用的请求内容
     */
    public void beforeRequest(String request) {
        System.out.println("    [日志边车·前置] 记录访问日志：[" + timeFormat.format(new Date())
                + "] 收到请求 → " + request);
    }

    /**
     * 后置拦截：主应用处理完成之后记录结果日志
     * @param request  本次请求内容
     * @param response 主应用返回的处理结果
     */
    public void afterRequest(String request, String response) {
        System.out.println("    [日志边车·后置] 记录访问日志：[" + timeFormat.format(new Date())
                + "] 请求处理完成 → 响应 = " + response);
    }
}
