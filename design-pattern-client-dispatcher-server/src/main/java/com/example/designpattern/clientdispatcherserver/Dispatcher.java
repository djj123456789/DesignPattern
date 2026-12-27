package com.example.designpattern.clientdispatcherserver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【客户端-分派器-服务器模式】（Client-Dispatcher-Server，架构类）——分派器：持服务注册表，按服务名定位服务器、转发请求并回传结果
 * <p>
 * 意图：在客户端与具体服务器之间插入一个分派器（dispatcher），客户端只认识分派器，
 *      由分派器按服务名定位具体服务器、转发请求并回传结果，客户端与服务器彻底解耦。
 * 角色：分派器（Dispatcher）——模式的核心枢纽，客户端与服务器之间唯一的中间人。
 * 类结构：持有"服务名 → 服务器"注册表 registry（单实例映射，变体一），
 *         以及"服务名 → 服务器列表"集群表 clusters（同构集群 + 轮询，变体二）；
 *         提供 register()/registerCluster() 注册服务，dispatch() 分发请求；被演示客户端调用。
 * 设计思路：dispatch 先查单实例表、再查集群表——定位（找到服务器）与转发（把请求交给它、
 *         结果回传）都在分派器里完成。这与服务定位器模式不同：服务定位器只负责"找到并返回服务对象"，
 *         之后由客户端自己调用；本模式的分派器还要替客户端把请求转给服务器并把结果带回来，
 *         客户端从头到尾接触不到服务器对象。
 * 适用场景：网关路由（按路径转发到后端服务）、负载均衡（集群轮询）、远程调用分发。
 * 网关对照：Nginx/Spring Cloud Gateway 的"路由表 + 转发"与本类职责一致——
 *         按请求特征查路由规则，转发到后端实例，再把响应送回。
 * 通俗理解：114 总机——客户（客户端）拨总机（分派器），总机按业务（服务名）转接对应部门
 *         （服务器），并把答复转述给客户；客户永远不知道部门电话（不认识具体服务器）。
 */
public class Dispatcher {

    /** 注册表（变体一）：服务名 → 服务器，一对一映射 */
    private final Map<String, Server> registry = new HashMap<String, Server>();

    /** 集群表（变体二）：服务名 → 服务器列表，同名服务可挂多台实例（轮询分担压力） */
    private final Map<String, List<Server>> clusters = new HashMap<String, List<Server>>();

    /** 轮询游标：服务名 → 下一次轮到第几台实例（集群分发时依次轮转） */
    private final Map<String, Integer> roundRobinCursor = new HashMap<String, Integer>();

    /**
     * 注册服务（变体一：单实例）：把一台服务器挂到某个服务名下
     * @param serviceName 服务名，如 "user"
     * @param server      服务器实例
     */
    public void register(String serviceName, Server server) {
        registry.put(serviceName, server);
        System.out.println("  [分派器] 注册服务：" + serviceName + " → " + server.getClass().getSimpleName());
    }

    /**
     * 注册同构集群（变体二：多实例）：把同一服务的多台实例挂到同一个服务名下，分派时轮询选取
     * @param serviceName 服务名，如 "user-ha"
     * @param servers     该服务的多台实例（轮流接单，模拟负载均衡）
     */
    public void registerCluster(String serviceName, Server... servers) {
        List<Server> list = new ArrayList<Server>();
        for (Server server : servers) {
            list.add(server);
        }
        clusters.put(serviceName, list);
        roundRobinCursor.put(serviceName, Integer.valueOf(0));
        System.out.println("  [分派器] 注册集群：" + serviceName + " → " + servers.length + " 台实例（轮询分发）");
    }

    /**
     * 分派请求：按服务名找到服务器 → 转发请求 → 回传结果
     * 查找顺序：先查单实例表，再查集群表；都找不到返回友好提示
     * @param serviceName 服务名，如 "user"
     * @param request     客户端请求内容
     * @return 服务器处理结果；服务未注册时返回"无此服务"提示
     */
    public String dispatch(String serviceName, String request) {
        // 第 1 步：定位——先查单实例表（变体一）
        Server single = registry.get(serviceName);
        if (single != null) {
            System.out.println("  [分派器] 命中单实例服务「" + serviceName + "」，转发请求并等待结果");
            // 第 2 步：转发 + 回传——请求交给服务器处理，结果原样带回给客户端
            return single.handle(request);
        }
        // 第 1 步补充：定位——再查集群表（变体二）
        List<Server> cluster = clusters.get(serviceName);
        if (cluster != null && !cluster.isEmpty()) {
            // 轮询选取：每次轮到下一台，请求被均匀摊到各实例上（负载均衡的雏形）
            int cursor = roundRobinCursor.get(serviceName).intValue();
            roundRobinCursor.put(serviceName, Integer.valueOf((cursor + 1) % cluster.size()));
            Server picked = cluster.get(cursor);
            System.out.println("  [分派器] 命中集群服务「" + serviceName + "」第 " + (cursor + 1)
                    + " 台实例（轮询），转发请求并等待结果");
            return picked.handle(request);
        }
        // 都找不到：分派器给出统一友好提示（客户端永远不会直接面对"服务不存在"的异常）
        return "无此服务：" + serviceName + "（请先注册）";
    }
}
