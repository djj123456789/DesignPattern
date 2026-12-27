package com.example.designpattern.webservicebroker;

/**
 * 【Web 服务代理模式】(Web Service Broker，J2EE 模式)——演示客户端：旅行社代售门票全流程
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 InternalService（内部服务）、
 *         WebServiceBroker（Web 服务代理）与 WebClient/DirectCallClient（两种客户端）等模式角色组装起来跑一遍。
 * 类结构：WebServiceBrokerDemo 扮演编排者：创建景区内部服务（InternalService）、旅行社代理
 *         （WebServiceBroker）、游客客户端（WebClient）与直连客户端（DirectCallClient 变体反例），
 *         按"正常购票 → 协议校验拦截 → 内部异常隔离 → 直连反例对比"四幕演示。
 * 设计思路：演示紧扣代理的两大职责——协议转换（客户端只收发 XML，内部只讲内部格式）与
 *         安全隔离（客户端拿不到内部服务、看不到内部异常）；最后用直连客户端做变体对比，
 *         让"为什么要多一层代理"一目了然。
 * 适用场景：教学演示，直观感受 Web 服务代理如何把内部系统包装成标准 Web 服务。
 * 运行方式：java com.example.designpattern.webservicebroker.WebServiceBrokerDemo
 * 通俗理解：先看旅行社规范接待游客的全过程（代理），再看不找旅行社、自己闯景区后门的游客
 *         有多狼狈（直连反例）。
 */
public class WebServiceBrokerDemo {

    /**
     * 程序入口：演示 客户端发 XML 请求 → 代理解析转调 → 内部服务处理 → 响应包装成 XML 返回
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== Web 服务代理模式（Web Service Broker）演示 ==========");
        System.out.println("场景：景区(内部服务)不直接对游客, 旅行社(代理)用统一门票格式(XML 协议)对游客售票\n");

        // 1. 搭建场景：景区内部服务 + 旅行社代理 + 游客客户端
        //    演示特征：内部服务与客户端之间隔着代理，双方互不认识——代理是唯一桥梁
        InternalService internalService = new InternalService();
        WebServiceBroker broker = new WebServiceBroker(internalService);
        WebClient client = new WebClient(broker);
        System.out.println("【第一幕】景区内部服务就绪, 旅行社代理开张, 游客客户端准备购票\n");

        // 2. 正常购票：客户端发 XML 请求 → 代理解析并转调内部服务 → 内部格式被包装成 XML 响应
        //    演示特征：协议转换——客户端全程只讲 XML（Web 协议），内部服务只讲内部格式（| 分隔字段），翻译全由代理完成
        System.out.println("【第二幕】游客正常购票（XML 请求 → 代理翻译 → 内部服务 → XML 响应）...");
        client.buyTicket("泰山", "成人票");

        // 3. 参数校验：发送一条畸形 XML（缺少闭合标签），代理直接拦截，内部服务根本不会被调用
        //    演示特征：代理在"门口"做协议校验，非法请求到不了内部服务——安全隔离的第一道防线
        System.out.println("\n【第三幕】客户端发来畸形 XML 请求（缺少闭合标签）...");
        System.out.println("    [主流程] 代理返回: "
                + broker.handleRequest("<request><scenic>泰山</scenic>"));

        // 4. 异常隔离：查询"已停业景区"会触发内部异常，代理把它翻译成友好的 XML 错误，内部细节不外泄
        //    演示特征：安全隔离——客户端只见"请稍后再试"，内部异常信息（数据库错误码等）被代理吞掉并转成标准错误报文
        System.out.println("\n【第四幕】查询内部已停业的景区（内部服务会抛内部异常）...");
        client.buyTicket("已停业景区", "成人票");

        // 5. 变体对比：直连客户端绕过代理直接喊内部服务——被迫看懂内部格式、被内部异常泼一脸
        //    演示特征：没有代理时，协议转换与异常处理全落到客户端头上，内部系统一改版客户端全要跟着改
        System.out.println("\n【第五幕】变体对比：不找旅行社, 直连客户端自己闯景区后门...");
        DirectCallClient directClient = new DirectCallClient(internalService);
        directClient.buyTicket("泰山", "成人票");
        directClient.buyTicket("已停业景区", "成人票");

        System.out.println("\n==================================================");
        System.out.println("总结：代理做协议转换与安全隔离, 内部实现不直接暴露；客户端只认 XML 协议, 内部系统随便改");
    }
}
