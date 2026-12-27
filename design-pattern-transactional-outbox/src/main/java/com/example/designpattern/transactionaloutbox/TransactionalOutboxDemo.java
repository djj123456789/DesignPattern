package com.example.designpattern.transactionaloutbox;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——演示客户端：下单原子落库发件箱，中继异步转发、失败重试、消息不丢
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 OrderServiceDirectSend（直发订单服务反例）、OrderService（订单服务）、OutboxTable（发件箱）、MessageRelay（消息中继）、MessageBroker（外部消息系统）等模式角色组装起来跑一遍
 * <p>
 * 演示场景：邮局寄信回执——寄信（业务）和记回执（发件箱）在一张柜台上一次办完（同一事务），
 *         邮递员（后台中继）再按回执逐封投递（转发消息）。
 * 类结构：本类为演示入口（编排者），先演示"直发"反例的消息丢失痛点，
 *         再启动中继后台线程并连下两单，观察中继轮询投递：第一次投递遇中间件故障
 *         自动保持未发送、下轮重试成功，最终发件箱清空、消息全部送达；
 *         最后温和停机（stop + join）保证干净退出。
 * 设计思路：中间件"第一次发送必故障"是确定性设计（不靠随机数），让
 *         "投递失败 -> 保持未发送 -> 下轮重试成功"的完整链路每一步都可复现。
 * 适用场景：教学演示，直观展示"业务数据与待发消息同事务落库，再异步转发，保证不丢消息"。
 * 运行方式：java com.example.designpattern.transactionaloutbox.TransactionalOutboxDemo
 * 通俗理解：看一次邮局营业——寄信记回执一次办完（事务），邮递员按回执投递；
 *         第一封遇对方打烊（故障），回执留在簿上下趟再投，最终全部寄达、簿子清空。
 */
public class TransactionalOutboxDemo {

    /**
     * 程序入口：演示反例消息丢失、发件箱原子落库、中继异步转发与失败重试，最后干净退出
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 等待中继线程结束期间被中断时抛出
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 事务发件箱模式（Transactional Outbox）演示 ==========");
        System.out.println("场景：邮局寄信回执——寄信（业务）和记回执（发件箱）一次办完，邮递员（中继）按回执逐封投递\n");

        // 1. 变体一（反例）：不用发件箱，保存订单后直接同步调消息中间件
        //    演示特征：中间件第一次发送故障 -> 订单已保存、消息却丢了，
        //    没有回执可查、没有补救手段——"业务与消息双写"无法原子，这就是要防的坑
        System.out.println("--- 变体一（反例）：保存订单后直连消息系统 ---");
        MessageBroker brokerForContrast = new MessageBroker(true); // 第一次发送必故障
        OrderServiceDirectSend directSend = new OrderServiceDirectSend(brokerForContrast);
        directSend.placeOrder("ORDER-A", "Java 编程思想(书)", 108.0);
        System.out.println("  反例总结：订单在、消息丢，业务与消息系统状态不一致，且无从补救\n");

        // 2. 变体二（正确做法）：发件箱 + 中继
        //    演示特征：发件箱表、消息中间件（同样第一次故障）、中继各就各位
        System.out.println("--- 变体二（正确做法）：事务发件箱 + 消息中继 ---");
        OutboxTable outbox = new OutboxTable();
        MessageBroker brokerForOutbox = new MessageBroker(true);   // 第一次发送同样故障
        OrderService orderService = new OrderService(outbox);
        MessageRelay relay = new MessageRelay(outbox, brokerForOutbox, 300); // 每 300ms 轮询

        // 3. 启动中继后台线程（先启动，演示它持续轮询发件箱）
        //    演示特征：中继与下单流程彻底解耦，下单时消息系统是死是活都不影响业务
        Thread relayThread = new Thread(relay, "message-relay");
        relayThread.start();
        Thread.sleep(150); // 让中继先跑一圈，观察"暂无未发送消息"的轮询输出

        // 4. 连下两单：保存订单 + 写入发件箱在同一"事务"内原子完成
        //    演示特征：业务数据与待发消息同事务落库（两步要么都成功、要么都回滚），
        //    此后转发是中继的事，下单流程不碰消息系统
        System.out.println("\n--- 下单（业务 + 发件箱同事务原子完成） ---");
        orderService.placeOrder("ORDER-1", "机械键盘", 399.0);
        orderService.placeOrder("ORDER-2", "无线鼠标", 129.0);

        // 5. 观察中继轮询投递：第一次投递遇中间件故障 -> 保持未发送 -> 下轮自动重试成功
        //    演示特征：投递失败的消息不回滚、不丢弃，留在发件箱等下轮重试——
        //    消息只要进了发件箱就丢不了
        System.out.println("\n--- 中继轮询转发（故障自动重试，消息不丢） ---");
        Thread.sleep(1500); // 让中继轮询若干轮：第一轮遇故障、后续轮重试成功

        // 6. 检查最终状态：发件箱已清空，中间件收到全部 2 条消息
        //    演示特征：异步转发完成后，未发送消息归零、目的地收齐——
        //    "业务数据与待发消息同事务落库，再异步转发，保证不丢消息"闭环成立
        System.out.println("\n--- 最终状态核验 ---");
        System.out.println("  发件箱未发送消息数：" + outbox.unsentCount() + "（0 表示全部投递完成）");
        System.out.println("  消息中间件实收消息数：" + brokerForOutbox.receivedCount() + "（2 表示一条不丢）");
        System.out.println("  中继成功投递数：" + relay.getDeliveredCount());

        // 7. 温和停机：stop 置停标志 -> 中继本轮跑完自然退出 -> join 等线程真正结束
        //    演示特征：并发模块的干净退出——volatile 停牌 + join 确认线程收尾，程序不卡死
        relay.stop();
        relayThread.join(5000);
        System.out.println("\n--- 对照讲解：事务发件箱与相关概念 ---");
        System.out.println("  微服务可靠消息：下单与发消息跨系统无法原子，发件箱用'同库同事务'绕开双写难题");
        System.out.println("  与事件溯源对比：发件箱表存的是待转发的'通知'（转发后即可清理）；");
        System.out.println("                事件溯源存的是可重放的'历史事实'（永久保留、可回放重建状态）");
        System.out.println("  业界对照：Debezium 监听发件箱表变更并转发到 Kafka、RocketMQ 事务消息等做法");

        System.out.println("\n==================================================");
    }
}
