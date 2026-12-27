package com.example.designpattern.threadpermessage;

/**
 * 【每消息一线程模式】(Thread Per Message，并发模式)——宿主（Host）：受理一条消息就派一条新线程
 * 职责：接收请求消息，立刻新开一条线程交给 Helper 处理，自己马上返回继续接下一单——
 *      调用方（老板）永远不被慢活卡住。
 * 角色：宿主（Host）——模式的枢纽：对调用方提供 handle()，对内负责"每消息一线程"的派单。
 * 类结构：持有一个 Helper；handle(Request) 三步走——打印"已受理"、new 一条命名线程（店员-订单号）、
 *      线程里跑 helper.process(request)、立即返回线程引用（供调用方 join 等待收尾）。
 * 设计思路："受理"和"处理"在时间上彻底分开：handle 的耗时只有"开线程"那零点几毫秒，
 *      而处理要 300ms——老板的接单速度从此只受自己手速限制，不再被做菜速度拖累。
 *      代价是每单一条线程：并发量一大，线程数暴涨、创建开销与内存吃紧——所以模式适合
 *      "响应速度优先、单任务轻量"的场景。
 * 适用场景（对照真实框架）：Tomcat 的 BIO 连接器就是每连接一线程（一个连接配一条专用线程，
 *      连接少时响应极快，连接一多线程就爆）；Java 8 时代最简单的异步写法就是 new Thread。
 *      生产上量大时通常升级为线程池版（本模块 PoolHost 变体）或 NIO。
 * 通俗理解：饭馆老板——每接一个外卖电话（handle 收到消息），就冲后厨喊一个新来的店员
 *      （new Thread）去做这单，自己马上接下一个电话；店里忙不忙，老板的接单速度都不受影响。
 */
public class Host {

    /** 实际处理者：所有店员线程都调用它干活 */
    private final Helper helper = new Helper();

    /**
     * 受理一条消息：开一条新线程处理它，并立即返回（变体一：每消息 new Thread 的教科书版）
     * 说明：返回线程引用是为了让调用方在需要收尾时 join 等待；平时调用方可以完全无视返回值。
     *
     * @param request 要受理的消息
     * @return 处理该消息的线程引用（已 start，供调用方 join 等待收尾）
     */
    public Thread handle(Request request) {
        System.out.println("老板已受理 " + request + "，派新店员线程处理并立即返回");
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                helper.process(request); // 新店员上岗：独自处理这一条消息
            }
        }, "店员-" + request.getOrderId());
        worker.start(); // 开跑
        return worker;  // 立即返回：handle 的耗时约等于"开线程"的零点几毫秒
    }
}
