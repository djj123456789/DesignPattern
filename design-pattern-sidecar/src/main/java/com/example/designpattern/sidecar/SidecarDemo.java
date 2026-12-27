package com.example.designpattern.sidecar;

/**
 * 【边车模式】（Sidecar，云原生架构类）——演示客户端：对比"裸奔直调"与"带边车链路"，并演示边车可插拔
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 AppService（主应用）、SidecarContainer（边车容器）、LogSidecar/MetricSidecar（边车）等模式角色组装起来跑一遍
 * <p>
 * 意图：直观演示横切关注点（日志/监控）如何从主应用剥离到边车——
 *      主应用保持纯粹，容器按"日志前置 → 业务 → 监控统计 → 日志后置"的链路跑完整请求。
 * 类结构：SidecarDemo 扮演编排者：先直调主应用对比"裸奔"（无日志无监控的变体对比），
 *         再创建边车容器挂载两个边车演示完整链路，
 *         最后拔掉监控边车演示可插拔。
 * 设计思路：演示按"裸奔 → 全副武装 → 拔掉一个边车"组织——
 *         场景一展示没有边车时主应用只有业务输出（对比痛点：传统做法得把日志监控代码
 *         硬写进业务方法）；场景二、三展示边车接管横切职责后的完整调用链与状态累计；
 *         场景四展示边车可插拔，主应用与容器代码零改动。
 * 适用场景：教学演示，直观感受"每实例一个边车、主应用保持纯粹"的云原生设计。
 * 运行方式：java com.example.designpattern.sidecar.SidecarDemo
 * 通俗理解：先看摩托车"裸车"跑一趟（只有引擎声），再给它挂上边斗（行车记录仪 + 里程表）
 *         跑两趟看完整链路，最后拆掉里程表再跑一趟——摩托全程没改一个零件。
 */
public class SidecarDemo {

    /**
     * 程序入口：演示裸奔直调（变体对比）、带边车的完整链路、监控状态累计、边车可插拔
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 边车模式（Sidecar）演示 ==========");
        System.out.println("核心思想：横切关注点（日志/监控）从主应用剥离到边车，主应用保持纯粹；每个实例一个边车\n");

        // ---- 场景一：变体对比——没有边车，直调主应用（裸奔） ----
        // 演示特征：主应用只有业务输出，没有任何日志、监控——传统做法只好把这些横切代码
        //          硬塞进业务方法，业务与治理代码缠绕（你中有我），边车模式正是为解开这个结
        System.out.println("【场景一】变体对比：没有边车，直调主应用（无日志、无监控，业务" + "裸奔" + "）...");
        AppService bareService = new AppService();
        System.out.println("  → 直接调用结果：" + bareService.handleOrder("订单 1001（金额 99.9 元）"));
        System.out.println("  痛点：谁在什么时候调用了什么、耗时多少，全都不知道；加日志监控就得改业务代码\n");

        // ---- 场景二：创建边车容器并挂载两个边车（组装"摩托车+边斗"） ----
        // 演示特征：主应用还是那个主应用（一行没改），容器把日志边车、监控边车挂在它旁边；
        //          挂载是纯组装动作，主应用完全不知道边车的存在
        System.out.println("【场景二】创建边车容器，挂载日志边车 + 监控边车...");
        AppService appService = new AppService(); // 主应用：一行都没改，还是纯业务
        SidecarContainer container = new SidecarContainer(appService);
        LogSidecar logSidecar = new LogSidecar();
        MetricSidecar metricSidecar = new MetricSidecar();
        container.setLogSidecar(logSidecar);
        container.setMetricSidecar(metricSidecar);

        // ---- 场景三：容器处理第 1 个请求——完整调用链 ----
        // 演示特征：一次请求的完整链路依次输出——
        //          日志前置（记录访问日志）→ 主应用处理业务 → 监控统计（次数+耗时）→ 日志后置（记录结果）
        System.out.println("\n【场景三】容器处理第 1 个请求，观察完整调用链...");
        System.out.println("  → 调用结果：" + container.process("订单 1001（金额 99.9 元）"));

        // ---- 场景四：容器处理第 2 个请求——监控边车状态持续累计 ----
        // 演示特征：监控边车自己持有统计状态，第 2 次调用时"累计调用 2 次"——
        //          监控状态长在边车里，主应用无需为统计声明任何字段
        System.out.println("\n【场景四】容器处理第 2 个请求，观察监控边车状态累计...");
        System.out.println("  → 调用结果：" + container.process("订单 1002（金额 199.0 元）"));

        // ---- 场景五：可插拔——拔掉监控边车，再处理一个请求 ----
        // 演示特征：把监控边车置为 null（拔掉），链路自动跳过监控两步——
        //          只剩日志前置/后置，主应用与日志边车一行都没改；
        //          同理真实环境中"这个实例要不要监控"只是组装选择
        System.out.println("\n【场景五】可插拔演示：拔掉监控边车（置为 null），再处理第 3 个请求...");
        container.setMetricSidecar(null);
        System.out.println("  → 调用结果：" + container.process("订单 1003（金额 9.9 元）"));
        System.out.println("  （观察：链路上只剩日志边车的前置/后置，监控两步自动消失，主应用零改动）");

        System.out.println("\n==================================================");
        System.out.println("总结：日志/监控等横切关注点全部剥离到边车；主应用纯粹只干业务；边车可插拔、可独立替换");
        System.out.println("真实框架对照：K8s Pod（主容器 + 边车容器）、Envoy/Istio 服务网格（给每个服务实例注入流量代理边车）");
    }
}
