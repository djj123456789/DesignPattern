package com.example.designpattern.proactor;

/**
 * 【前摄器模式】(Proactor，并发模式)——完成处理器：异步操作完成后被系统回调、负责"收拾结果"的一方
 * 意图：发起方把异步操作投递给系统后就自由了；操作真正完成时，由系统（前摄器）
 *      统一回调完成处理器，把结果交给它处理——"系统通知我来处理"。
 * 角色：完成处理器（CompletionHandler）——前摄器模式中的结果消费者，完成回调的统一契约（接口）。
 * 类结构：被具体处理器 LogCompletionHandler 实现；被异步操作 AsyncOperation 持有，
 *         完成后由前摄器 Proactor 从完成队列取出完成事件并回调 onCompleted()。
 * 设计思路：把"发起操作"与"处理结果"解耦——发起方只管投递，结果由处理器按自己的
 *         逻辑收拾（打印、写库、回填页面均可）；处理器不关心操作是何时、由哪条线程完成的。
 * 适用场景：异步 IO 的结果处理（读盘完成、网络响应到达）、异步任务的收尾动作。
 * 框架对照：Windows IOCP 的完成回调、Netty 异步操作的回调监听器（ChannelFuture 的
 *          Listener）、JDK 7 NIO.2 的 java.nio.channels.CompletionHandler（同名同思想）。
 * 通俗理解：本接口就是"取件人"标准——快递放进快递柜（操作完成）后，柜子系统按
 *         预留电话（回调）通知取件人；取件人接到通知（onCompleted）去把包裹取走。
 */
public interface CompletionHandler {

    /**
     * 完成回调：异步操作完成后，由系统（前摄器）调用本方法把结果交给处理器
     * @param result 异步操作的产出结果（由异步操作计算得到）
     */
    void onCompleted(Object result);
}
