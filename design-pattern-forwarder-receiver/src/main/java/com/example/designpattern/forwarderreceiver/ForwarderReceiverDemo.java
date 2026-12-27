package com.example.designpattern.forwarderreceiver;

/**
 * 【转发器-接收器模式】（Forwarder-Receiver，架构类）——演示客户端：两个对等节点互发消息，
 * 对比"对象直传"与"打包序列化"两种收发变体
 * <p>
 * 意图：把"发消息"与"收消息"拆成两个独立角色（转发器管发、接收器管收），
 *      两端通过消息结构体交流，互不关心对方的发送/接收细节，适合对等系统（谁都能既发又收）。
 * 角色：客户端（Client）——装配两个对等节点并驱动收发流程。
 * 类结构：创建对等节点 PeerNode A 与 B，用 connectTo() 建立双向通道；
 *         随后分别用 sendDirect（变体一）与 packAndSend（变体二）演示两种收发方式，
 *         最后把一条伪造信封直接投给接收器，演示接收侧校验拒收。
 * 设计思路：两个变体共用同一套"转发器管发、接收器管收"的骨架——变体一只换传输形态
 *         （对象直传 vs 线上字符串），收发两侧的职责边界完全不变，
 *         证明转发器与接收器解耦后，传输方式可以独立演化。
 * 适用场景：对等网络、聊天程序、分布式节点通信的教学演示。
 * 通俗理解：物流转运站——发货方（转发器）打包发车，收货站（接收器）拆包入库，
 *         两端各干各的；两个转运站地位平等，A 给 B 发货、B 也能给 A 回货。
 * 运行方式：java com.example.designpattern.forwarderreceiver.ForwarderReceiverDemo
 */
public class ForwarderReceiverDemo {

    /**
     * 程序入口：演示转发器-接收器模式——节点 A 与 B 互发消息，对比两种收发变体并演示拒收坏包
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 转发器-接收器模式（Forwarder-Receiver）演示 ==========");

        // 1. 创建两个对等节点：每个节点都内装"转发器（发）+ 接收器（收）"
        //    演示特征：节点天生既能发又能收，两端地位对等，不存在固定的"主从"
        PeerNode nodeA = new PeerNode("A");
        PeerNode nodeB = new PeerNode("B");
        System.out.println("1. 节点 A、B 就绪（各自内置转发器 + 接收器）");

        // 2. 建立双向通道：A 的转发器发往 B 的接收器，B 的转发器发往 A 的接收器
        //    演示特征：转发器只认识对端的接收器，收发两侧彻底解耦
        System.out.println("2. 建立双向通道");
        nodeA.connectTo(nodeB);
        System.out.println();

        // 3. 变体一：对象直传——A 连发两条消息，B 的接收器免拆包直接分发处理
        //    演示特征：转发器只管"送出去"，拆包与处理全在对方接收器内部完成
        System.out.println("--- 变体一：对象直传（进程内直接投递）---");
        nodeA.sendDirect("order", "1001号订单已发货");
        nodeA.sendDirect("log", "库存日志：手机 -1");
        System.out.println();

        // 4. B 回复 A：对等性的体现——刚才的收方现在变成发方，通道双向可用
        //    演示特征：对等系统中任何节点随时可发，收发角色在同一节点内由不同部件承担
        System.out.println("--- B 回复 A（对等：收方随时变发方）---");
        nodeB.sendDirect("ack", "订单 1001 已签收");
        System.out.println();

        // 5. 变体二：打包发送——A 把消息加信封头序列化后投递，B 的接收器拆包还原再分发
        //    演示特征：同一套收发骨架，只换传输形态（线上字符串），模拟跨网络传输；
        //    加信封头（帧头帧尾）正是网络协议标记包边界的手法
        System.out.println("--- 变体二：打包序列化（加信封头，模拟跨网络传输）---");
        nodeA.packAndSend("order", "1002号订单已发货");
        System.out.println();

        // 6. 坏包拒收：伪造一封缺帧尾的信封直接投给 B 的接收器
        //    演示特征：接收侧"先验货再入库"——校验不通过就不进业务，坏数据被挡在门外
        System.out.println("--- 坏包拒收：接收器校验信封头尾 ---");
        nodeB.getReceiver().receiveEnvelope("BEGIN|order|1003号订单已发货"); // 故意少一个 |END

        System.out.println("==================================================");
        System.out.println("要点：转发器管发、接收器管收，收发解耦，适合对等系统");
    }
}
