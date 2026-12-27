package com.example.designpattern.reactor;

/**
 * 【反应器模式】(Reactor，并发模式)——事件处理器接口（EventHandler）：处理某一类事件的统一约定
 * 职责：定义"处理事件"的统一契约——handle(Event)；具体处理器实现它，各管一类事件，
 *       反应器只认接口、不认具体处理器。
 * 角色：处理器（Handler）——模式中的"服务员"：反应器把事件交给它，它只负责自己那一类活。
 * 类结构：只有一个方法 handle(Event)，相当于 JDK 的 Consumer&lt;Event&gt;（白话：接收一个参数、
 *         无返回值的函数），但单独定义接口语义更清晰、模式角色更鲜明。
 * 设计思路：把"事件的处理逻辑"抽象成接口，反应器与具体处理器解耦——以后新增一类事件
 *         只需写一个新处理器并注册，反应器一行都不用改（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：所有"按类型分发"的框架都这样设计，如 Spring WebFlux 的 WebHandler、
 *         Netty 的 ChannelInboundHandler，都是"接口 + 注册"的同一套路。
 * 通俗理解：酒店前台的岗位手册——"接入住单的人要会办入住，接退房单的人要会办退房"；
 *         手册只规定"接到单子要会办"这个动作，具体怎么办由每个人自己学。
 */
public interface EventHandler {

    /**
     * 处理一条事件
     *
     * @param event 要处理的事件（含类型与数据）
     */
    void handle(Event event);
}
