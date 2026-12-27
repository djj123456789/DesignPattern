package com.example.designpattern.eventqueue;

/**
 * 【事件队列模式】(Event Queue，并发模式)——游戏事件（GameEvent）：排队待处理的一条游戏消息
 * 职责：封装一条游戏事件——类型（射击/爆炸/得分/停止）加数据（如"玩家A 向 BOSS 开了一枪"），
 *       在事件队列中按序传递，由订阅者按类型处理。
 * 角色：事件（Event）——模式中的"信件"：发布者写信投递，订阅者收信处理。
 * 类结构：两个 final 字段（类型、数据）与 getter，创建后不可变，多线程共享天然安全。
 * 设计思路：事件 = 类型 + 数据，与反应器模式的 Event 同一套路；
 *         但这里强调"排队与分发"语义——事件是带着先后顺序的消息，
 *         先发生的事先被处理，这是游戏逻辑一致性的根基（先开枪、后爆炸，绝不能颠倒）。
 * 适用场景：游戏引擎的消息循环、GUI 事件、消息中间件里的消息体等。
 * 通俗理解：游戏里的"战报"——"类型：射击，数据：玩家A 开了一枪"；战报按时间排成一队，
 *         处理系统一张张按顺序读。
 */
public class GameEvent {

    /** 事件类型：决定这条事件按哪种方式处理 */
    private final GameEventType type;

    /** 事件数据：处理这条事件时用到的内容 */
    private final String data;

    /**
     * 构造一条游戏事件
     *
     * @param type 事件类型（射击/爆炸/得分/停止）
     * @param data 事件数据（如"玩家A 向 BOSS 开了一枪"）
     */
    public GameEvent(GameEventType type, String data) {
        this.type = type;
        this.data = data;
    }

    /**
     * 取事件类型
     *
     * @return 事件类型
     */
    public GameEventType getType() {
        return type;
    }

    /**
     * 取事件数据
     *
     * @return 事件数据
     */
    public String getData() {
        return data;
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"事件[射击](玩家A 向 BOSS 开了一枪)"的字符串
     */
    @Override
    public String toString() {
        return "事件[" + type.getLabel() + "](" + data + ")";
    }
}
