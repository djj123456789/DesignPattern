package com.example.designpattern.clientdispatcherserver;

/**
 * 【客户端-分派器-服务器模式】（Client-Dispatcher-Server，架构类）——演示客户端：客户拨 114 总机，
 * 两个请求被分派到两个服务器，并对比"单实例直派"与"集群轮询"两种分派变体
 * <p>
 * 意图：在客户端与具体服务器之间插入一个分派器（dispatcher），客户端只认识分派器，
 *      由分派器按服务名定位具体服务器、转发请求并回传结果，客户端与服务器彻底解耦。
 * 角色：客户端（Client）——驱动演示的调用方。
 * 类结构：装配分派器 Dispatcher、具体服务器 UserServer/OrderServer 与客户端 Client；
 *         通过注册表挂上服务，再让客户端发起多次 call() 观察分派路径。
 * 设计思路：两个变体对比——变体一（单实例映射）：一个服务名对应一台服务器，直接命中；
 *         变体二（同构集群 + 轮询）：同一服务名挂两台实例，请求轮流落到两台机器上
 *         （负载均衡的雏形）；另外演示未注册服务的统一兜底，证明分派器是请求的唯一关卡。
 *         与服务定位器模式对比：服务定位器只负责"找到并返回服务对象"，
 *         本模式的分派器还负责"转发请求 + 回传结果"，职责更重、解耦更彻底。
 * 适用场景：网关路由、负载均衡、远程调用分发的教学演示。
 * 通俗理解：114 总机——客户（客户端）拨总机（分派器），总机按业务转接对应部门（服务器），
 *         再把答复转述回来。
 * 运行方式：java com.example.designpattern.clientdispatcherserver.ClientDispatcherServerDemo
 */
public class ClientDispatcherServerDemo {

    /**
     * 程序入口：演示客户端-分派器-服务器模式——两个请求分派到两个服务器，对比两种分派变体
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 客户端-分派器-服务器模式（Client-Dispatcher-Server）演示 ==========");

        // 1. 装配：分派器 + 两个具体服务器 + 客户端
        //    演示特征：客户端只注入分派器，对具体服务器的存在一无所知
        Dispatcher dispatcher = new Dispatcher();
        Client client = new Client(dispatcher);
        System.out.println("1. 分派器与客户端就绪（客户端只认识分派器）");

        // 2. 注册服务：把两个具体服务器挂到分派器的注册表上
        //    演示特征：服务器以"服务名"入册，分派器按名查找——服务即数据，新增服务只动注册表
        System.out.println("2. 注册服务");
        dispatcher.register("user", new UserServer("用户服务器-1"));
        dispatcher.register("order", new OrderServer("订单服务器-1"));
        System.out.println();

        // 3. 变体一：单实例直派——客户端两个请求被分派器路由到两个不同服务器
        //    演示特征：分派器做服务定位与转发，客户端与具体服务器解耦
        System.out.println("--- 变体一：单实例直派（一个服务名对应一台服务器）---");
        client.call("user", "register 王五");
        System.out.println();
        client.call("order", "create 手机 x1");
        System.out.println();

        // 4. 未注册服务：分派器统一兜底提示，客户端不会碰到"找不到服务器"的异常
        //    演示特征：分派器是请求唯一关卡，未命中时由它给出友好答复
        System.out.println("--- 未注册服务：分派器统一兜底 ---");
        client.call("pay", "支付 100 元");
        System.out.println();

        // 5. 变体二：同构集群 + 轮询——同一服务名挂两台用户服务器实例，请求轮流落到两台机器
        //    演示特征：分派器按轮询策略选取实例并转发（负载均衡雏形），
        //    客户端两次请求打的"部门"不同，但它自己毫无察觉——实例扩容对客户端透明
        System.out.println("--- 变体二：同构集群 + 轮询（负载均衡雏形）---");
        dispatcher.registerCluster("user-ha", new UserServer("用户服务器-A"), new UserServer("用户服务器-B"));
        client.call("user-ha", "query 张三");
        client.call("user-ha", "query 李四");
        client.call("user-ha", "query 王五");

        System.out.println("==================================================");
        System.out.println("要点：分派器做服务定位与转发，客户端与具体服务器解耦；"
                + "相比服务定位器，本模式多了请求转发与结果回传");
    }
}
