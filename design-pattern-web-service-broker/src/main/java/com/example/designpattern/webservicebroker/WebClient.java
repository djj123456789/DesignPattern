package com.example.designpattern.webservicebroker;

/**
 * 【Web 服务代理模式】(Web Service Broker，J2EE 模式)——Web 客户端：游客购票端，只按 Web 协议（XML）调用代理
 * 职责：构造标准的 XML 购票请求，发给 Web 服务代理（WebServiceBroker），收到 XML 响应后展示结果；
 *      对景区内部服务的存在、地址、内部格式一无所知。
 * 角色：客户端（Client）——模式的调用方：面向统一协议编程，背后是谁、在哪、怎么实现统统不关心。
 * 类结构：持有 WebServiceBroker 引用（只认代理这一个入口）；buyTicket() 内部负责拼 XML 请求
 *         与打印 XML 响应，不包含任何业务逻辑。
 * 设计思路：客户端只学一门"通用语言"（XML 协议），不管景区系统内部讲什么"方言"——将来换一家景区、
 *         内部系统改版，客户端的代码一行都不用动，这正是代理隔离带来的低耦合
 *         （耦合：两个东西互相依赖的紧密程度，越低越容易各自改动）。
 * 适用场景：电商调用支付网关、APP 调用后端聚合接口等"客户端只认标准协议"的通用场景。
 *         对照：Spring 的 RestTemplate（Spring 提供的 HTTP 调用模板）/ WebClient（Spring 5
 *         的响应式 HTTP 客户端）调用 REST 服务时，客户端只关心 URL 与报文格式，
 *         服务端内部实现完全隔离。
 * 通俗理解：游客——只会在旅行社柜台说"我要买泰山成人票"（发 XML 请求），拿到的是印好的
 *         统一门票（XML 响应）；景区大门朝哪开、售票系统长什么样，游客完全不用知道。
 */
public class WebClient {

    /** 只认代理这一个入口：客户端不持有也不关心内部服务 */
    private final WebServiceBroker broker;

    /**
     * 构造客户端：绑定要购票的旅行社代理
     *
     * @param broker 旅行社代理（Web 服务代理）
     */
    public WebClient(WebServiceBroker broker) {
        this.broker = broker;
    }

    /**
     * 购票：拼 XML 请求 → 发给代理 → 打印收到的 XML 响应
     * 职责：演示"客户端只按 Web 协议说话"——全程只见 XML，不见内部格式、不见内部异常。
     *
     * @param scenic     景区名
     * @param ticketType 票种
     */
    public void buyTicket(String scenic, String ticketType) {
        String request = "<request><scenic>" + scenic + "</scenic><ticketType>" + ticketType + "</ticketType></request>";
        System.out.println("    [客户端] 发送 XML 请求: " + request);
        String response = broker.handleRequest(request);
        System.out.println("    [客户端] 收到 XML 响应: " + response);
    }
}
