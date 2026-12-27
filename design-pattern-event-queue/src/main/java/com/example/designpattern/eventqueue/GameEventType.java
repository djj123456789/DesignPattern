package com.example.designpattern.eventqueue;

/**
 * 【事件队列模式】(Event Queue，并发模式)——游戏事件类型（GameEventType）：事件的分类标签
 * 职责：枚举出演示用到的全部事件类型——射击、爆炸、得分、停止，每种类型带中文显示名。
 * 角色：事件类型的定义（Type Definition）——模式中"信封上的分类"：订阅者按它分发处理。
 * 类结构：枚举四个常量，每个带 label 字段与 getLabel()。
 * 设计思路：用枚举（enum）而非字符串表示事件类型——编译器会检查拼写，非法类型直接
 *         编译报错，比字符串更安全；对照学习：本项目的反应器模块用 String 表示事件类型，
 *         更灵活（可动态扩展新类型）但少一层编译期保护，二者是同一问题的两种取舍。
 * 适用场景：消息协议中的命令码、状态机的状态、游戏事件类型等固定有限集合。
 * 通俗理解：游戏里事件信封上的"类别章"——射击、爆炸、得分各一种章；
 *         章的种类是固定的，盖错章的（拼错类型名）连编译都过不了。
 */
public enum GameEventType {

    /** 射击事件 */
    SHOOT("射击"),

    /** 爆炸事件 */
    EXPLODE("爆炸"),

    /** 得分事件 */
    SCORE("得分"),

    /** 停止事件：订阅者收到后退出循环，优雅停机 */
    STOP("停止");

    /** 类型的中文显示名：打印输出用 */
    private final String label;

    /**
     * 枚举私有构造（每个枚举常量各持有一个中文显示名）
     *
     * @param label 中文显示名
     */
    private GameEventType(String label) {
        this.label = label;
    }

    /**
     * 取中文显示名
     *
     * @return 中文显示名
     */
    public String getLabel() {
        return label;
    }
}
