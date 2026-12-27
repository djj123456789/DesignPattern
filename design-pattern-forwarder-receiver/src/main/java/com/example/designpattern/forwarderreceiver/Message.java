package com.example.designpattern.forwarderreceiver;

/**
 * 【转发器-接收器模式】（Forwarder-Receiver，架构类）——消息：在两端之间传递的数据包（类型 + 内容），可序列化成线上格式
 * <p>
 * 意图：把"发消息"与"收消息"拆成两个独立角色（转发器管发、接收器管收），
 *      两端通过消息结构体交流，互不关心对方的发送/接收细节，适合对等系统（谁都能既发又收）。
 * 角色：消息（Message）——模式的数据载体，不是收发角色，但收发两端都围绕它协作。
 * 类结构：持有 type（消息类型）与 data（消息内容）两个字段；
 *         提供 toWireFormat()/fromWireFormat() 一对方法，支持"对象 ↔ 线上字符串"的序列化与反序列化。
 * 设计思路：消息只当"包裹"，不带任何收发逻辑——发的人怎么打包、收的人怎么拆包都与它无关；
 *         序列化方法的存在，使同一份消息既能进程内直传（对象形式），
 *         也能变成字符串"走网络"（线上格式），这是变体二（模拟网络传输）的基础。
 * 适用场景：任何需要在对等节点间传递结构化数据的场景。
 * 网络对照：网络协议栈里的"报文"（packet）就是本类角色的工业实现——HTTP 报文有方法+报文头+报文体的结构，
 *         与 type + data 的设计一一对应。
 * 通俗理解：物流的"货箱"——发货方把货装进箱子（type 是货品类别、data 是货品内容），
 *         收货方收到箱子再开箱取货；箱子本身不管运输，谁运、谁拆是别人的事。
 */
public class Message {

    /** 消息类型：标识这条消息是干什么的，如 "order"、"log" */
    private final String type;

    /** 消息内容：消息携带的具体数据，如 "1001号订单已发货" */
    private final String data;

    /**
     * 创建消息：指定类型与内容
     * @param type 消息类型
     * @param data 消息内容
     */
    public Message(String type, String data) {
        this.type = type;
        this.data = data;
    }

    /**
     * 获取消息类型
     * @return 消息类型
     */
    public String getType() {
        return type;
    }

    /**
     * 获取消息内容
     * @return 消息内容
     */
    public String getData() {
        return data;
    }

    /**
     * 序列化成线上格式：把消息变成一条字符串，模拟"装车运输"时的载体形态
     * 格式约定：类型 + 分隔符 "|" + 内容，接收方按同一约定反序列化
     * @return 线上格式字符串，如 "order|1001号订单已发货"
     */
    public String toWireFormat() {
        return type + "|" + data;
    }

    /**
     * 从线上格式反序列化：按 "|" 拆分还原出消息对象（静态工厂：不 new 也能造对象的类方法）
     * @param wire 线上格式字符串，如 "order|1001号订单已发货"
     * @return 还原出的消息对象；格式不合法时返回 null
     */
    public static Message fromWireFormat(String wire) {
        if (wire == null || !wire.contains("|")) {
            return null;
        }
        int split = wire.indexOf('|');
        return new Message(wire.substring(0, split), wire.substring(split + 1));
    }

    /**
     * 文本化消息：便于演示程序打印
     * @return 形如 "消息[order] 1001号订单已发货" 的描述
     */
    @Override
    public String toString() {
        return "消息[" + type + "] " + data;
    }
}
