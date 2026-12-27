package com.example.designpattern.eventbus;

/**
 * 【事件总线模式】（Event Bus，架构类）——演示客户端：按主题分发、主题隔离、多订阅者、退订，并对比观察者直连
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Event（事件）、EventBus（事件总线）、EmailSubscriber/SmsSubscriber（订阅者）等模式角色组装起来跑一遍
 * 类结构：EventBusDemo 扮演发布者：创建 EventBus，登记 EmailSubscriber（订 user 频道）与
 *         SmsSubscriber（订 order 频道），分别发布 user/order/无订阅者频道的事件；
 *         场景一先演示观察者式直连通知（不经过总线）作变体对比。
 * 设计思路：演示按“对比 → 主题路由 → 隔离 → 多订阅者 → 退订”组织——（1）观察者直连：发布者直接喊订阅者（互相认识）；
 *         （2）走总线：发布 user 事件只有邮件订阅者收到（主题路由）；
 *         （3）发布 order 事件只有短信订阅者收到（主题隔离：各频道互不干扰）；
 *         （4）发布无订阅者频道：无人收到（主题过滤）；
 *         （5）user 频道再加一个订阅者：一对多分发（同频道多订阅者）；
 *         （6）退订后不再收到（订阅关系可动态增删）。
 * 适用场景：教学演示，直观感受事件总线“主题路由 + 中心化解耦”与观察者“一对多直连”的差异。
 * 运行方式：java com.example.designpattern.eventbus.EventBusDemo
 * 通俗理解：公司广播站实况——先看“挨个打电话通知”（观察者直连），再看各部门登记频道后，
 *         广播站按频道广播，只有登记过的部门收到（事件总线）。
 */
public class EventBusDemo {

    /**
     * 程序入口：演示事件总线按主题分发、主题隔离、多订阅者与退订，并对比观察者直连
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 事件总线模式（Event Bus）演示 ==========");
        System.out.println("核心思想：发布者只对总线说话，订阅者只向总线登记，按主题（频道）路由分发，发布者与订阅者互相不认识\n");

        // ---- 场景一：变体对比——观察者模式直连通知（不经过总线） ----
        // 演示特征：观察者模式是一对多直连——发布者手里直接拿着订阅者对象、挨个喊（互相认识）；
        //          没有主题概念，新增订阅者要改发布者代码；事件总线用“主题路由 + 中心化”解决这两点
        System.out.println("【场景一】变体对比：观察者式直连通知（发布者直接认识订阅者，没有主题路由）...");
        EmailSubscriber directEmail = new EmailSubscriber("邮件订阅者（直连）");
        directEmail.onEvent(new Event("user", "直连通知：用户张三注册成功")); // 发布者直接调用订阅者方法：两者耦合（互相依赖）
        System.out.println("  对比：直连时发布者必须认识每个订阅者；总线模式下发布者只认识总线（见下面场景）\n");

        // ---- 场景二：登记订阅关系（订阅者只向总线登记自己关心的频道） ----
        // 演示特征：订阅关系集中登记到总线——邮件订阅者订 user 频道，短信订阅者订 order 频道
        System.out.println("【场景二】订阅者向总线登记自己关心的频道...");
        EventBus bus = new EventBus();
        EmailSubscriber email = new EmailSubscriber("邮件订阅者");
        SmsSubscriber sms = new SmsSubscriber("短信订阅者");
        bus.register(EmailSubscriber.SUBSCRIBED_TOPIC, email); // 邮件订阅者只订 user（用户）频道
        bus.register(SmsSubscriber.SUBSCRIBED_TOPIC, sms);     // 短信订阅者只订 order（订单）频道

        // ---- 场景三：发布 user 事件——只有邮件订阅者收到 ----
        // 演示特征：主题路由——总线按主题只分发给登记过该频道的订阅者；
        //          发布者只说“user 频道发一条消息”，根本不知道谁会收到（发布者与订阅者解耦）
        System.out.println("\n【场景三】发布 user（用户）频道事件...");
        bus.publish("user", "用户张三注册成功");

        // ---- 场景四：发布 order 事件——只有短信订阅者收到 ----
        // 演示特征：主题隔离——order 频道的事件只有短信订阅者收到，邮件订阅者听不见；
        //          各频道互不干扰（不关心该主题的订阅者，永远不会被打扰）
        System.out.println("\n【场景四】发布 order（订单）频道事件...");
        bus.publish("order", "订单 NO.1001 已发货");

        // ---- 场景五：发布没人订阅的频道——事件无人接收 ----
        // 演示特征：主题过滤——没有订阅者的频道，事件发出去无人接收，发布者也不报错（解耦：发和收互不阻塞）
        System.out.println("\n【场景五】发布 promotion（促销）频道事件（没人订阅）...");
        bus.publish("promotion", "全场五折大促");

        // ---- 场景六：同一频道多个订阅者——一对多分发 ----
        // 演示特征：user 频道再登记一个订阅者后，一次发布两个订阅者都收到（一个主题 → 多个订阅者，一对多）
        System.out.println("\n【场景六】user 频道再登记第二个订阅者（备份邮件订阅者），一对多分发...");
        EmailSubscriber backupEmail = new EmailSubscriber("备份邮件订阅者");
        bus.register(EmailSubscriber.SUBSCRIBED_TOPIC, backupEmail);
        bus.publish("user", "用户李四修改了密码");

        // ---- 场景七：退订——订阅关系动态增删 ----
        // 演示特征：退订后该订阅者不再收到该频道事件（订阅关系可动态增删，总线集中管理）；
        //          观察者直连模式下想“退订”只能改发布者代码
        System.out.println("\n【场景七】备份邮件订阅者退订 user 频道，再发布 user 事件...");
        bus.unregister(EmailSubscriber.SUBSCRIBED_TOPIC, backupEmail);
        bus.publish("user", "用户王五注册成功");

        System.out.println("\n==================================================");
        System.out.println("总结：观察者=一对多直连（互相认识）；事件总线=主题路由+中心化（发布者与订阅者互相不认识，按频道分发，可动态增删订阅）");
    }
}
