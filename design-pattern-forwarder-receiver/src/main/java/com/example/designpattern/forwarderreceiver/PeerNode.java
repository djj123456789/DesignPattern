package com.example.designpattern.forwarderreceiver;

/**
 * 【转发器-接收器模式】（Forwarder-Receiver，架构类）——对等节点：同时装备"转发器（发）+ 接收器（收）"，对等系统里的一个通信端点
 * <p>
 * 意图：把"发消息"与"收消息"拆成两个独立角色（转发器管发、接收器管收），
 *      两端通过消息结构体交流，互不关心对方的发送/接收细节，适合对等系统（谁都能既发又收）。
 * 角色：对等节点（Peer Node）——组合体角色，把转发器与接收器装进同一个通信端点，
 *      使每个节点既能发（转发器）又能收（接收器），地位完全对等。
 * 类结构：持有本节点的 Forwarder（发送侧）与 Receiver（接收侧）；
 *         通过 connectTo() 与另一节点互相绑定接收器，建立双向通道；
 *         被演示客户端 ForwarderReceiverDemo 驱动。
 * 设计思路：节点对外只暴露"连接 + 发送"两个动作，收包、拆包、分发的细节全部藏在
 *         内部接收器里；业务处理在创建节点时以回调（把一个方法当参数传给别人）注入，
 *         因此同一套收发骨架可以装进完全不同的业务。
 * 适用场景：对等网络（点对点通信）、聊天程序双人会话、分布式系统节点间通信。
 * Socket 对照：网络程序里"每个进程既是数据发送方又是接收方"的双工模型与本类一致——
 *         一个 Socket 连接的两端地位平等，都能发都能收。
 * 通俗理解：物流转运站——每个转运站同时有"发货部（转发器）"和"收货部（接收器）"，
 *         A 站的发货部发车到 B 站的收货部，反之亦然；两个站地位平等，谁都能给谁发货。
 */
public class PeerNode {

    /** 节点名：日志里区分身份，如 "A"、"B" */
    private final String name;

    /** 本节点的转发器：负责发 */
    private final Forwarder forwarder;

    /** 本节点的接收器：负责收 */
    private final Receiver receiver;

    /**
     * 创建对等节点：内部组装转发器与接收器，并注入本节点的业务处理逻辑（回调）
     * @param name 节点名
     */
    public PeerNode(final String name) {
        this.name = name;
        this.forwarder = new Forwarder();
        // 回调注入（lambda 写法）：收到消息后执行的业务就是"打印一条收货日志"；
        // 换成任何业务都可以，收发骨架不动——lambda 是"没有名字的方法实现"，正好当回调用
        this.receiver = new Receiver(message -> System.out.println("      [" + name + " 的业务处理] 收到并处理：" + message));
    }

    /**
     * 与另一节点建立双向通道：本节点转发器发往对方接收器，对方转发器发往本节点接收器
     * 职责说明：互连之后两个节点完全对等，谁先发、发几条都随意
     * @param peer 对端节点
     */
    public void connectTo(PeerNode peer) {
        forwarder.setPeer(peer.receiver);
        peer.forwarder.setPeer(this.receiver);
        System.out.println("  通道建立：" + name + " ←→ " + peer.name + "（双向互通，地位对等）");
    }

    /**
     * 直接发送（变体一：对象直传）
     * @param type 消息类型
     * @param data 消息内容
     */
    public void sendDirect(String type, String data) {
        System.out.println("[" + name + "] 发起直接发送");
        forwarder.sendDirect(new Message(type, data));
    }

    /**
     * 打包发送（变体二：加信封头序列化）
     * @param type 消息类型
     * @param data 消息内容
     */
    public void packAndSend(String type, String data) {
        System.out.println("[" + name + "] 发起打包发送");
        forwarder.packAndSend(new Message(type, data));
    }

    /**
     * 获取本节点接收器：供演示程序把"伪造信封"直接投给接收器（模拟网络上的坏包）
     * @return 本节点的接收器
     */
    public Receiver getReceiver() {
        return receiver;
    }

    /**
     * 获取节点名
     * @return 节点名
     */
    public String getName() {
        return name;
    }
}
