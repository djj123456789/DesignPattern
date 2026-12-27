package com.example.designpattern.threadsafeinterface;

/**
 * 【线程安全接口模式】(Thread-Safe Interface，并发类)——线程不安全计数器（反例）：无任何同步，并发下丢更新
 * 意图：作为反面教材——接口长得和线程安全版一模一样（调用方看不出差别），
 *      但内部没有同步保护，多线程并发调用时计数会"莫名其妙变少"，
 *      从而反衬出"同步封装在组件内部"的价值。
 * 角色：具体实现（Concrete Implementation，不安全反例）——与安全版同接口、不同内功。
 * 类结构：与 ThreadSafeCounterService 唯一的差别：increment()/getCount() 没有 synchronized；
 *         被 ThreadSafeInterfaceDemo 用同样的 20 线程并发测试驱动，输出结果与安全版对照。
 * 设计思路：count++ 不是原子操作（不可分割的一步到位操作）——底层拆成"读旧值、加一、
 *         写回"三步。两个线程同时读到旧值 100，各自加一得 101，先后写回——最终只加了 1
 *         （丢更新：并发下的写操作互相覆盖，就像两个人同时往同一张账单上各记一笔，
 *         后写的把先写的抹掉了）。没有同步时，线程 A 写回的值线程 B 甚至不一定
 *         马上看得见（可见性问题：一个线程对共享变量的修改，另一个线程不能保证立刻读到）。
 * 适用场景：仅用于教学对照；生产中凡是会被多线程共享的可变组件，都必须像安全版那样内部同步。
 *         反面教材对照：多线程共享 HashMap 做 put（丢数据甚至死循环）、共享 ArrayList 做 add（丢元素）。
 * 通俗理解：一扇没装锁的门——门上贴着同样的"推门即进"（接口一模一样），但门内部
 *         没有"一次只放一个人"的机制：两个人同时挤进来（两个线程同时 count++），
 *         门框只计数一次（丢更新）。本类就是那扇假自动门：说明书看不出问题，用起来才露馅。
 */
public class UnsafeCounterService implements CounterService {

    /** 计数状态：共享可变数据，却没有任何同步保护——并发下必然丢更新 */
    private int count;

    /**
     * 加一（非线程安全）：count++ 拆成"读旧值→加一→写回"三步，多线程会互相覆盖
     */
    @Override
    public void increment() {
        count++;    // 竞态条件（结果取决于线程执行顺序的缺陷）：三步之间随时可能被别的线程插队
    }

    /**
     * 读取当前计数（非线程安全）：无同步保护，读到的值可能落后于实际（可见性问题）
     *
     * @return 当前计数值（并发下可能不准）
     */
    @Override
    public int getCount() {
        return count;
    }
}
