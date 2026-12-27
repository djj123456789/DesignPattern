package com.example.designpattern.clientdispatcherserver;

/**
 * 【客户端-分派器-服务器模式】（Client-Dispatcher-Server，架构类）——客户端：只认识分派器，把服务名与请求交给它，坐等结果
 * <p>
 * 意图：在客户端与具体服务器之间插入一个分派器（dispatcher），客户端只认识分派器，
 *      由分派器按服务名定位具体服务器、转发请求并回传结果，客户端与服务器彻底解耦。
 * 角色：客户端（Client）——请求的发起方，也是结果的最终接收方。
 * 类结构：只持有分派器 Dispatcher 的引用；不持有、不认识任何具体服务器；
 *         被演示客户端 ClientDispatcherServerDemo 驱动。
 * 设计思路：客户端眼里只有一个对象（分派器）和一个动作（call）——
 *         "找谁处理"这件事被完整外包给分派器；新增服务器、更换服务器实例、
 *         甚至把服务器搬去别的机器（远程调用），客户端一行代码都不用改。
 * 适用场景：任何只依赖统一入口、不关心后端服务细节的调用方。
 * 网关对照：浏览器（客户端）只认识网关地址，从来不知道后面有几台用户服务——
 *         与本类"只认识分派器"的约束完全一致。
 * 通俗理解：拨 114 的"市民"——拨号、报需求、听答复，电话那头具体哪个接线员接的，
 *         他既不知道也不关心。
 */
public class Client {

    /** 分派器：客户端唯一的"熟人"（依赖面收窄到一个对象） */
    private final Dispatcher dispatcher;

    /**
     * 创建客户端：注入分派器
     * @param dispatcher 分派器（客户端与服务器之间的唯一通道）
     */
    public Client(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    /**
     * 发起请求：报上服务名与请求内容，把"找谁处理"交给分派器，自己只等结果
     * @param serviceName 服务名，如 "user"
     * @param request     请求内容
     * @return 服务器处理结果（由分派器原样带回）
     */
    public String call(String serviceName, String request) {
        System.out.println("  [客户端] 呼叫总机：服务「" + serviceName + "」请求「" + request + "」");
        String result = dispatcher.dispatch(serviceName, request);
        System.out.println("  [客户端] 收到答复：" + result);
        return result;
    }
}
