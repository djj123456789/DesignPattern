package com.example.designpattern.serviceactivator;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）——消息通道：投递与取走消息的传送带
 * <p>
 * 职责：承接投递者 send 进来的消息，供激活器后台线程 receive 取走；
 * 基于 JDK 阻塞队列（BlockingQueue：队空时取会阻塞等待，直到有消息）。
 * <p>
 * 角色：消息通道（Message Channel）——模式的传输管道。
 * <p>
 * 类结构：内部持有 LinkedBlockingQueue&lt;Message&gt;；send 放入并打印、receive 取出并打印；
 * 两个方法都声明 throws InterruptedException（阻塞等待时被中断）。
 * <p>
 * 设计思路：通道是组件之间唯一的"接触面"——投递者不认识处理器，处理器不认识投递者，
 * 双方只认识通道，天然解耦（解耦：两边可以各自修改、替换，互不影响）；
 * 阻塞语义让激活器"没消息就安心等着"，不需要忙轮询（while(true) 反复空查）浪费 CPU。
 * <p>
 * 适用场景：对照 Spring Integration 的 MessageChannel、RabbitMQ/Kafka 的队列。
 * <p>
 * 通俗理解：快递分拣场的传送带——包裹（消息）放上去（send），
 * 传送带另一头的分拣员（激活器）顺手取走（receive）；传送带空了分拣员就歇着等，
 * 不用站在旁边干着急。
 */
public class MessageChannel {

    /** JDK 阻塞队列：队空时 receive 自动阻塞等待，线程安全由 JDK 保证 */
    private final BlockingQueue<Message> queue = new LinkedBlockingQueue<Message>();

    /**
     * 投递消息：放入通道后立即返回，不等待处理完成（投递与处理异步进行）
     * @param message 要投递的消息
     * @throws InterruptedException 等待队列空位时被中断
     */
    public void send(Message message) throws InterruptedException {
        queue.put(message);
        System.out.println("  [通道] 消息已进入通道：" + message);
    }

    /**
     * 取走消息：通道为空时阻塞等待，直到有消息到达（供激活器后台线程使用）
     * @return 通道里的下一条消息
     * @throws InterruptedException 阻塞等待时被中断
     */
    public Message receive() throws InterruptedException {
        Message message = queue.take();
        System.out.println("  [通道] 取出消息交给激活器：" + message);
        return message;
    }
}
