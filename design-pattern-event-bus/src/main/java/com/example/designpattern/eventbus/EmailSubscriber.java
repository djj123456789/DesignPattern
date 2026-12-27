package com.example.designpattern.eventbus;

/**
 * 【事件总线模式】（Event Bus，架构类）——具体订阅者：邮件订阅者，只订阅 user（用户）频道
 * 意图：发布者按主题发布事件，总线按主题路由分发；订阅者只登记自己关心的频道，别的频道再热闹也听不见。
 * 角色：具体订阅者（ConcreteSubscriber）——邮件订阅者。
 * 类结构：实现 Subscriber；声明自己关心的主题为 "user"（SUBSCRIBED_TOPIC 常量），
 *         由客户端按这个常量到总线登记，只有 user 频道的事件会推给它；
 *         onEvent 打印“邮件订阅者收到...”模拟发邮件动作。
 * 设计思路：订阅者把“我关心哪个频道”做成自己的属性（SUBSCRIBED_TOPIC），演示中由客户端按这个属性去总线登记——
 *         收到的事件一定是自己订过的频道，无需在 onEvent 里再判断主题（总线已按主题过滤）；
 *         订阅者名字作为构造参数，便于演示多订阅者时区分输出。
 * 适用场景：用户注册成功发欢迎邮件等按主题订阅的场景。
 * 通俗理解：只登记收听“用户频道”的部门——广播站只在用户频道响时，才把稿子送到它桌上；
 *         别的频道再热闹也打扰不到它（主题隔离）。
 */
public class EmailSubscriber implements Subscriber {

    /** 本订阅者关心的主题（频道）：用户频道（客户端据此到总线登记） */
    public static final String SUBSCRIBED_TOPIC = "user";
    /** 订阅者名字：演示多订阅者时区分输出 */
    private final String name;

    /**
     * 创建邮件订阅者
     * @param name 订阅者名字（用于演示输出区分，如 "邮件订阅者"）
     */
    public EmailSubscriber(String name) {
        this.name = name;
    }

    /**
     * 接收事件：模拟给用户发邮件（只有订阅过的 user 频道事件才会推送到这里）
     * @param event 事件（含主题与内容）
     */
    @Override
    public void onEvent(Event event) {
        System.out.println("    [" + name + "] 收到 " + event.getTopic() + " 频道事件：已向用户邮箱发送邮件（内容："
                + event.getContent() + "）");
    }
}
