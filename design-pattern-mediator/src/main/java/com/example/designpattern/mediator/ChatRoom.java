package com.example.designpattern.mediator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 【中介者模式】（Mediator，行为型）——具体中介者：群聊聊天室
 * 意图：用一个中介对象封装一系列对象之间的交互，使各对象不需要显式地相互引用，
 *       从而使其耦合松散，并且可以独立地改变它们之间的交互。
 * 角色：具体中介者（ConcreteMediator）
 * 类结构：本示例中直接以静态方法 showMessage(...) 提供中介服务；所有同事类
 *         （User）发消息时都调用它并传入自身引用，聊天室统一附加时间戳后广播
 *         展示，同事之间不产生任何直接调用关系。
 * 设计思路：把"谁把消息发给谁、如何转发、如何展示"这些交互规则集中到聊天室
 *         一个对象里，同事类只保留"我要发消息"这一最小诉求；交互规则的变化
 *         （如增加敏感词过滤、离线缓存）只需改中介者一处，同事类无感知。
 * 适用场景：对象之间交互复杂、呈网状多对多关系且需要集中管理时使用（聊天室、
 *         航班调度塔台、GUI 窗口控件联动）。
 * 优点：把用户之间网状的多对多关系（N 人需要 N×(N-1) 条引用）收敛为
 *       星形一对多关系（每个用户只认识聊天室），对象间彻底解耦；
 * 缺点：交互逻辑全部集中到聊天室一处，中介者自身会膨胀，可能成为新的"上帝类"。
 * Spring 对照：Spring MVC 的 DispatcherServlet 作为中央控制器统一调度
 *             HandlerMapping / HandlerAdapter / ViewResolver 等各组件，互不直接引用；
 *             Spring 事件机制中的 ApplicationEventMulticaster 负责把事件广播给
 *             所有监听者，同样是"消息中介"的角色。
 * <p>
 * 通俗理解：微信群——消息都发到群里（中介者），
 *         聊天室统一盖上时间戳再展示给所有人；
 *         你不用知道每个群友的微信号（对象引用），只需要会往群里发消息，
 *         拉人、踢人、群公告这些规则变来变去，也只在群这一个地方改。
 */
public class ChatRoom {

    /** 时间格式：聊天记录带精确到秒的时间戳 */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 统一消息转发：所有用户发言都必须经过聊天室，用户之间不直接通信
     *
     * @param user    发言用户
     * @param message 消息内容
     */
    public static void showMessage(User user, String message) {
        // 中介者为消息附加统一时间戳并格式化展示，转发规则集中在此一处
        String time = LocalDateTime.now().format(TIME_FORMAT);
        System.out.println("[聊天室] " + user.getName() + " @ " + time + ":" + message);
    }
}
