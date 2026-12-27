package com.example.designpattern.messagerouter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【消息路由模式】(Message Router，EIP 企业集成模式)——消息路由器：持路由规则表，按消息类型分发
 * 职责：维护"消息类型 → 处理器"路由规则表（Map），route() 时按消息的 type 查表分发；
 *      未注册类型自动转入默认通道（DefaultHandler），保证任何消息都有去处。
 * 角色：路由器（Router）——模式的核心：唯一的"分拣决策点"，消息发送方与目的地都只与它打交道。
 * 类结构：持有 Map&lt;String, MessageHandler&gt; 路由规则表与 DefaultHandler 默认通道；
 *         对外提供 registerRoute()（注册规则）与 route()（分发消息）两个入口。
 * 设计思路：路由规则集中配置（规则是"数据"而不是"代码"，对比硬编码 if-else 分发），
 *         发送方只把消息交给路由器、不关心目的地是谁——目的地增删改，发送方零感知；
 *         未注册类型走默认通道（兜底），路由器永不"拒收"。
 * 适用场景：企业集成中按消息类型分发到不同业务系统。对照：Spring Integration 的
 *         Router（@Router 注解 + 路由表达式）、Kafka 中按 topic（消息主题：消息的分类管道）
 *         分发、RabbitMQ 的 topic exchange（按路由键匹配规则分发到不同队列）。
 * 通俗理解：快递分拣机——包裹（消息）放上分拣机，机器只扫一眼面单类型（type），
 *         按事先设定好的格口表（路由表）自动滑向对应城市格口；面单上没见过的类型，
 *         统一滑进"人工处理"格口（默认通道），绝不卡在传送带上。
 */
public class MessageRouter {

    /** 路由规则表：消息类型 → 处理器（LinkedHashMap 保持注册顺序，打印时更直观） */
    private final Map<String, MessageHandler> routes = new LinkedHashMap<String, MessageHandler>();
    /** 默认通道：未注册类型的兜底去处 */
    private final MessageHandler defaultHandler;

    /**
     * 构造路由器：绑定默认通道（兜底去处）
     *
     * @param defaultHandler 默认通道处理器（处理所有未注册类型的消息）
     */
    public MessageRouter(MessageHandler defaultHandler) {
        this.defaultHandler = defaultHandler;
    }

    /**
     * 注册路由规则：把"消息类型 → 处理器"的对照关系登记进路由表
     * 职责：规则的唯一入口——新增目的地只需注册一行，路由器与既有处理器源码一行不改。
     *
     * @param type    消息类型
     * @param handler 该类型对应的处理器
     */
    public void registerRoute(String type, MessageHandler handler) {
        routes.put(type, handler);
        System.out.println("    [路由器] 注册路由规则: 类型[" + type + "] → " + handler.getClass().getSimpleName());
    }

    /**
     * 路由分发：按消息类型查表分发；未注册类型转入默认通道
     * 职责：路由器唯一的动作——读消息类型标签、查路由表、把消息交给对应处理器。
     *
     * @param message 待分发的消息
     */
    public void route(Message message) {
        MessageHandler handler = routes.get(message.getType());
        if (handler == null) {
            // 未注册类型 → 默认通道兜底：路由器永不拒收，任何消息都有去处
            System.out.println("    [路由器] 类型[" + message.getType() + "] 未注册, 转入默认通道...");
            defaultHandler.handle(message);
            return;
        }
        System.out.println("    [路由器] 消息(" + message + ") 按规则分发 → " + handler.getClass().getSimpleName());
        handler.handle(message);
    }
}
