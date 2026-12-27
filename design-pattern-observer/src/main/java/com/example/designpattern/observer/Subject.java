package com.example.designpattern.observer;

/**
 * 【观察者模式】（Observer，行为型）——抽象主题：声明观察者的订阅、退订与通知（notify，挨个给名单上的观察者发消息）接口
 * <p>
 * 意图：定义对象间一对多的依赖关系，当主题状态变化时自动通知所有观察者。
 * 角色：抽象主题（Subject），观察者模式四大角色之一。
 * 类结构：被具体主题 NewsAgency 实现；NewsAgency 持有 Observer 列表，
 *         调用方通过本接口的 attach()/detach() 管理订阅关系，
 *         状态变化时由 notifyObservers() 遍历列表通知每个观察者。
 * 设计思路：把“维护观察者列表、广播通知”的职责抽象成统一契约，
 *         客户端面向本接口操作订阅关系，与具体主题类解耦（解耦：双方只依赖接口不依赖具体实现，更换一方不影响另一方），便于替换与扩展主题实现。
 * 适用场景：任何需要“注册—通知—注销”完整生命周期管理的一对多依赖场景。
 * 通俗理解：Subject 接口 = 公众号后台——后台只负责管理关注者名单：有人关注就登记（attach）、
 *         取关就删除（detach）、有推送就照着名单群发（notifyObservers）；
 *         后台不关心每个粉丝是谁、收到推送后去干什么。
 */
public interface Subject {

    /**
     * 注册（register，把观察者加入通知名单）观察者：订阅主题，注册后观察者会收到主题的每次状态变更通知
     * @param observer 要订阅的观察者对象
     */
    void attach(Observer observer);

    /**
     * 注销观察者：退订主题，之后该观察者不再收到此主题的任何通知
     * @param observer 要退订的观察者对象
     */
    void detach(Observer observer);

    /**
     * 通知所有已注册的观察者：遍历观察者列表，把最新状态逐一推送出去
     */
    void notifyObservers();
}
