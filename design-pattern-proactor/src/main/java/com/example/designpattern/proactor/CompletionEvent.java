package com.example.designpattern.proactor;

/**
 * 【前摄器模式】(Proactor，并发模式)——完成事件：异步操作完成后投递到完成队列的"取件通知单"
 * 意图：把"某个异步操作已完成"这件事打包成一个事件对象，放进前摄器的完成队列，
 *      由前摄器统一取出并按单子上登记的处理器回调——完成事件是前摄器运转的"邮件"。
 * 角色：完成事件（CompletionEvent）——前摄器模式中的消息载体（承载操作名、结果、处理器）。
 * 类结构：持有三个不可变字段：操作名 operationName、操作结果 result、完成处理器 handler；
 *         由异步操作 AsyncOperation 完成后创建并投递给前摄器，由前摄器取出并回调处理器。
 * 设计思路：事件对象把"谁完成了、结果是什么、通知谁"三件事打包在一起，前摄器
 *         拿到事件即可独立完成回调，不需要回头询问异步操作——队列中的事件
 *         天然按完成先后排列，先完成先通知（完成顺序与投递顺序无关）。
 * 适用场景：所有"完成通知"式异步框架的内部消息结构（IOCP 的完成包、消息队列的消息）。
 * 通俗理解：完成事件就是快递柜打出来的"取件码小票"——上面写着哪笔订单完成了、
 *         东西在哪、通知谁；柜子系统（前摄器）按票通知取件人，先到的先通知。
 */
public class CompletionEvent {

    /** 完成的操作名（哪个异步操作完成了） */
    private final String operationName;

    /** 操作结果（异步操作算出来的产出） */
    private final Object result;

    /** 完成处理器（要通知谁） */
    private final CompletionHandler handler;

    /**
     * 构造完成事件
     * @param operationName 完成的操作名
     * @param result        操作结果
     * @param handler       完成处理器
     */
    public CompletionEvent(String operationName, Object result, CompletionHandler handler) {
        this.operationName = operationName;
        this.result = result;
        this.handler = handler;
    }

    /**
     * 查询操作名
     * @return 操作名
     */
    public String getOperationName() {
        return operationName;
    }

    /**
     * 查询操作结果
     * @return 操作结果
     */
    public Object getResult() {
        return result;
    }

    /**
     * 查询完成处理器
     * @return 完成处理器
     */
    public CompletionHandler getHandler() {
        return handler;
    }
}
