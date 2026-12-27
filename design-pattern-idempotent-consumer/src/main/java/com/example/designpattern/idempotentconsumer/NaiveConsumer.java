package com.example.designpattern.idempotentconsumer;

/**
 * 【幂等消费模式】(Idempotent Consumer，工程架构类)——普通消费者（对比变体·反例）：不去重，重复消息重复处理
 * <p>
 * 角色：对比变体（反例）——用来衬托幂等消费者的普通消费者，本身不属于幂等消费模式的正角。
 * 类结构：NaiveConsumer 持有消息处理器与已处理计数，consume 来一条处理一条，
 *         不做任何"这条办没办过"的检查，重复消息照办不误。
 * 设计思路：网络重投/重试必然产生重复消息，普通消费者每条都当真办——同一条"到件短信"
 *         收到 3 遍就办 3 遍（重复发货、重复扣款）；本类刻意保留这个"天真"行为，
 *         与 IdempotentConsumer 形成变体对比，凸显幂等去重的必要性。
 * 适用场景：教学演示中的反面对照（现实中应避免的写法）。
 * 通俗理解：本类就是不记事的办事员——同一张快递短信递来三次，他就跑三趟仓库发货，
 *         三趟都当真的办，客户收到三个重复包裹。
 */
public class NaiveConsumer {

    /** 消息处理器（真正办事的人） */
    private final MessageHandler handler;

    /** 已处理计数（演示重复处理的次数用） */
    private int handledCount;

    /**
     * 构造普通消费者
     * @param handler 消息处理器
     */
    public NaiveConsumer(MessageHandler handler) {
        this.handler = handler;
    }

    /**
     * 消费消息（不去重）：来一条处理一条，重复消息照办不误
     * @param message 待消费的消息
     */
    public void consume(Message message) {
        handler.handle(message);
        handledCount++;
    }

    /**
     * 查询已处理次数（用于对比"重复处理了几遍"）
     * @return 已处理次数
     */
    public int getHandledCount() {
        return handledCount;
    }
}
