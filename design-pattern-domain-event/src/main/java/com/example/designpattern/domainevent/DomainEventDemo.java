package com.example.designpattern.domainevent;

/**
 * 【领域事件模式】(Domain Event，DDD 架构类)——演示客户端：下单一瞬间，邮件与日志两个订阅者自动反应
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 DomainEventPublisher（事件发布器）、Order（订单聚合）、EmailListener/LogListener（事件订阅者）等模式角色组装起来跑一遍
 * <p>
 * 演示场景：公司内网公告——订单成立（领域事实发生）自动发公告，订阅的相关部门
 *         （邮件/日志）各自反应。
 * 类结构：本类为演示入口（编排者），先登记邮件/日志两个订阅者，随后连续下三单
 *         （前两单两个订阅者都反应，注销日志订阅者后第三单只有邮件反应），
 *         最后取出事件对象证明其不可变性。
 * 设计思路：用"订阅者动态增删"形成变体对比——同一个订单聚合一行未改，
 *         订阅关系变了、收到通知的部门就变了，凸显发布者/聚合与订阅者之间的解耦。
 * 适用场景：教学演示，直观展示领域事件"事实广播、副作用自治"的运转方式。
 * 运行方式：java com.example.designpattern.domainevent.DomainEventDemo
 * 通俗理解：看一次公司内网公告——公告贴上（事件发布），邮件部、日志部各自忙碌；
 *         日志部退订后（注销订阅者），新公告就只有邮件部响应，贴公告的人毫无感知。
 */
public class DomainEventDemo {

    /**
     * 程序入口：演示下单 -> 事件发布 -> 订阅者自动反应，以及订阅者动态增删的解耦效果
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 领域事件模式（Domain Event）演示 ==========");
        System.out.println("场景：公司内网公告——订单成立自动发公告，订阅部门（邮件/日志）各自反应\n");

        // 1. 创建发布器并登记两个订阅者（邮件 + 日志）
        //    演示特征：订阅者动态登记——谁想听事件先报名，发布器只面向接口不认具体部门
        System.out.println("--- 登记订阅者 ---");
        DomainEventPublisher publisher = new DomainEventPublisher();
        EmailListener emailListener = new EmailListener();
        LogListener logListener = new LogListener();
        publisher.register(emailListener);
        publisher.register(logListener);

        // 2. 第一单：下单 -> 聚合发布"订单已创建"事件 -> 两个订阅者自动反应
        //    演示特征：领域事件 = 领域内已发生的事实（下单成功），
        //    发布者把事实广播出去，邮件、日志两个副作用各自跟进——领域核心与副作用解耦
        System.out.println("\n--- 第一单：下单 1001 ---");
        Order order1 = Order.create(1001L, 258.5, publisher);

        // 3. 第二单：再次下单 -> 事件再次广播
        //    演示特征：每一个领域事实都触发一次广播，订阅者按事实逐一反应
        System.out.println("\n--- 第二单：下单 1002 ---");
        Order order2 = Order.create(1002L, 999.0, publisher);

        // 4. 变体对比：注销日志订阅者 -> 第三单只有邮件订阅者反应
        //    演示特征：订阅关系动态调整后，发布器与订单聚合（Order）一行代码没改——
        //    新订阅者加入、老订阅者退出都不影响领域核心，这正是事件驱动解耦的价值
        System.out.println("\n--- 注销日志订阅者（订阅关系动态调整） ---");
        publisher.unregister(logListener);

        // 5. 第三单：只剩邮件订阅者，只有它收到公告
        //    演示特征：发布器不关心"谁在听"，事件照发，有订阅者就通知、没有就跳过
        System.out.println("\n--- 第三单：下单 1003（只剩邮件订阅者响应） ---");
        Order order3 = Order.create(1003L, 66.6, publisher);

        // 6. 事件不可变性验证：取出订单上挂的事件对象，字段全部只读
        //    演示特征：领域事件是"已发生的事实"——final 字段 + 只有 getter 没有 setter，
        //    谁也不能篡改历史；事件命名用业务语言（订单已创建），而不是技术语言（数据已插入）
        System.out.println("\n--- 事件不可变性验证（事件 = 已发生的事实） ---");
        OrderCreatedEvent eventOfOrder3 = order3.getCreatedEvent();
        System.out.println("  订单 " + order3.getOrderId() + " 挂载的事件：" + eventOfOrder3);
        System.out.println("  事件字段全部 final、只有 getter 无 setter——事实不可篡改");

        // 7. 对照讲解：领域事件与观察者模式的区别
        //    演示特征：观察者强调通用通知机制（状态变化了喊一声），
        //    领域事件强调业务语义（事件名是业务语言、事件是领域事实、在领域模型内产生）
        System.out.println("\n--- 对照讲解：领域事件与观察者模式 ---");
        System.out.println("  观察者模式：通用通知机制，关心的是\"状态变了，通知所有观察者\"");
        System.out.println("  领域事件：强调业务语义——事件名是业务语言（订单已创建）、事件在聚合内产生、");
        System.out.println("            描述的是领域内已发生的事实，且事实不可变");
        System.out.println("  业界对照：Spring 的 ApplicationEventPublisher / @EventListener、");
        System.out.println("            DDD 事件驱动架构（订单事件驱动邮件、积分、风控等下游各自反应）");

        System.out.println("\n==================================================");
    }
}
