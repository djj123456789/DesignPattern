package com.example.designpattern.forwarderreceiver;

import java.util.function.Consumer;

/**
 * 【转发器-接收器模式】（Forwarder-Receiver，架构类）——接收器：只管"收包拆包"，校验后把消息分发给业务处理器，不关心消息是谁发的
 * <p>
 * 意图：把"发消息"与"收消息"拆成两个独立角色（转发器管发、接收器管收），
 *      两端通过消息结构体交流，互不关心对方的发送/接收细节，适合对等系统（谁都能既发又收）。
 * 角色：接收器（Receiver）——接收端角色，唯一职责是收下消息、拆包、转交业务处理。
 * 类结构：持有业务处理器 handler（java.util.function.Consumer&lt;Message&gt;，
 *         即"收一个 Message 干活"的回调）；被对等节点 PeerNode 组合使用。
 * 设计思路：业务处理以回调（把一个方法当参数传给别人，让别人在合适时机调它）形式注入，
 *         接收器因此不认识任何业务类——业务怎么处理可以随意更换，收发骨架不动；
 *         拆包时校验信封头，不合法直接拒收，体现接收侧"先验货再入库"的职责。
 * 适用场景：对等系统（每个节点既能发又能收）的接收侧，如聊天程序、分布式节点通信。
 * Socket 对照：网络编程里 Socket 的"接收"侧（InputStream.read 读到字节后拆帧、分发）
 *         就是本类角色的工业实现——收包、校验、交给上层协议处理，步骤一一对应。
 * 通俗理解：物流转运站的"收货站"——收到车先验单（校验信封头），拆包入库（反序列化），
 *         再按货品类型分发给对应部门（handler 分发）；谁发的货、怎么运来的都不归它管。
 */
public class Receiver {

    /** 业务处理器：收到合法消息后交给它干活（回调注入，接收器不认识具体业务） */
    private final Consumer<Message> handler;

    /**
     * 创建接收器：注入业务处理器
     * @param handler 业务处理器（收一个 Message 执行一段业务逻辑的回调）
     */
    public Receiver(Consumer<Message> handler) {
        this.handler = handler;
    }

    /**
     * 接收对象消息（变体一入口）：消息对象直接到达，跳过拆包，直接分发给处理器
     * @param message 到达的消息对象
     */
    public void receiveObject(Message message) {
        System.out.println("  [接收器] 收到对象消息（变体一，免拆包）");
        handler.accept(message);
    }

    /**
     * 接收线上格式（变体二入口）：先校验信封头、再拆包反序列化，最后分发给处理器
     * 职责说明：拆包失败时拒收（静默丢弃并提示），不让坏包流进业务——接收侧"先验货再入库"
     * @param envelope 线上格式信封，形如 "BEGIN|type|data|END"
     */
    public void receiveEnvelope(String envelope) {
        System.out.println("  [接收器] 收到信封（变体二，需拆包）");
        // 第 1 步：校验信封头尾——头尾不齐说明包不完整或被篡改，直接拒收
        if (envelope == null || !envelope.startsWith("BEGIN|") || !envelope.endsWith("|END")) {
            System.out.println("  [接收器] 拒收：信封头尾校验失败（包不完整或被篡改）→ " + envelope);
            return;
        }
        // 第 2 步：拆包——剥掉信封头尾，取出中间的线上格式
        String wire = envelope.substring("BEGIN|".length(), envelope.length() - "|END".length());
        System.out.println("  [接收器] 拆包成功，取出内容：" + wire);
        // 第 3 步：反序列化还原成消息对象
        Message message = Message.fromWireFormat(wire);
        if (message == null) {
            System.out.println("  [接收器] 拒收：内容格式不合法");
            return;
        }
        // 第 4 步：分发给业务处理器
        System.out.println("  [接收器] 分发消息给处理器：" + message);
        handler.accept(message);
    }
}
