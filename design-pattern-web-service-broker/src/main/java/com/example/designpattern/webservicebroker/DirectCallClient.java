package com.example.designpattern.webservicebroker;

/**
 * 【Web 服务代理模式】(Web Service Broker，J2EE 模式)——变体对比：直连客户端（反例），绕过代理直接调用内部服务
 * 职责：演示"没有代理"时客户端直连内部服务的坏处——必须认识内部服务的地址（直接持有对象引用）、
 *      必须看懂内部格式（拿到的是"|"分隔原始串），内部服务一改格式或抛出内部异常，客户端立刻被波及。
 * 角色：反例写法——不是模式角色，是拿来和代理方案对比的"反面教材"。
 * 类结构：直接持有 InternalService 引用，绕过 WebServiceBroker；buyTicket() 里直接调用内部接口。
 * 设计思路：故意让"协议转换、异常处理"这些本应属于代理的杂活散落在客户端里，用来反衬
 *         WebServiceBroker 的价值：代理把这些杂活收拢在一处，客户端只管发 XML、收 XML；
 *         直连时内部系统一改版（改格式、改接口），所有直连客户端都要跟着改。
 * 适用场景：只用于对比演示，说明为什么现实系统不推荐客户端直连内部服务（耦合高、
 *         易泄漏内部细节、老系统一改版所有客户端都要跟着改）。
 * 通俗理解：不找旅行社的游客——自己摸进景区后门，被迫学景区内部行话（内部格式）、
 *         自己翻内部台账（解析原始字段），景区一改台账格式他就得重新学。
 */
public class DirectCallClient {

    /** 直连持有内部服务引用：游客自己摸进了景区后门 */
    private final InternalService internalService;

    /**
     * 构造直连客户端：直接绑定内部服务（绕过代理）
     *
     * @param internalService 景区内部服务
     */
    public DirectCallClient(InternalService internalService) {
        this.internalService = internalService;
    }

    /**
     * 直连购票：绕过代理直接喊内部服务（反例演示）
     * 职责：演示直连的两种坏处——拿到内部原始格式（客户端被迫自己看懂）、
     *      内部异常细节直接泼到客户端脸上（无隔离）。
     *
     * @param scenic     景区名
     * @param ticketType 票种
     */
    public void buyTicket(String scenic, String ticketType) {
        System.out.println("    [直连客户端] 绕过代理, 直接喊内部服务(被迫说内部行话)...");
        try {
            String internal = internalService.queryTicket(scenic, ticketType);
            // 客户端拿到的是内部"|"分隔串，得自己拆字段——协议转换的活落到了客户端头上
            System.out.println("    [直连客户端] 拿到内部原始格式: " + internal + "  ← 客户端被迫自己看懂它");
        } catch (RuntimeException e) {
            // 没有代理的隔离，内部异常细节（数据库错误码等）直接暴露给客户端
            System.out.println("    [直连客户端] 被内部异常泼了一脸: " + e.getMessage() + "  ← 内部细节直接暴露给客户端");
        }
    }
}
