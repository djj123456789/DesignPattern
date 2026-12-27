package com.example.designpattern.observer;

/**
 * 【观察者模式】演示：新闻社发布消息，多名订阅者收到推送，退订后不再收到。
 * <p>
 * 演示场景：新闻社（具体主题）发布新闻，三名订阅者（具体观察者）自动收到推送；
 *          Bob 退订后不再收到，验证一对多自动通知与观察者的动态增删。
 * 类结构：本类为演示入口，具体观察者角色由同包独立类 NewsSubscriber 承担（角色见其类注释），
 *         与具体主题 NewsAgency 协作，完整走通 attach→notify→detach 链路。
 * 设计思路：把验证要点拆成"订阅→首次发布→退订后再发布→新增邮件渠道→多渠道并存"五步演示，
 *         每一步打印一行输出并配行注释，让学习者对照输出理解"一对多自动通知与观察者动态增删"。
 * 适用场景：学习观察者模式时直接运行本类 main 方法，对照输出与注释理解 attach→notify→detach
 *         全流程，以及新增观察者类型（EmailSubscriber）时主题与既有观察者零改动。
 * 通俗理解：微信公众号——关注（attach）后自动收到推送，取关（detach）后不再收到；
 *         公众号只负责发布，粉丝增减都不需要改公众号的代码。
 * 运行方式：java com.example.designpattern.observer.ObserverDemo
 */
public class ObserverDemo {

    /**
     * 程序入口：演示观察者模式的完整生命周期——订阅、自动通知、退订
     * 演示价值：三步走完 订阅→发布→退订 全流程，直观对比“退订前后推送范围的变化”，
     *         观察者模式的一对多自动通知与动态增删两大特性一目了然。
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 观察者模式（Observer）演示 ==========");

        // 1. 创建具体主题：新闻社（被观察者，状态变化方）
        NewsAgency agency = new NewsAgency();

        // 2. 三名订阅者（具体观察者）订阅新闻
        NewsSubscriber alice = new NewsSubscriber("Alice");
        NewsSubscriber bob = new NewsSubscriber("Bob");
        NewsSubscriber carol = new NewsSubscriber("Carol");
        // 注册观察者：attach 把每个订阅者加入主题的观察者列表，建立一对多依赖关系
        agency.attach(alice);
        agency.attach(bob);
        agency.attach(carol);
        System.out.println("订阅状态：Alice、Bob、Carol 均已订阅");

        // 3. 第一次发布：演示"状态变更自动一对多推送"——主题只发布一次，三名订阅者全部收到
        System.out.println("\n--- 第一次发布 ---");
        agency.publishNews("AI 大模型迎来重大突破！");

        // 4. Bob 退订后第二次发布：演示"观察者可动态增删且不影响主题"——退订者不再收到推送
        System.out.println("\n--- Bob 退订后，第二次发布 ---");
        agency.detach(bob);
        agency.publishNews("Java 21 正式发布！");

        // 5. 新增演示：多渠道推送——新增邮件订阅者（EmailSubscriber）
        // 演示特征：新增观察者类型只需实现 Observer 接口并 attach 注册，主题
        //         NewsAgency 与既有观察者（NewsSubscriber）一行代码不改，
        //         新渠道订阅者自动纳入广播名单
        EmailSubscriber dave = new EmailSubscriber("Dave", "dave@example.com");
        agency.attach(dave);
        System.out.println("\n--- 新增邮件订阅者 Dave 后，第三次发布 ---");
        agency.publishNews("设计模式专栏更新：观察者模式实战");

        // 6. 新增演示：同一主题下多类观察者并存，各自按自己的渠道处理推送
        // 演示特征：主题只广播一次（一对多），站内订阅者与邮件订阅者各自执行
        //         各自的 update 逻辑（多渠道自动通知），互不干扰
        EmailSubscriber erin = new EmailSubscriber("Erin", "erin@example.com");
        agency.attach(erin);
        System.out.println("\n--- 再新增邮件订阅者 Erin 后，第四次发布 ---");
        agency.publishNews("本周技术沙龙报名开始！");

        System.out.println("==================================================");
    }
}
