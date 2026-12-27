package com.example.designpattern.observer;

/**
 * 【观察者模式】（Observer，行为型）——具体观察者：邮件订阅者，把新闻以"邮件渠道"送达
 * <p>
 * 角色：具体观察者（ConcreteObserver），观察者模式四大角色之一——与 NewsSubscriber
 *        同接口、不同处理渠道（站内信 vs 邮件）。
 * 类结构：实现 Observer 接口，持有订阅者姓名与邮箱地址；通过 NewsAgency.attach()
 *         注册进主题，被主题在 notifyObservers() 中回调 update()（回调：主题反过来
 *         调用观察者的方法）完成推送，update 内部模拟"邮件投递"这一处理渠道。
 * 设计思路：本类是"后加入"的观察者类型，专门演示多渠道推送——主题只面向 Observer
 *         接口广播一次，至于每个观察者收到后是打印站内信、发邮件还是发短信，完全
 *         由观察者自己决定；新增本类时主题 NewsAgency 与其他观察者 NewsSubscriber
 *         一行代码都不用改，符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：同一消息需要按不同渠道分发的订阅场景（站内信/邮件/短信/WebSocket
 *         推送并存），对应真实业务中"一条通知多渠道触达"的诉求。
 * 通俗理解：本类就是既关注了公众号、又勾选了"同时邮件通知"的粉丝——公众号
 *         （主题）还是只群发一次，但他自己的收件方式多了一条：看完站内推送，
 *         邮箱里也躺着一封。加他、删他，公众号后台一个字都不用改。
 */
public class EmailSubscriber implements Observer {

    /** 订阅者姓名 */
    private final String name;

    /** 订阅者邮箱：邮件渠道的投递地址 */
    private final String email;

    /**
     * 创建邮件订阅者。
     *
     * @param name  订阅者姓名
     * @param email 订阅者邮箱地址
     */
    public EmailSubscriber(String name, String email) {
        this.name = name;
        this.email = email;
    }

    /**
     * 收到主题推送后的处理逻辑：模拟把新闻以邮件渠道投递给订阅者。
     * 演示特性：本方法同样由主题在 notifyObservers() 中回调触发——主题只广播
     *         一次，本类与 NewsSubscriber 各自按自己的渠道处理，互不干扰，
     *         这就是"一对多、多渠道"自动通知。
     *
     * @param news 主题推送的最新新闻内容
     */
    @Override
    public void update(String news) {
        // 邮件渠道处理：实际业务中这里是调邮件服务发送，演示中以打印模拟投递
        System.out.println("  [邮件渠道] " + name + "(" + email + ") 收到推送：" + news);
    }
}
