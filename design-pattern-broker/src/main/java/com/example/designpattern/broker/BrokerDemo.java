package com.example.designpattern.broker;

/**
 * 【代理架构模式】（Broker，架构类）——演示客户端：先对比"无 Broker 直连"的痛点，再演示注册 → 转发 → 免改代码新增服务的完整链路
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Broker（代理）、UserServer/OrderServer/PayServer（服务提供者）、Client（客户端）等模式角色组装起来跑一遍
 * <p>
 * 意图：直观演示"客户端与服务端都只认识 Broker"带来的解耦收益，
 *      并点明代理架构（架构级中转站）与代理模式（对象级替身）的区别。
 * 类结构：BrokerDemo 扮演编排者（相当于真实系统中的运维/启动脚本）：
 *         场景一直接 new 出服务端并直连调用（无 Broker 的变体对比）；
 *         场景二起创建 Broker 并注册 UserServer/OrderServer，再创建只认识 Broker 的 Client；
 *         后期注册 PayServer 演示"新增服务零改动"。
 * 设计思路：演示按"先痛后爽"组织——先演无 Broker 时客户端必须自己认识每个服务端，
 *         再演有 Broker 后客户端只报服务名即可，最后用"新增 PayServer 只注册一行、
 *         Broker 与 Client 一行不改"证明架构级解耦的扩展价值。
 * 适用场景：教学演示，直观感受消息中间件/RPC 总线"统一中转"带来的解耦与扩展性。
 * 运行方式：java com.example.designpattern.broker.BrokerDemo
 * 通俗理解：先演一场"买卖双方私下接头、买家要挨个认识房东"的老式交易，
 *         再演一场"都走中介、买家只认中介一家"的省心交易，高下立判。
 */
public class BrokerDemo {

    /**
     * 程序入口：对比直连与经 Broker 转发，并演示注册、路由转发、免改代码新增服务、未注册服务兜底
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 代理架构模式（Broker）演示 ==========");
        System.out.println("核心思想：客户端与服务端彼此不认识，都只与中央代理 Broker 通信，由 Broker 按服务名路由转发\n");

        // ---- 场景一：变体对比——没有 Broker，客户端直连服务端 ----
        // 演示特征：无 Broker 时客户端必须自己 new 出（认识）每一个服务端，服务端一多客户端就失控；
        //          这是代理架构要解决的痛点，与后面的"只认 Broker"形成对照
        System.out.println("【场景一】变体对比：没有 Broker，客户端直接创建并调用服务端（必须认识每个服务）...");
        UserServer directUser = new UserServer();
        OrderServer directOrder = new OrderServer();
        System.out.println("  直连用户服务 → " + directUser.execute("查询用户 uid=1001"));
        System.out.println("  直连订单服务 → " + directOrder.execute("创建订单 orderId=9001"));
        System.out.println("  痛点：客户端要认识每一个服务端；新增一个服务，客户端代码就要跟着改；服务端一多，客户端一团乱麻\n");

        // ---- 场景二：创建 Broker 并注册服务（服务端只登记、不露面） ----
        // 演示特征：服务端通过 register() 把自己的名字登记进 Broker 注册表，
        //          从此客户端只需要知道"服务名"，不再需要知道服务端对象本身
        System.out.println("【场景二】创建 Broker，服务端上线登记（register）...");
        Broker broker = new Broker();
        broker.register("user", new UserServer());   // 用户服务登记为 "user"
        broker.register("order", new OrderServer()); // 订单服务登记为 "order"

        // ---- 场景三：客户端只认 Broker——报个服务名就能调服务 ----
        // 演示特征：Client 构造时只注入 Broker（不认识任何 Server），
        //          调用时只报"服务名 + 请求"，由 Broker 查注册表路由转发——客户端与服务端彻底解耦
        System.out.println("\n【场景三】客户端（只持 Broker 引用）调用用户服务...");
        Client client = new Client(broker);
        System.out.println("  → 响应：" + client.callService("user", "查询用户 uid=1001"));

        // ---- 场景四：同一个客户端换一个服务名，自动改投另一个服务 ----
        // 演示特征：客户端调不同服务的方式完全一致——只换服务名，Broker 自动按名分派
        System.out.println("\n【场景四】同一个客户端换报 " + "\"order\"" + "，Broker 自动改投订单服务...");
        System.out.println("  → 响应：" + client.callService("order", "创建订单 orderId=9001"));

        // ---- 场景五：新增服务只需注册，Broker 与 Client 一行不改 ----
        // 演示特征：开闭原则（扩展开放、修改关闭）——新增 PayServer 只做两件事：
        //          新写一个实现类 + 注册一行；Client 与 Broker 的代码零修改即可调用新服务
        //          （对比场景一：直连时代新增服务必须改客户端代码）
        System.out.println("\n【场景五】新增支付服务：只注册一行，Broker 与 Client 代码零修改...");
        broker.register("pay", new PayServer());
        System.out.println("  → 响应：" + client.callService("pay", "支付订单 orderId=9001"));

        // ---- 场景六：调用未注册的服务名——Broker 兜底提示 ----
        // 演示特征：中转站的健壮性——查无此服务时由 Broker 给出明确答复，客户端不会拿到空结果
        System.out.println("\n【场景六】调用未注册的服务名（Broker 查无此服务时的兜底）...");
        System.out.println("  → 响应：" + client.callService("logistics", "查询物流 lsn=001"));

        System.out.println("\n==================================================");
        System.out.println("总结：客户端与服务端互不相识，都只认 Broker；转发按服务名路由，新增服务只注册不改造");
        System.out.println("对比：代理架构（Broker）是架构级中转站（一对多、按名路由、消息中转）；");
        System.out.println("      代理模式（Proxy）是对象级替身（一对一、控制对真身的访问）。");
    }
}
