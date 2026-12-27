package com.example.designpattern.sidecar;

/**
 * 【边车模式】（Sidecar，云原生架构类）——监控边车：挂在主应用旁边的"里程表"，统计调用次数与每次耗时
 * <p>
 * 意图：把"监控统计"这件横切的事从主应用中剥离出来，装进独立组件——
 *      请求开始时计时，请求结束时结算耗时，并累计调用次数，主应用毫不知情。
 * 角色：监控边车（Metric Sidecar）——边车模式中处理"监控"横切关注点的边车组件。
 * 类结构：提供 onRequestStart()（开始计时并累计次数）与 onRequestEnd()（结算耗时）；
 *         持有累计调用次数与本次开始时间两个统计状态；
 *         被 SidecarContainer 挂在主应用旁边，在主应用处理的前后各执行一次。
 * 设计思路：监控需要"状态"（调用几次、耗时多少），这些状态全部长在边车里——
 *         主应用无需为统计声明任何字段；边车持续累计，演示多次调用时
 *         "累计调用次数"会一次一次涨，直观展示边车持有横切状态。
 * 适用场景：QPS/耗时统计、指标采集等横切职责；
 *         真实框架对照：K8s Pod 中的指标采集边车（Prometheus exporter）、
 *         服务网格中 Envoy 边车统计流量指标。
 * 通俗理解：本类就是边斗里装的里程表——每次出发按一下开始（计时），
 *         到站按一下结束（算耗时），顺带把"今天出车几次"记在小本上；
 *         驾驶员不碰表，表自己把数记得明明白白。
 */
public class MetricSidecar {

    /** 累计调用次数：每处理一个请求加一（监控状态只长在边车里，主应用不持有） */
    private long totalRequests = 0;

    /** 本次请求开始时刻（毫秒时间戳）：结束时用"当前时刻 - 开始时刻"算出耗时 */
    private long startTime = 0;

    /**
     * 开始统计：请求即将交给主应用时调用，累计次数并开始计时
     */
    public void onRequestStart() {
        totalRequests++;
        startTime = System.currentTimeMillis();
        System.out.println("    [监控边车] 开始统计：这是第 " + totalRequests + " 次调用，计时开始...");
    }

    /**
     * 结束统计：主应用处理完成后调用，结算本次耗时并汇报累计次数
     */
    public void onRequestEnd() {
        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("    [监控边车] 统计完成：本次耗时 " + elapsed + " ms，累计调用 " + totalRequests + " 次");
    }

    /**
     * 查询累计调用次数（供演示结束时汇报监控状态）
     * @return 边车累计统计的调用次数
     */
    public long getTotalRequests() {
        return totalRequests;
    }
}
