package com.example.designpattern.serviceactivator;

import java.util.HashMap;
import java.util.Map;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）——服务激活器：监听通道，消息一到就自动触发处理器
 * <p>
 * 职责：启动后台监听线程盯住消息通道，收到消息立刻按注册关系自动调用处理器，
 * 全程不需要任何组件手动调度——"消息到达"这个事件本身就是触发器。
 * <p>
 * 角色：服务激活器（Service Activator）——模式的核心角色。
 * <p>
 * 类结构：持有 MessageChannel；维护两张处理器注册表：默认处理器（所有消息兜底处理）与
 * 类型分发表 Map&lt;String, Processor&gt;（按消息类型路由）；start 启动后台线程
 * （循环 receive → 分发 → 处理），stop 投递停止哨兵并等待线程退出。
 * <p>
 * 设计思路：把"收到消息"与"调用服务"两个动作焊在一起（自动触发，无人工调度），
 * 组件之间从"A 直接调 B"变成"A 投递消息、激活器自动调 B"——
 * 投递方不知道谁在处理、什么时候处理（异步解耦）；支持两种分发变体：
 * 单默认处理器（简单场景）与按类型路由多处理器（对照 Spring Integration 的 router）。
 * <p>
 * 适用场景：对照 Spring Integration 的 service-activator / router 端点、
 * RabbitMQ @RabbitListener、Kafka 消费者（消息一到回调方法自动执行）。
 * <p>
 * 通俗理解：快递分拣机的感应器——包裹（消息）滑到感应器前，感应器"啪"地自动
 * 启动对应处理动作（分拣员上前处理），没有人在旁边喊"开工"；
 * 包裹没来，整条线就安静地等。
 */
public class ServiceActivator {

    /** 消息通道：激活器从这里取消息（由外部传入，激活器与通道解耦） */
    private final MessageChannel channel;

    /** 类型分发表：消息类型 → 处理器（变体二：按类型路由） */
    private final Map<String, Processor> typedHandlers = new HashMap<String, Processor>();

    /** 默认处理器：未匹配到类型分发时兜底处理（变体一：单处理器） */
    private Processor defaultHandler;

    /** 运行开关：volatile 保证多线程可见（后台线程能实时看到状态变化） */
    private volatile boolean running;

    /** 后台监听线程 */
    private Thread workerThread;

    /**
     * 构造激活器：绑定消息通道
     * @param channel 要监听的消息通道
     */
    public ServiceActivator(MessageChannel channel) {
        this.channel = channel;
    }

    /**
     * 注册默认处理器（变体一：单处理器场景）——所有消息默认交给它处理
     * @param processor 默认处理器
     */
    public void registerHandler(Processor processor) {
        this.defaultHandler = processor;
        System.out.println("  [激活器] 已注册默认处理器：" + processor.getClass().getSimpleName() + "（所有消息默认交给它）");
    }

    /**
     * 按消息类型注册处理器（变体二：按类型路由）——type 匹配的消息交给对应处理器
     * @param messageType 消息类型（如 ORDER / NOTIFICATION）
     * @param processor 该类型消息的处理器
     */
    public void registerHandler(String messageType, Processor processor) {
        typedHandlers.put(messageType, processor);
        System.out.println("  [激活器] 已注册类型分发：'" + messageType + "' → " + processor.getClass().getSimpleName());
    }

    /**
     * 启动激活器：起一条后台线程循环"取消息 → 分发给处理器"，不阻塞调用方
     */
    public void start() {
        running = true;
        workerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.println("  [激活器] 后台线程 " + Thread.currentThread().getName() + " 启动，开始监听通道...");
                while (running) {
                    try {
                        Message message = channel.receive();   // 通道空了就阻塞等待，不空转浪费 CPU
                        if (message.isStop()) {
                            System.out.println("  [激活器] 收到停止哨兵消息，结束监听");
                            break;
                        }
                        dispatch(message);                      // 消息一到 → 自动分发给处理器
                    } catch (InterruptedException e) {
                        System.out.println("  [激活器] 监听线程被中断，结束监听");
                        Thread.currentThread().interrupt();     // 恢复中断标记（良好的线程编程习惯）
                        break;
                    }
                }
            }
        }, "ServiceActivator-Worker");
        workerThread.setDaemon(true);   // 守护线程：主线程结束时它不阻止程序退出
        workerThread.start();
        System.out.println("  [激活器] 已启动，监听线程：" + workerThread.getName());
    }

    /**
     * 分发消息：先按类型查分发表，未命中再用默认处理器，两者都没有则丢弃并提示
     * @param message 收到的消息
     */
    private void dispatch(Message message) {
        Processor handler = typedHandlers.get(message.getType());
        if (handler == null) {
            handler = defaultHandler;    // 类型未注册 → 兜底用默认处理器
        }
        if (handler == null) {
            System.out.println("  [激活器] 没有可处理类型 '" + message.getType() + "' 的处理器，消息被丢弃：" + message);
            return;
        }
        System.out.println("  [激活器] 消息自动触发处理器 " + handler.getClass().getSimpleName() + "（类型 '" + message.getType() + "'）");
        handler.process(message);        // 自动调用：处理器不需要被任何组件手动调度
    }

    /**
     * 停止激活器：投递停止哨兵消息并等待监听线程退出（连"停止"都走消息通道）
     */
    public void stop() {
        try {
            channel.send(Message.stop());
            if (workerThread != null) {
                workerThread.join(2000); // 最多等 2 秒，让后台线程把停止消息处理完
            }
            running = false;
            System.out.println("  [激活器] 已停止");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
