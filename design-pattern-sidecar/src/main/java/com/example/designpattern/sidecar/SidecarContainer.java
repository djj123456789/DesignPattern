package com.example.designpattern.sidecar;

/**
 * 【边车模式】（Sidecar，云原生架构类）——边车容器：把主应用与边车组合成"一辆带边斗的摩托车"，编排完整的请求处理链路
 * <p>
 * 意图：容器对外提供统一入口 process()，内部按固定顺序编排调用链：
 *      日志边车前置 → 主应用处理业务 → 监控边车统计 → 日志边车后置 → 返回结果；
 *      主应用与边车互不认识，全靠容器"组装"。
 * 角色：边车容器（Sidecar Container）——边车模式的组装者，相当于 K8s 中的 Pod。
 * 类结构：持有主应用（构造时注入，必选）与两个边车引用（可选挂载，挂谁谁上岗）；
 *         process() 按四步调用链执行；被 SidecarDemo 编排演示。
 * 设计思路：边车全部"可插拔"（可插拔：想挂就挂、想拆就拆，不影响其他部件）——
 *         容器对每个边车判空后再调用，没挂的边车自然跳过；
 *         于是"要不要日志、要不要监控"变成纯组装问题，主应用与容器代码都不需改动。
 * 适用场景：微服务实例的治理容器——真实框架对照：K8s Pod（一个 Pod 内主容器 + 若干边车容器）、
 *         Envoy 边车（代理流量并做日志/指标）、Istio 服务网格（给每个服务自动注入边车）。
 * 通俗理解：本类就是那台"摩托车 + 边斗"的整车——主应用是摩托，日志/监控是边斗里的装备；
 *         整车按固定顺序跑完一趟：行车记录仪开机 → 摩托跑路 → 里程表结算 → 行车记录仪关机；
 *         边斗想拆就拆、想装别的装备就装，摩托不用改一个零件。
 */
public class SidecarContainer {

    /** 主应用：容器必装的"发动机"（构造时注入，只干业务） */
    private final AppService appService;

    /** 日志边车：可选挂载（null 表示没挂，调用时自动跳过） */
    private LogSidecar logSidecar;

    /** 监控边车：可选挂载（null 表示没挂，调用时自动跳过） */
    private MetricSidecar metricSidecar;

    /**
     * 构造容器：注入主应用（边车之后再逐个挂载）
     * @param appService 主应用服务（业务核心）
     */
    public SidecarContainer(AppService appService) {
        this.appService = appService;
    }

    /**
     * 挂载日志边车（可插拔：挂上之后每次请求都会记日志）
     * @param logSidecar 日志边车实例
     */
    public void setLogSidecar(LogSidecar logSidecar) {
        this.logSidecar = logSidecar;
        System.out.println("  [边车容器] 已挂载日志边车（LogSidecar）");
    }

    /**
     * 挂载监控边车（可插拔：挂上之后每次请求都会统计次数与耗时）
     * @param metricSidecar 监控边车实例
     */
    public void setMetricSidecar(MetricSidecar metricSidecar) {
        this.metricSidecar = metricSidecar;
        System.out.println("  [边车容器] 已挂载监控边车（MetricSidecar）");
    }

    /**
     * 处理请求：按固定调用链编排——日志前置 → 主应用业务 → 监控统计 → 日志后置
     * <p>
     * 每个边车判空后调用：没挂的边车自然跳过，挂了才上岗（可插拔的实现关键）；
     * 主应用从头到尾不知道边车的存在，边车也不影响主应用的返回值。
     *
     * @param request 客户端发来的请求内容
     * @return 主应用的处理结果（与不经边车时完全一致，边车只旁路观察、不改结果）
     */
    public String process(String request) {
        System.out.println("  [边车容器] 收到请求，开始按链路处理...");
        // 第一棒：日志边车前置——请求进入时先记一笔访问日志（没挂日志边车则跳过）
        if (logSidecar != null) {
            logSidecar.beforeRequest(request);
        }
        // 第二棒：监控边车开始统计——计时开始、累计次数（没挂监控边车则跳过）
        if (metricSidecar != null) {
            metricSidecar.onRequestStart();
        }
        // 第三棒：主应用处理业务——核心环节，边车只站在旁边看，不插手
        String response = appService.handleOrder(request);
        // 第四棒：监控边车结束统计——结算本次耗时（与开始统计配对）
        if (metricSidecar != null) {
            metricSidecar.onRequestEnd();
        }
        // 第五棒：日志边车后置——处理完成再记一笔结果日志（与前置配对）
        if (logSidecar != null) {
            logSidecar.afterRequest(request, response);
        }
        return response;
    }
}
