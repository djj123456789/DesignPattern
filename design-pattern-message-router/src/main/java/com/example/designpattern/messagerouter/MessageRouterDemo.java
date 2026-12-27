package com.example.designpattern.messagerouter;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——演示客户端：快递分拣机分拣包裹
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Message（消息）、MessageRouter（路由器）、OrderHandler/PaymentHandler（目标处理器）、DefaultHandler（默认通道）、HardcodedDispatcher（硬编码分发器反例）等模式角色组装起来跑一遍
 * 类结构：MessageRouterDemo 扮演编排者：创建路由器（MessageRouter）+ 默认通道（DefaultHandler），
 *         注册订单/支付两条路由规则，构造订单、支付、未知、大写别名四类消息演示分发，
 *         最后用硬编码分发器（HardcodedDispatcher）做变体对比。
 * 设计思路：演示按"正常路由 → 默认通道兜底 → 运行时注册新规则 → 变体对比"组织，
 *         每一步都印证"路由规则集中配置、消息发送方不关心目的地"这一核心思想。
 * 适用场景：教学演示，直观感受消息路由如何让"发送方只管发、目的地随便换"。
 * 运行方式：java com.example.designpattern.messagerouter.MessageRouterDemo
 * 通俗理解：看一台快递分拣机的运转——面单类型决定格口，没见过的类型滑进人工格口；
 *         再对比老式邮局里靠背口诀分拣的分拣员（if-else 反例）。
 */
public class MessageRouterDemo {

    /**
     * 程序入口：演示 订单/支付消息各被路由到对应处理器 → 未知类型走默认处理 → 变体对比
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 消息路由模式（Message Router）演示 ==========");
        System.out.println("场景：快递分拣机——包裹(消息)按面单类型(路由规则)自动滑向不同城市格口(目的地)\n");

        // 1. 搭建路由器：默认通道兜底 + 注册两条路由规则（订单 → OrderHandler、支付 → PaymentHandler）
        //    演示特征：路由规则集中配置在路由器的一张表里，发送方之后只把消息交给路由器，目的地是谁由表决定
        MessageRouter router = new MessageRouter(new DefaultHandler());
        System.out.println("【第一幕】搭建路由器并注册路由规则（路由规则集中配置）...");
        router.registerRoute("ORDER", new OrderHandler());
        router.registerRoute("PAYMENT", new PaymentHandler());

        // 2. 订单消息：按类型被路由到订单处理器
        //    演示特征：发送方不指定目的地，路由器查表分发——"发送方不关心目的地"的关键演示
        System.out.println("\n【第二幕】订单包裹上分拣机（类型 ORDER）...");
        router.route(new Message("ORDER", "订单号1001:泰山门票x2"));

        // 3. 支付消息：同一条分拣线，类型不同自动滑向支付格口
        //    演示特征：同一个 route() 入口，靠消息自带的类型标签决定去向——目的地处理器之间互不感知
        System.out.println("\n【第三幕】支付包裹上分拣机（类型 PAYMENT）...");
        router.route(new Message("PAYMENT", "流水号P9001:金额240元"));

        // 4. 未知类型：路由表查不到 → 默认通道兜底，绝不卡在传送带上
        //    演示特征：默认通道保证任何消息都有去处（兜底），路由器的可靠性由此而来
        System.out.println("\n【第四幕】来路不明的包裹（类型 LOGISTICS 未注册）...");
        router.route(new Message("LOGISTICS", "神秘包裹一件"));

        // 5. 运行时注册新规则：给大写别名 "ORDER2" 也指向订单处理器
        //    演示特征：路由规则是数据不是代码——运行时一行注册即生效，路由器与处理器源码一行未改（开闭原则）
        System.out.println("\n【第五幕】运行时新注册一条规则（大写别名 ORDER2 → 订单处理器）...");
        router.registerRoute("ORDER2", new OrderHandler());
        router.route(new Message("ORDER2", "订单号1002:黄山门票x1"));

        // 6. 变体对比：硬编码 if-else 分发器处理同样的消息——规则是代码不是数据，扩展要改源码
        //    演示特征：if-else 方案下"新增类型" = 改 dispatch() 源码；未知类型没有默认通道，只能就地丢弃
        System.out.println("\n【第六幕】变体对比：没有路由器, 硬编码 if-else 分发器上场...");
        HardcodedDispatcher dispatcher = new HardcodedDispatcher();
        dispatcher.dispatch(new Message("ORDER", "订单号1001:泰山门票x2"));
        dispatcher.dispatch(new Message("PAYMENT", "流水号P9001:金额240元"));
        dispatcher.dispatch(new Message("LOGISTICS", "神秘包裹一件"));
        System.out.println("    [对比] 想给分发器新增 LOGISTICS 类型? 必须改 dispatch() 源码; 而路由器只需 registerRoute() 一行");

        System.out.println("\n==================================================");
        System.out.println("总结：路由规则集中配置, 消息发送方不关心目的地；新目的地注册即接入, 老代码一行不改");
    }
}
