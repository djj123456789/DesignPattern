package com.example.designpattern.chainofresponsibility;

/**
 * 【责任链模式】（Chain of Responsibility，行为型）——演示客户端
 * 职责：组装 经理→总监→总经理 的责任链，并提交请假申请观察逐级审批流转。
 * 角色：客户端（Client），只依赖抽象处理者 Handler，不感知链上具体节点。
 * 类结构：创建三个具体处理者对象，通过 Handler.setNext(...) 链式串接成链，
 *         所有请求统一从链头（经理）进入，由各节点自行决定处理或转交。
 * 设计思路：演示请求发送者（main）与接收者（具体审批人）彻底解耦——main 只
 *         喊一声"经理，处理这个请求"，后续流转完全是链条内部行为；对比把所有
 *         审批判断堆在客户端的写法，本模式把变化隔离在各个节点内部。
 * 适用场景：作为模式的演示/教学入口，也可作为真实业务中"提交申请"一方的
 *         调用示例参考。
 * 运行方式：java com.example.designpattern.chainofresponsibility.ChainOfResponsibilityDemo
 * 通俗理解：本类就是那个"递请假条的人"——他只把申请递给第一个人（经理），
 *         至于后面是经理批、总监批还是总经理批，他完全不打听，也打听不着
 *         （只认识抽象 Handler，不认识任何具体审批人）。这就是"层层审批
 *         请假条"对申请人的最大好处：链条内部随便增删调整，他递条子的动作不变。
 */
public class ChainOfResponsibilityDemo {

    /**
     * 演示入口：组装责任链，提交 2/5/10 天请假申请，观察链上审批流转。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 责任链模式（ChainOfResponsibility）演示 ==========");

        // 1. 组装责任链：经理 → 总监 → 总经理（setNext 返回下一个节点，链式才成立）
        // 演示特征：链的走向由客户端在运行时"拼接"决定，节点之间只通过抽象
        //          Handler 相连、互不知道彼此具体类型，加人减人只动这一处。
        // 白话：manager.setNext(director) 返回 director，紧接的 .setNext(generalManager)
        //       把总经理接在总监后面，得到 经理→总监→总经理 三级链
        Handler manager = new ManagerHandler();
        Handler director = new DirectorHandler();
        Handler generalManager = new GeneralManagerHandler();
        manager.setNext(director).setNext(generalManager);

        // 2. 依次提交 2 / 5 / 10 天的请假申请，请求总从链头（经理）进入
        for (int days : new int[]{2, 5, 10}) {
            System.out.println("提交请假申请：" + days + " 天");
            // 演示特征：请求沿职责链传递，直到某个处理者处理——2 天由经理处理、
            // 5 天经经理转交总监处理、10 天逐级转交直到总经理兜底处理
            manager.handleRequest(days);
            System.out.println("--------------------");
        }

        // 3. 新增演示：在 总监 与 总经理 之间插入 副总裁（VPHandler）节点
        // 演示特征：责任链"可灵活增减节点"——经理/总监/总经理三个既有类一行代码
        //         都不改，只需新建 VPHandler 并在组装链时插入，链条即升级为四级审批
        System.out.println("===== 扩展演示：链中插入副总裁节点 =====");
        Handler vp = new VPHandler();
        // 重新组装链条：逐条 setNext 把 vp 插在 director 之后、generalManager 之前
        manager.setNext(director);
        director.setNext(vp);
        vp.setNext(generalManager);

        // 3.1 提交 12 天请假：经理(≤3 天)、总监(≤7 天)均无权处理，由新插入的
        //     副总裁(≤15 天)审批，演示特征：新增节点自动参与链上审批流转
        System.out.println("提交请假申请：12 天");
        manager.handleRequest(12);
        System.out.println("--------------------");

        // 3.2 提交 30 天请假：经理→总监→副总裁逐级转交，最终仍由链尾总经理兜底
        // 演示特征：插入节点后链条依然有始有终，兜底节点保证任何请求都不会掉链
        System.out.println("提交请假申请：30 天");
        manager.handleRequest(30);
        System.out.println("--------------------");

        System.out.println("==================================================");
    }
}
