package com.example.designpattern.transactionaloutbox;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——直发订单服务（对比变体·反例）：保存订单后直接同步调消息系统
 * <p>
 * 角色：对比变体（反例）——用来衬托事务发件箱模式的错误写法，本身不属于该模式的正角。
 * 类结构：OrderServiceDirectSend 持有消息中间件引用，placeOrder 保存订单后
 *         立即同步调用 broker.send——两个动作不在同一事务内。
 * 设计思路：这是"业务与消息双写"最常见的天真写法——订单保存成功、消息发送失败时，
 *         订单已经落库、消息却永远丢了，且没有任何补救手段（没有登记簿可查、可重试）；
 *         若先发消息再存订单，则会出现"消息到了订单却没到"的另一种错乱。
 *         双写无法原子（两个系统不可能同时成功/失败），发件箱正是为此而生。
 * 适用场景：教学演示中的反面对照（现实中应避免的写法）。
 * 通俗理解：本类就是"寄信不记回执"的柜台——信（订单）留下了，但回执（发件箱）没记，
 *         邮递员（中继）根本不知道有这封信；消息系统一打盹，信就无声无息地丢了。
 */
public class OrderServiceDirectSend {

    /** 外部消息系统（业务直接调它发消息，风险所在） */
    private final MessageBroker broker;

    /**
     * 构造直发订单服务
     * @param broker 外部消息系统
     */
    public OrderServiceDirectSend(MessageBroker broker) {
        this.broker = broker;
    }

    /**
     * 下单（反例）：保存订单后直接同步调消息系统，不在同一事务
     * @param orderId 订单号
     * @param goods   商品名
     * @param amount  订单金额（元）
     */
    public void placeOrder(String orderId, String goods, double amount) {
        System.out.println("【反例订单服务】1. 保存订单：" + orderId + "（商品：" + goods + "，金额：" + amount + " 元）");
        System.out.println("【反例订单服务】2. 直接同步调用消息中间件（与订单保存不在同一事务，无回执可查）");
        OutboxMessage message = new OutboxMessage("MSG-" + orderId, "订单已创建：" + orderId);
        boolean ok = broker.send(message);
        if (ok) {
            System.out.println("【反例订单服务】消息发送成功（这次运气好）");
        } else {
            System.out.println("【反例订单服务】消息发送失败！订单已保存、消息却丢了，且没有登记簿可补救——这正是发件箱模式要解决的问题");
        }
    }
}
