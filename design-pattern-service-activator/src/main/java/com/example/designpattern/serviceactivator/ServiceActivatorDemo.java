package com.example.designpattern.serviceactivator;

/**
 * 【服务激活器模式】（Service Activator，J2EE/企业集成模式）模式演示：
 * 启动激活器后不停投递订单消息，消息一到通道就被后台线程自动处理，投递方只管投；
 * 再用"按类型路由"变体演示多处理器分发，最后投递停止哨兵优雅收工。
 * <p>
 * 职责：作为程序入口，演示服务激活器"消息驱动、自动触发、组件互不直接调用"的完整机制。
 * <p>
 * 角色：客户端（Client）——扮演投递消息的业务方。
 * <p>
 * 类结构：本类先建"通道 + 激活器 + 默认订单处理器"演示单处理器变体，
 * 再建"类型分发版激活器"演示按类型路由变体；
 * 通过对比主线程与后台线程的输出，直观看到"投递即返回、处理在后台自动发生"。
 * <p>
 * 设计思路：演示分三段——单处理器自动触发、多处理器按类型分发、停止哨兵收工；
 * 全程没有任何"A 直接调用 B"的代码，所有动作都由"消息到达"自动触发。
 * <p>
 * 适用场景：理解 Spring Integration、RabbitMQ/Kafka 消费模型（消息一到回调自动执行）的入门演示。
 * <p>
 * 通俗理解：往分拣线上不停放包裹，每放一个，传送带那头的分拣员就自动拿走处理——
 * 放包裹的人从头到尾没跟分拣员说过一句话，更不知道他叫什么、什么时候开工。
 * <p>
 * 运行方式：java com.example.designpattern.serviceactivator.ServiceActivatorDemo
 */
public class ServiceActivatorDemo {

    /**
     * 程序入口：演示单处理器自动触发、按类型路由分发、停止哨兵收工三个阶段
     * @param args 命令行参数（本演示未使用）
     * @throws InterruptedException 演示中人为让主线程小睡片刻时被打断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 服务激活器（Service Activator）演示 ==========");

        // ===== 第一部分：单处理器变体 =====
        System.out.println("[第一部分：单处理器——所有消息自动触发同一个处理器]");

        // 1. 搭好"通道 + 激活器 + 处理器"三件套并启动：演示"激活器启动后开始监听通道"——
        //    处理器不主动取消息，只等激活器自动调用
        System.out.println("[1. 创建通道、激活器并注册订单处理器，启动监听]");
        MessageChannel channel = new MessageChannel();
        ServiceActivator activator = new ServiceActivator(channel);
        activator.registerHandler(new OrderProcessor());
        activator.start();
        System.out.println("  [主线程] 当前线程：" + Thread.currentThread().getName() + "——处理动作将发生在激活器后台线程上");

        // 2. 投递两条订单消息：演示"消息驱动"——投递方放完消息立即返回，不等待、不关心谁处理
        System.out.println("[2. 投递两条订单消息]");
        channel.send(new Message("ORDER", "订单 A1001：3 本《设计模式》"));
        channel.send(new Message("ORDER", "订单 A1002：1 台显示器"));

        // 3. 小睡片刻让后台线程处理：演示"异步解耦"——主线程睡它的觉，后台线程自动干活，互不阻塞
        Thread.sleep(300);

        // ===== 第二部分：按类型路由变体 =====
        System.out.println("[第二部分：变体对比——按消息类型路由到不同处理器]");

        // 4. 搭建第二个激活器：演示"按类型分发"——ORDER 交给订单处理器、NOTIFICATION 交给通知处理器
        System.out.println("[4. 创建类型分发版激活器并启动]");
        MessageChannel typedChannel = new MessageChannel();
        ServiceActivator typedActivator = new ServiceActivator(typedChannel);
        typedActivator.registerHandler("ORDER", new OrderProcessor());
        typedActivator.registerHandler("NOTIFICATION", new NotificationProcessor());
        typedActivator.start();

        // 5. 混合投递两类消息：演示"路由"——同一条通道进来的消息，按类型自动流向对应处理器
        System.out.println("[5. 混合投递订单与通知两类消息]");
        typedChannel.send(new Message("NOTIFICATION", "您的订单 A1001 已发货"));
        typedChannel.send(new Message("ORDER", "订单 A1003：2 个键盘"));
        Thread.sleep(300);

        // 6. 投递停止哨兵：演示"连停止都走消息通道"——组件之间从头到尾没有一次直接调用
        System.out.println("[6. 投递停止哨兵消息，两个激活器收工]");
        activator.stop();
        typedActivator.stop();

        // 7. 小结：消息驱动 = 通道传递 + 激活器自动触发
        System.out.println("[7. 小结]");
        System.out.println("  服务激活器 = 通道 + 自动触发：组件之间不直接调用，消息一到处理动作自动发生；");
        System.out.println("  投递方与处理方互不感知、异步执行——这正是 Spring Integration 与消息中间件消费者模型的底层思想。");

        System.out.println("==================================================");
    }
}
