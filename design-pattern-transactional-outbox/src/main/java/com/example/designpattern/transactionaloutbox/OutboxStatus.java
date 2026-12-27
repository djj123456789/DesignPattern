package com.example.designpattern.transactionaloutbox;

/**
 * 【事务发件箱模式】(Transactional Outbox，工程架构类)——发件箱消息状态：未发送 / 已发送
 * <p>
 * 角色：状态值对象（Value Object）——描述发件箱消息生命周期的两个阶段，不是模式主角，
 *         却是中继（MessageRelay）判断"该投递哪条"的依据。
 * 类结构：OutboxStatus 是只有两个取值的枚举：UNSENT（未发送，等待中继投递）与
 *         SENT（已发送，中继已成功投递到外部消息系统），每个取值带一个中文标签。
 * 设计思路：发件箱消息的"未发送 -> 已发送"流转是模式运转的节拍器——
 *         业务刚写入时必是未发送；中继投递成功后才改为已发送；
 *         投递失败保持未发送，下一轮轮询自动重试，消息因此不丢。
 * 适用场景：真实发件箱实现中对应数据库表 outbox 的 status 列。
 * 通俗理解：本类就是邮局回执上的两个戳——"待寄"与"已寄出"；
 *         邮递员（中继）只挑"待寄"的回执去投递，寄成后盖"已寄出"的章。
 */
public enum OutboxStatus {

    /** 未发送：消息已写入发件箱，等待中继投递 */
    UNSENT("未发送"),

    /** 已发送：中继已成功投递到外部消息系统 */
    SENT("已发送");

    /** 状态的中文标签 */
    private final String label;

    /**
     * 枚举构造（枚举取值自带的标签）
     * @param label 状态的中文标签
     */
    OutboxStatus(String label) {
        this.label = label;
    }

    /**
     * 获取状态的中文标签
     * @return 状态的中文标签（未发送/已发送）
     */
    public String getLabel() {
        return label;
    }
}
