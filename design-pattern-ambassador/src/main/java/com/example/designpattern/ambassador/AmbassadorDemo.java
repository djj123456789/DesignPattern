package com.example.designpattern.ambassador;

/**
 * 【大使模式】(Ambassador，云原生架构类)——演示客户端：客户端经大使调用远程服务，重试与耗时统计自动发生
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 RemoteService（远程服务）、AmbassadorProxy（大使）、Client（客户端）等模式角色组装起来跑一遍
 * <p>
 * 演示场景：驻外大使馆——本国公民（客户端）在国外办事全经大使馆（大使），
 *         大使馆代跑腿并处理签证（重试）、记账（日志/耗时）等杂务。
 * 类结构：本类为演示入口（编排者），先直连远程服务演示"没有大使"的痛点（反例对比），
 *         再构造大使与客户端，经大使调用两次（第一次失败重试成功、第二次一次成功），
 *         最后打印大使的耗时统计，与 Sidecar 模式做对照讲解。
 * 设计思路：用"前 1 次调用必然失败"的确定性远程服务，让"失败 -> 自动重试 -> 成功"
 *         的完整链路每一步都可复现；直连失败与大使重试成功形成鲜明对比。
 * 适用场景：教学演示，直观展示大使如何把日志/重试/耗时统计等横切关注点（与业务无关的通用杂务）
 *         从客户端剥离。
 * 运行方式：java com.example.designpattern.ambassador.AmbassadorDemo
 * 通俗理解：看一次驻外办事——公民自己闯门（直连）吃了闭门羹；改走大使馆（大使），
 *         大使馆连敲两次门把事情办成，还顺手记了日志和办结耗时。
 */
public class AmbassadorDemo {

    /**
     * 程序入口：演示"直连失败"与"大使自动重试成功"的对比，并打印大使的耗时统计
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 大使模式（Ambassador）演示 ==========");
        System.out.println("场景：驻外大使馆——公民（客户端）办事全经大使馆（大使），代跑腿、包办杂务\n");

        // 1. 变体一（反例对比）：没有大使，客户端直连远程服务
        //    演示特征：远程服务"前 1 次调用失败"，直连的客户端当场吃异常——
        //    重试、日志、监控全得客户端自己写，业务代码被网络杂务淹没
        System.out.println("--- 变体一（反例）：没有大使，客户端直连远程服务 ---");
        RemoteService directRemote = new RemoteService(1, 50); // 前 1 次失败 + 每次 50ms
        try {
            System.out.println("【客户端】直连远程服务发起请求……");
            String directResult = directRemote.fetchData("直连查询用户信息");
            System.out.println("【客户端】直连成功：" + directResult);
        } catch (RuntimeException e) {
            System.out.println("【客户端】直连失败：" + e.getMessage());
            System.out.println("  痛点：没有大使，重试逻辑、失败日志、耗时监控全都得客户端自己写，业务代码一团乱");
        }

        // 2. 创建大使（包装一个同样"前 1 次失败"的远程服务），客户端改为只依赖大使
        //    演示特征：大使是客户端侧的代理，客户端与远程服务从此零接触
        System.out.println("\n--- 引入大使：客户端只与大使打交道 ---");
        RemoteService remoteForAmbassador = new RemoteService(1, 50);
        AmbassadorProxy ambassador = new AmbassadorProxy(remoteForAmbassador);
        Client client = new Client(ambassador);

        // 3. 第一次经大使调用：日志自动记录 -> 第 1 次尝试失败 -> 自动重试 -> 第 2 次成功
        //    演示特征：横切关注点（日志/重试/耗时）全由大使包办，客户端一行杂务代码都没写
        System.out.println("\n--- 第一次经大使调用：失败自动重试并最终成功 ---");
        String result1 = client.doBusiness("查询用户信息");
        System.out.println("  客户端最终拿到的结果：" + result1);

        // 4. 第二次经大使调用：远程服务已恢复，一次调用即成功，耗时更短
        //    演示特征：每次调用大使都自动记日志、统计耗时，行为始终一致
        System.out.println("\n--- 第二次经大使调用：远程已恢复，一次成功 ---");
        String result2 = client.doBusiness("查询订单列表");
        System.out.println("  客户端最终拿到的结果：" + result2);

        // 5. 打印大使的调用统计：总次数/总耗时/平均耗时
        //    演示特征：监控统计也是横切关注点，大使顺手包办，客户端不用埋点
        System.out.println("\n--- 大使的耗时统计（监控杂务由大使包办） ---");
        System.out.println("  " + ambassador.getStats());

        // 6. 对照讲解：大使（Ambassador）与边车（Sidecar）的区别
        //    演示特征：大使在客户端进程内（请求出客户端前就包好杂务），
        //    边车部署在服务端旁（如 K8s Pod 里 Envoy 替服务处理网络流量）——位置不同、分工相同
        System.out.println("\n--- 对照讲解：大使与边车（Sidecar）的区别 ---");
        System.out.println("  大使：跑在客户端一侧，替客户端处理日志/重试/统计（本演示即此形态）");
        System.out.println("  边车：跑在服务端一侧，如 K8s Pod 内的 Envoy 替服务处理网络杂务");
        System.out.println("  业界对照：K8s 的 Ambassador 模式、Envoy/Istio 的边车代理、Spring Retry 的重试拦截器");

        System.out.println("\n==================================================");
    }
}
