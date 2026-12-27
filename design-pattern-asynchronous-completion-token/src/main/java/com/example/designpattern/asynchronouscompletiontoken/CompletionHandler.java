package com.example.designpattern.asynchronouscompletiontoken;

/**
 * 【异步完成令牌模式】(Asynchronous Completion Token，并发类)——完成回调接口：操作完成后凭令牌被通知的"接线口"
 * 意图：把"操作完成后要做什么"抽象成一个可替换的回调——异步操作完成时，
 *      系统拿着令牌找到对应的回调并执行，调用方不用傻等。
 * 角色：完成回调（Completion Handler）——完成后被令牌触发的处理动作。
 * 类结构：只有一个方法 onCompleted(token, result)；与 JDK 的 java.nio.channels.CompletionHandler
 *         同名同义（其 completed/failed 双回调的简化版）；由 AsynchronousCompletionTokenDemo
 *         以 lambda（可写成匿名函数的表达式）方式提供实现，被 AsyncToken.notifyCompleted 触发。
 * 设计思路：回调把"做什么"与"何时做"解耦——提交时留下"做"（回调），完成时由系统
 *         决定"何时"（后台线程完成那一刻）。onCompleted 同时把令牌和结果都传进来，
 *         回调里想查"当初是什么操作"（token.getOperationName）想拿"结果是什么"都行。
 * 适用场景（真实框架对照）：JDK NIO2 的 CompletionHandler&lt;V,A&gt;（异步文件/网络 IO 完成回调）、
 *         Netty 的 ChannelFutureListener（IO 操作完成监听）；Spring 的 @Async 方法返回
 *         ListenableFuture 后 addCallback 也是"完成后回调"的同一思路。
 * 通俗理解：干洗店的"电话通知单"——送洗时留个电话（回调），衣服洗好店员打过来
 *         （onCompleted），顺便告诉你"取衣牌号 XX 的衣服好了"（令牌+结果一并送达）。
 */
public interface CompletionHandler {

    /**
     * 完成回调：异步操作完成时由令牌触发，携带令牌与结果
     *
     * @param token  本次操作对应的令牌（凭它可以知道"当初是什么操作"）
     * @param result 操作产出的结果
     */
    void onCompleted(AsyncToken token, Object result);
}
