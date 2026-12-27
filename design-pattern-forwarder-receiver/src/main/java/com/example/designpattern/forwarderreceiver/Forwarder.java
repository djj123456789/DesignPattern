package com.example.designpattern.forwarderreceiver;

/**
 * 【转发器-接收器模式】（Forwarder-Receiver，架构类）——转发器：只管"打包发送"，把消息交到对端，不关心对端如何处理
 * <p>
 * 意图：把"发消息"与"收消息"拆成两个独立角色（转发器管发、接收器管收），
 *      两端通过消息结构体交流，互不关心对方的发送/接收细节，适合对等系统（谁都能既发又收）。
 * 角色：转发器（Forwarder）——发送端角色，唯一职责是把消息送到对端接收器。
 * 类结构：持有对端接收器 Receiver 的引用（发往哪里）；
 *         被对等节点 PeerNode 组合使用；自身不认识也不调用对端的业务处理逻辑。
 * 设计思路：提供两种发送变体——sendDirect（变体一：进程内直接把 Message 对象交给对端）与
 *         packAndSend（变体二：先打包成带信封头的线上字符串再投递，模拟跨网络传输）；
 *         无论哪种，转发器都只负责"送出去"，拆包、处理、回执一概不管——收发彻底解耦。
 * 适用场景：对等系统（每个节点既能发又能收）的发送侧，如聊天程序、分布式节点通信。
 * Socket 对照：网络编程里 Socket 的"发送"侧（OutputStream.write）就是本类角色的工业实现——
 *         只把字节写出去，对方收不收、怎么解析是接收侧的事。
 * 通俗理解：物流转运站的"发货方"——把货打包、贴单、装车发出去，之后就撒手；
 *         货到没到、怎么入库（拆包），那是收货站（接收器）的活。
 */
public class Forwarder {

    /** 对端接收器：本转发器发送的目标（发货方只认这一个收货地址） */
    private Receiver peerReceiver;

    /**
     * 创建转发器：初始未指定对端，需通过 setPeer 建立"发货地址"
     */
    public Forwarder() {
        this.peerReceiver = null;
    }

    /**
     * 指定对端接收器：建立"发货方 → 收货站"的投递通道
     * @param peerReceiver 对端节点的接收器
     */
    public void setPeer(Receiver peerReceiver) {
        this.peerReceiver = peerReceiver;
    }

    /**
     * 直接投递（变体一）：不打包，把消息对象原样交给对端接收器——模拟同进程内的直接传递
     * 职责说明：转发器只做"送"这一个动作，消息的处理（拆包/分发）发生在对端接收器内部
     * @param message 要发送的消息
     */
    public void sendDirect(Message message) {
        System.out.println("  [转发器] 直接投递（变体一，对象直传）：" + message);
        peerReceiver.receiveObject(message);
    }

    /**
     * 打包发送（变体二）：先加信封头序列化，再投递线上格式——模拟跨网络传输
     * 打包规则：给消息套上 BEGIN/END 信封头，模拟网络协议给报文加帧头帧尾的过程
     * @param message 要发送的消息
     */
    public void packAndSend(Message message) {
        // 第 1 步：序列化 + 套信封（帧头 BEGIN、帧尾 END 让接收方知道一包的边界）
        String envelope = "BEGIN|" + message.toWireFormat() + "|END";
        System.out.println("  [转发器] 打包发车（变体二，加信封头序列化）：" + envelope);
        // 第 2 步：把线上格式交给对端接收器，此后不再参与
        peerReceiver.receiveEnvelope(envelope);
    }
}
