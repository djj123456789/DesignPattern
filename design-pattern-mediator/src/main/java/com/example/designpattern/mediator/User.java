package com.example.designpattern.mediator;

/**
 * 【中介者模式】（Mediator，行为型）——同事类：聊天室用户
 * 意图：用一个中介对象封装一系列对象之间的交互，使各对象不需要显式地相互引用，
 *       从而使其耦合松散，并且可以独立地改变它们之间的交互。
 * 角色：同事类（Colleague）
 * 类结构：只持有自己的用户名，不持有任何其他用户或聊天室的字段引用；发消息时
 *         直接把自身（this）与消息内容交给中介者 ChatRoom.showMessage(...)，
 *         由聊天室读取用户名并统一广播。
 * 设计思路：同事类之间零直接依赖——新增、删除用户对其他人没有任何影响；同事类
 *         可以独立演化（如增加昵称、头像），只要"能向中介者提交自己"的契约不变，
 *         整个协作网络就不受影响。
 * 适用场景：任何"只需要与中介者打交道、不应直接耦合其他同事"的协作参与者
 *         （聊天用户、航班、GUI 控件、订单与库存/物流部门等）。
 * 说明：User 只认识 ChatRoom 一个中介者，不认识任何其他用户；
 *       没有中介者时 N 个用户两两互发消息需要 N×(N-1) 条引用，
 *       有了中介者后 N 条引用收敛为 1 对 N 的星形关系。
 * <p>
 * 通俗理解：群成员——你的通讯录里只存了"群"这一个入口，
 *         没有存任何群友的微信号；
 *         想说话就往群里发一句（把自己和消息交给聊天室），
 *         至于群里还有谁、消息怎么转发，全交给群处理。
 */
public class User {

    /** 用户名 */
    private String name;

    /**
     * 构造一个聊天室用户。
     *
     * @param name 用户名
     */
    public User(String name) {
        this.name = name;
    }

    /**
     * 获取用户名。
     *
     * @return 用户名
     */
    public String getName() {
        return name;
    }

    /**
     * 发送消息：不直接发给目标用户，而是统一委托聊天室转发
     *
     * @param message 消息内容
     */
    public void sendMessage(String message) {
        // 把"自己 + 消息"交给中介者，由聊天室统一处理转发与展示，用户互不直连
        ChatRoom.showMessage(this, message);
    }
}
