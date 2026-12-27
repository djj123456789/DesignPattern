package com.example.designpattern.webservicebroker;

/**
 * 【Web 服务代理模式】(Web Service Broker，J2EE 模式)——Web 服务代理：把内部服务包装成对外的 Web 服务
 * 职责：接收 Web 客户端发来的 XML 请求，解析出业务参数，转调内部服务（InternalService），
 *      再把内部格式的结果包装成 XML 响应返回；同时承担参数校验与安全隔离（内部异常不外泄）。
 * 角色：代理（Broker）——模式的核心：客户端与内部服务之间的唯一桥梁，两头说的话都由它翻译。
 * 类结构：持有 InternalService 引用；对外只暴露 handleRequest(String xml) 一个 Web 服务入口；
 *         解析与包装分别封装在私有方法 parseTag()/buildSuccessResponse()/buildErrorResponse() 中，
 *         客户端看不见内部实现细节。
 * 设计思路：代理做两件事——协议转换（XML 请求 ⇄ 内部格式调用，内部格式 ⇄ XML 响应）与
 *         安全隔离（客户端永远接触不到内部服务对象、看不到内部异常细节）；内部服务改了接口格式，
 *         只需改代理一处，所有 Web 客户端零改动。这与外观模式（用一个统一门面挡住背后一堆复杂系统）
 *         同源，但额外强调协议翻译与远程隔离。
 * 适用场景：把老系统包装成 SOAP（Simple Object Access Protocol，基于 XML 的 Web 服务报文协议）
 *         Web 服务对外销售能力、把内部 RPC（远程过程调用：像调本地方法一样调远程服务）接口
 *         包装成标准协议。对照：Spring WS 的 @Endpoint + @PayloadRoot 注解正是"把内部业务方法
 *         暴露为 SOAP 服务"的代理实现；JAX-WS（Java 官方 Web 服务规范）的 @WebService 注解同理。
 * 通俗理解：旅行社代售门票——游客只跟旅行社打交道（只认统一的 XML 门票协议），
 *         旅行社把游客的订票请求翻译成景区内部话，再把景区的内部回复翻译回游客听得懂的话；
 *         游客既不知道景区怎么存票，景区的内部毛病（系统报错）也不会原样吓到游客。
 */
public class WebServiceBroker {

    /** 被代理的内部服务：代理与它讲"内部话"，对外则只讲 XML */
    private final InternalService internalService;

    /**
     * 构造代理：绑定要包装的内部服务
     *
     * @param internalService 被包装的景区内部服务
     */
    public WebServiceBroker(InternalService internalService) {
        this.internalService = internalService;
    }

    /**
     * Web 服务入口：接收 XML 请求，走"校验 → 解析 → 转调内部服务 → 包装 XML 响应"四步
     * 职责：代理的全部对外能力都收敛在这一个方法里——客户端只认这一个入口，
     *      内部服务对客户端完全隐身。
     *
     * @param xmlRequest 客户端发来的 XML 请求字符串（如 &lt;request&gt;&lt;scenic&gt;泰山&lt;/scenic&gt;...&lt;/request&gt;）
     * @return XML 响应字符串（成功为 &lt;response&gt; 带业务数据；失败为带 code/message 的错误报文）
     */
    public String handleRequest(String xmlRequest) {
        System.out.println("    [代理] 收到 XML 请求: " + xmlRequest);
        // 第一步：协议校验——请求必须是合法 XML 结构，非法请求在"门口"就被拦下（安全隔离的第一道防线）
        if (xmlRequest == null || !xmlRequest.startsWith("<request>") || !xmlRequest.endsWith("</request>")) {
            return buildErrorResponse("400", "请求格式非法:必须是 request 标签包裹的完整结构");
        }
        // 第二步：解析 XML 请求，取出业务参数（协议转换的第一半：XML → 业务参数）
        String scenic = parseTag(xmlRequest, "scenic");
        String ticketType = parseTag(xmlRequest, "ticketType");
        if (scenic == null || ticketType == null) {
            return buildErrorResponse("400", "缺少必要参数 scenic/ticketType");
        }
        System.out.println("    [代理] 解析出业务参数: 景区=" + scenic + ", 票种=" + ticketType);
        try {
            // 第三步：转调内部服务（换成"内部话"说给景区听）
            System.out.println("    [代理] 转调景区内部服务(内部话: queryTicket)...");
            String internal = internalService.queryTicket(scenic, ticketType);
            // 第四步：把内部格式包装成 XML 响应（协议转换的第二半：内部格式 → XML）
            System.out.println("    [代理] 内部返回: " + internal + " → 包装成 XML 响应");
            return buildSuccessResponse(internal);
        } catch (RuntimeException e) {
            // 安全隔离：内部异常不外泄——客户端只看到友好的标准错误报文，内部错误细节（数据库错误码等）被吞掉
            System.out.println("    [代理] 捕获内部异常, 对外只报友好错误(内部细节不外泄)");
            return buildErrorResponse("500", "景区系统暂时无法服务,请稍后再试");
        }
    }

    /**
     * 解析 XML 标签内容（演示用极简解析：不引第三方库，只按 &lt;tag&gt;...&lt;/tag&gt; 截取）
     *
     * @param xml XML 字符串
     * @param tag 要提取的标签名
     * @return 标签内的文本；找不到标签时返回 null
     */
    private String parseTag(String xml, String tag) {
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int start = xml.indexOf(open);
        if (start < 0) {
            return null;
        }
        start += open.length();
        int end = xml.indexOf(close, start);
        if (end < 0) {
            return null;
        }
        return xml.substring(start, end);
    }

    /**
     * 把内部格式包装成成功 XML 响应（协议转换：内部"|"分隔串 → 结构化 XML）
     *
     * @param internal 内部格式结果（OK|景区|票种|票价|余量）
     * @return 成功 XML 响应字符串
     */
    private String buildSuccessResponse(String internal) {
        // 拆内部格式：OK|景区|票种|票价|余量（"\\|" 是正则里的转义，| 在正则中表示"或"，须转义）
        String[] parts = internal.split("\\|");
        return "<response><status>OK</status>"
                + "<scenic>" + parts[1] + "</scenic>"
                + "<ticketType>" + parts[2] + "</ticketType>"
                + "<price>" + parts[3] + "</price>"
                + "<remain>" + parts[4] + "</remain>"
                + "</response>";
    }

    /**
     * 构造错误 XML 响应（统一的错误报文格式，客户端只需按 code/message 处理）
     *
     * @param code    错误码（400 客户端请求错误 / 500 服务端内部错误）
     * @param message 对外友好的错误说明
     * @return 错误 XML 响应字符串
     */
    private String buildErrorResponse(String code, String message) {
        return "<response><status>ERROR</status><code>" + code + "</code><message>" + message + "</message></response>";
    }
}
