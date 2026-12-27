package com.example.designpattern.transactionaloutbox;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——订单服务：保存订单与写入发件箱在同一"事务"内原子完成
 * <p>
 * 角色：业务服务（Business Service）——事务发件箱模式三大角色之一。
 * 类结构：OrderService 持有发件箱表，placeOrder 在一个"事务"内依次做两件事：
 *         保存订单、写入发件箱消息，随后统一"提交"——演示中事务以打印边界模拟，
 *         两步之间若发生崩溃（真实数据库事务回滚），订单与消息都回滚，不会出现
 *         "订单在而消息丢"或"消息在而订单丢"的半截状态。
 * 设计思路：模式的核心主张——业务数据与待发消息同事务落库（两步要么都成功、
 *         要么都回滚），随后由中继异步转发；这样业务与消息系统彻底解耦：
 *         消息系统挂了不影响下单，消息躺在发件箱里等中继重试，一条不丢。
 * 适用场景：微服务下单后通知积分/风控/物流等下游的可靠消息场景；
 *         对照 Debezium（监听数据库发件箱表变更，捕获消息并转发到 Kafka，本模块代码只用 JDK）。
 * 通俗理解：本类就是邮局的"寄信柜台"——寄信（保存订单）和记回执（写发件箱）
 *         在同一张柜台上一次办完（同一事务）；办完回执就进了登记簿，
 *         之后邮递员（中继）按回执逐封投递，柜台不管投递的事。
 */
public class OrderService {

    /** 发件箱表（业务数据与待发消息共同的落库点） */
    private final OutboxTable outbox;

    /**
     * 构造订单服务
     * @param outbox 发件箱表
     */
    public OrderService(OutboxTable outbox) {
        this.outbox = outbox;
    }

    /**
     * 下单：保存订单 + 写入发件箱，两步在同一事务内原子完成
     * @param orderId 订单号
     * @param goods   商品名
     * @param amount  订单金额（元）
     */
    public void placeOrder(String orderId, String goods, double amount) {
        System.out.println("【订单服务】=== 开启数据库事务 ===");
        System.out.println("【订单服务】1. 保存订单：" + orderId + "（商品：" + goods + "，金额：" + amount + " 元）");
        OutboxMessage message = new OutboxMessage("MSG-" + orderId,
                "订单已创建：" + orderId + "，商品：" + goods + "，金额：" + amount + " 元");
        outbox.insert(message);
        System.out.println("【订单服务】2. 写入发件箱（与订单保存同一事务）——两步要么都成功，要么都回滚");
        System.out.println("【订单服务】=== 提交事务 ===（此后转发消息是中继的事，下单流程不受消息系统影响）");
    }
}
