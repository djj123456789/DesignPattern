package com.example.designpattern.eventbus;

/**
 * 【事件总线模式】（Event Bus，架构类）——具体订阅者：短信订阅者，只订阅 order（订单）频道
 * 意图：发布者按主题发布事件，总线按主题路由分发；订阅者只登记自己关心的频道，别的频道再热闹也听不见。
 * 角色：具体订阅者（ConcreteSubscriber）——短信订阅者。
 * 类结构：实现 Subscriber；声明自己关心的主题为 "order"（SUBSCRIBED_TOPIC 常量），
 *         由客户端按这个常量到总线登记，只有 order 频道的事件会推给它；
 *         onEvent 打印“短信订阅者收到...”模拟发短信动作。
 * 设计思路：与 EmailSubscriber 实现同一接口但关心不同主题——两个订阅者互不感知、各订各的频道，
 *         新增订阅者只需新增一个类并登记，总线与既有订阅者零修改（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：订单状态变更（发货、签收）发短信通知等按主题订阅的场景。
 * 通俗理解：只登记收听“订单频道”的部门——用户频道再热闹它听不见，订单频道一响它立刻处理。
 */
public class SmsSubscriber implements Subscriber {

    /** 本订阅者关心的主题（频道）：订单频道（客户端据此到总线登记） */
    public static final String SUBSCRIBED_TOPIC = "order";
    /** 订阅者名字：演示输出区分 */
    private final String name;

    /**
     * 创建短信订阅者
     * @param name 订阅者名字（用于演示输出区分，如 "短信订阅者"）
     */
    public SmsSubscriber(String name) {
        this.name = name;
    }

    /**
     * 接收事件：模拟给用户发短信（只有订阅过的 order 频道事件才会推送到这里）
     * @param event 事件（含主题与内容）
     */
    @Override
    public void onEvent(Event event) {
        System.out.println("    [" + name + "] 收到 " + event.getTopic() + " 频道事件：已向用户手机发送短信（内容："
                + event.getContent() + "）");
    }
}
