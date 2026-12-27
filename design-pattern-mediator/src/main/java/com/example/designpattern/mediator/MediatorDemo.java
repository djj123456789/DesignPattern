package com.example.designpattern.mediator;

/**
 * 【中介者模式】（Mediator，行为型）——演示客户端：群聊聊天室
 * 角色：客户端（Client），负责创建同事对象并触发交互。
 * 类结构：创建多个 User 同事对象后调用各自的 sendMessage(...)，由 ChatRoom
 *         中介者统一接收、格式化并转发；main 中从不出现"用户 A 直接调用用户 B"
 *         的代码。
 * 设计思路：演示中介者把网状协作收敛为星形协作的价值——客户端新增同事零成本
 *         （new 一个 User 即可），已有用户与聊天室的代码一行不改，交互规则的
 *         扩展只落在 ChatRoom 一处。
 * 适用场景：作为模式的演示/教学入口，也可作为"如何接入中介者发起协作"的
 *         客户端调用示例参考。
 * 演示场景：张三/李四/王五在群里聊天，每个人只向 ChatRoom 发消息，
 *           由聊天室统一转发展示，用户之间零引用、零耦合；
 *           若不引入中介者，3 个人两两通信要维护 3×2=6 条引用，
 *           中介者把网状多对多关系变为星形一对多关系。
 * <p>
 * 通俗理解：拉一个微信群——张三、李四、王五进群开聊，
 *         每个人都只把消息发到群里，由群统一转发，互相不用加好友；
 *         中途赵六扫码进群就能直接开聊，谁都不用改通讯录（零改动）。
 * 运行方式：java com.example.designpattern.mediator.MediatorDemo
 */
public class MediatorDemo {

    /**
     * 演示入口：创建多个用户通过聊天室群聊，并演示新增用户零改动。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 中介者模式（Mediator）演示 ==========");

        // 1. 创建 3 个用户：彼此之间没有任何引用，只认识聊天室这个中介者
        User zhangsan = new User("张三");
        User lisi = new User("李四");
        User wangwu = new User("王五");

        // 2. 用户各自 sendMessage，消息统一经 ChatRoom 转发展示
        // 演示特征：用户之间零直接引用，所有消息都先进入中介者再被统一广播
        zhangsan.sendMessage("大家好，我是张三");
        lisi.sendMessage("张三你好，我是李四");
        wangwu.sendMessage("我是王五，人都到齐了吗？");
        zhangsan.sendMessage("到齐了，明天 10 点会议室评审设计文档");
        lisi.sendMessage("收到！");

        // 3. 新增第 4 个用户：构造完成即可通过聊天室发言，已有用户代码一行不改
        // 演示特征：协作网络扩展（加人）不影响任何已有同事与中介者，体现解耦收益
        User zhaoliu = new User("赵六");
        zhaoliu.sendMessage("抱歉来晚了，我是新同事赵六");

        // 4. 新增演示：拉入一个全新同事类型——群公告机器人（BotUser）
        // 演示特征：新增同事不改中介者与其他同事——ChatRoom、User、张三/李四等
        //         既有代码一行未动，机器人继承 User 复用同一条消息通道即可上岗
        BotUser bot = new BotUser("群公告机器人");
        bot.sendAnnouncement("明天 10 点会议室评审设计文档，请准时参加！");

        // 5. 新增演示：机器人也能像普通用户一样发普通消息
        // 演示特征：同事类按职责独立演化——BotUser 本质仍是 User，与普通用户
        //         走同一通信链路，群成员之间依旧零直接引用
        bot.sendMessage("（机器人温馨提示：会议材料已上传群文件）");

        System.out.println("==================================================");
    }
}
