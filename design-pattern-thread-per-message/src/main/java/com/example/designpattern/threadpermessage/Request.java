package com.example.designpattern.threadpermessage;

/**
 * 【每消息一线程模式】(Thread Per Message，并发模式)——请求（Request）：一条待处理的消息
 * 职责：封装一笔业务消息（订单号 + 内容），由 Host 受理后交给新开的线程处理；自身零逻辑、纯载体。
 * 角色：请求/消息（Request）——模式的"货"：Client 发出、Host 受理、Helper 处理，三方都围绕它转。
 * 类结构：两个只读字段 orderId（订单号）、content（内容）；构造时一次性赋值（不可变），提供 getter 与 toString()。
 * 设计思路：消息做成不可变数据（白话：造好不许改）——消息要被多个线程经手（主线程创建、
 *      店员线程处理），不可变保证谁读都一样，天然线程安全，省去同步的麻烦。
 * 适用场景：任何线程间传递的请求/消息载体：订单、事件、指令、HTTP 请求体 DTO。
 * 通俗理解：外卖订单小票——老板（Host）接单写下小票（Request），递给新来的店员（新线程）；
 *      小票上只写"几号单、什么菜"，谁拿着小票谁照着做，小票本身不会变。
 */
public class Request {

    /** 订单号：受理时分配，只读（final） */
    private final int orderId;

    /** 订单内容：只读（final） */
    private final String content;

    /**
     * 构造一条请求消息
     *
     * @param orderId 订单号（仅用于打印标识）
     * @param content 订单内容（菜名等）
     */
    public Request(int orderId, String content) {
        this.orderId = orderId;
        this.content = content;
    }

    /**
     * 获取订单号
     *
     * @return 订单号
     */
    public int getOrderId() {
        return orderId;
    }

    /**
     * 获取订单内容
     *
     * @return 订单内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 转成可读字符串：演示打印用
     *
     * @return 形如 请求#1（宫保鸡丁） 的字符串
     */
    @Override
    public String toString() {
        return "请求#" + orderId + "（" + content + "）";
    }
}
