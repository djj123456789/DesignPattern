package com.example.designpattern.threadsafeinterface;

/**
 * 【线程安全接口模式】(Thread-Safe Interface，并发类)——计数器服务契约：只定义业务方法，不暴露任何锁概念
 * 意图：对外只给"我要干什么"（increment/getCount），不要求调用方知道"怎么加锁"——
 *      加锁这件事完全交给实现类在内部处理，调用方代码零同步、想忘记加锁都难。
 * 角色：服务接口（Service Interface）——线程安全接口模式的核心角色，调用方唯一依赖的
 *      契约；锁（同步）概念在接口上完全隐身。
 * 类结构：只声明 increment() 与 getCount() 两个业务方法，没有 synchronized、Lock、
 *         volatile 等任何同步痕迹；被两个实现类实现——ThreadSafeCounterService
 *         （线程安全版，内部同步）与 UnsafeCounterService（线程不安全反例），
 *         并由 ThreadSafeInterfaceDemo 的并发测试调用。
 * 设计思路：接口=组件对外的承诺，同步=组件对内的家务事。把两者分离后，
 *         组件可以悄悄升级同步策略（比如把 synchronized 换成读写锁）而不影响任何调用方；
 *         调用方则天然不可能"忘记加锁"——因为它根本不用加锁。
 * 适用场景（真实框架对照）：JDK 的 ConcurrentHashMap——所有 get/put 内部处理并发，
 *         调用方拿它当普通 Map 用即可；Vector 与 Hashtable——方法内部用 synchronized
 *         保证安全；Collections.synchronizedMap 包出来的 Map——同样是"同步藏在包装层内部"。
 *         反面教材：多线程直接共享 HashMap 做 put 会丢数据甚至死循环。
 * 通俗理解：自动门——使用者推门就进，不用自己操心"先开锁再进门"：锁装在门内部，
 *         门自动帮你开合，从没有人会因为"忘了开锁"而一头撞在玻璃上。
 *         本类就是自动门上贴的那张"推门即进"说明——只告诉你推门就能进
 *         （increment/getCount），至于门内部齿轮怎么转（synchronized），说明上一个字不提。
 */
public interface CounterService {

    /**
     * 计数器加一：把计数加 1 的业务动作（是否同步由实现类内部决定，接口不关心）
     */
    void increment();

    /**
     * 读取当前计数：返回计数器当前的值（是否同步由实现类内部决定，接口不关心）
     *
     * @return 当前计数值
     */
    int getCount();
}
