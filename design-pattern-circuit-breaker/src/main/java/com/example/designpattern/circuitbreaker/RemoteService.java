package com.example.designpattern.circuitbreaker;

/**
 * 【断路器】（Circuit Breaker，架构类）——远程服务接口：定义被保护服务的调用契约
 * 角色：被保护者（ProtectedService），断路器模式下被保护的外部服务。
 * 类结构：声明 call(request) 返回调用是否成功（false 表示失败）；
 *         被两个可预期故障变体实现——FlakyRemoteService（前 N 次失败）与
 *         PatternRemoteService（按固定成败序列循环）。
 * 设计思路：断路器不关心服务内部如何失败（超时、报错、宕机），
 *         只关心"这次调用成没成"——把结果抽象成布尔值，
 *         断路器即可对任何远程服务通用（数据库、HTTP 接口、消息队列都行）。
 * 适用场景：Resilience4j/Spring Cloud Circuit Breaker 包裹的 HTTP/RPC 调用即此形态；
 *         真实项目中以 Supplier/Function 形式交给断路器执行。
 * 通俗理解：就像"外卖平台只关心送到没送到"——不管商家是关门了、停电了还是做不出来
 *         （失败的千种原因），送到（true）没送到（false）一句话就能让平台决定要不要继续派单。
 */
public interface RemoteService {

    /**
     * 调用远程服务
     * @param request 请求内容（仅用于打印，便于演示观察）
     * @return 调用是否成功（false 表示失败）
     */
    boolean call(String request);
}
