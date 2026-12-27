package com.example.designpattern.observer;

/**
 * 【观察者模式】（Observer，行为型）——具体观察者：新闻订阅者，订阅新闻社并在发布时自动收到推送
 * <p>
 * 角色：具体观察者（ConcreteObserver），观察者模式四大角色之一。
 * 类结构：实现 Observer 接口，持有订阅者姓名；通过 NewsAgency.attach() 注册进主题，
 *         被主题在 notifyObservers() 中回调 update()（回调：主题反过来调用观察者的方法）完成推送。
 * 设计思路：观察者只关心"收到通知后做什么"，对主题内部状态一无所知，
 *         与主题完全解耦，可独立增删而不影响主题代码。
 * 适用场景：订阅新闻、邮件、短信等多渠道消息的接收方；
 *         对应 Spring 中实现 ApplicationListener 接口或用 @EventListener 注解的监听器。
 * 通俗理解：微信公众号关注者——关注（attach）后自动收到推送，取关（detach）后不再收到；
 *         公众号只负责群发，不需要为每个关注者修改代码。
 */
public class NewsSubscriber implements Observer {

    /** 订阅者姓名 */
    private final String name;

    /**
     * 创建订阅者
     * @param name 订阅者姓名
     */
    public NewsSubscriber(String name) {
        this.name = name;
    }

    /**
     * 收到主题推送后的处理逻辑：打印收到的新闻
     * 演示特性：本方法由主题在 notifyObservers() 中回调触发，体现一对多自动通知——
     *         主题只发布一次，每个观察者各自独立执行自己的处理逻辑，互不干扰。
     * @param news 主题推送的最新新闻内容
     */
    @Override
    public void update(String news) {
        // 收到主题推送后立即处理：这里演示为打印，实际可为写库、发短信、刷新界面等
        System.out.println("  " + name + " 收到推送：" + news);
    }
}
