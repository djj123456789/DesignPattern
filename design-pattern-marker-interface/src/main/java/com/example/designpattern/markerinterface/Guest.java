package com.example.designpattern.markerinterface;

/**
 * 【标记接口模式】（Marker Interface，架构类）——未标记者：匿名访客，不实现 Persistable，没有"可持久化"标签
 * 意图：作为反面对照——不实现标记接口，从而被持久化服务拒绝。
 * 角色：未标记者（Unmarked Class），标记接口模式中"没有贴标签的类"。
 * 类结构：不实现 Persistable；被 PersistenceService.save 传入时 instanceof 判断失败、
 *         被 saveStrict 传入时直接编译报错——两层防线都把它挡在门外。
 * 设计思路：访客是临时身份，一旦被保存就会留下隐私数据，所以故意不贴"可持久化"标签；
 *         标记接口让这类"允许与否"的规则变成编译期/运行时都能检查的硬约束，
 *         而不是散落在 if-else 里的软约定。
 * 适用场景：临时数据、匿名会话、不可序列化的上下文对象等"不允许被持久化"的类型。
 * 通俗理解：Guest 就是那件没贴"易碎品"标签的普通行李——不是它坏了，而是它
 *         不该被特殊照顾；搬运流程一看没标签，就按普通方式处理（拒绝持久化）。
 */
public class Guest {

    /** 访客昵称 */
    private final String nickname;

    /**
     * 构造匿名访客
     * @param nickname 访客昵称
     */
    public Guest(String nickname) {
        this.nickname = nickname;
    }

    /**
     * 读取访客昵称
     * @return 访客昵称
     */
    public String getNickname() {
        return nickname;
    }
}
