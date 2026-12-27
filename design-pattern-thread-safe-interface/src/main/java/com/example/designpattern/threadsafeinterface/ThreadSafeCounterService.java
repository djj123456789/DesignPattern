package com.example.designpattern.threadsafeinterface;

/**
 * 【线程安全接口模式】(Thread-Safe Interface，并发类)——线程安全计数器：同步藏在方法内部，调用方零同步
 * 意图：让多线程并发调用 increment/getCount 也永远得到正确计数，而调用方代码里
 *      不需要出现一个 synchronized——所有同步细节封装在组件内部。
 * 角色：具体实现（Concrete Implementation，线程安全版）——把接口承诺"兑现成"线程安全的实现。
 * 类结构：持有 private int count 计数状态；increment() 与 getCount() 都用 synchronized
 *         修饰（锁对象就是 this 实例）；与 UnsafeCounterService 构成"安全版 vs 不安全版"对照，
 *         被 ThreadSafeInterfaceDemo 的并发测试调用。
 * 设计思路：synchronized 方法=给整个方法体加一把互斥锁（同一时刻只有一个线程能进去执行），
 *         锁的是当前对象 this。计数是共享可变状态（会被多个线程同时改的数据），
 *         "读旧值→算新值→写回"如果不整体锁住，两个线程可能读到同一个旧值、
 *         各加一后写回同一个数——两次加一只算一次（丢更新：并发下写操作互相覆盖）。
 *         把 synchronized 放在方法内部后，"加锁"成了实现类的私事，接口与调用方完全无感。
 * 适用场景（真实框架对照）：需要被多线程共享使用的计数器、缓存、连接池等组件——
 *         JDK 的 ConcurrentHashMap、Vector、Collections.synchronizedMap 都是这个套路：
 *         对外是普通 Map/List 接口，同步全在内部；使用者从不写锁，也从不漏锁。
 * 通俗理解：自动门的内部构造——门外只贴"推门即进"（接口），门内部的电机、感应器
 *         自己完成"有人接近先开门、没人自动关"（synchronized 方法）；
 *         路人既不用带钥匙，也不会因为忘开锁撞门。本类就是那扇门的内部构造：
 *         每次有人进出（increment/getCount）都自动上锁开锁，路人（调用方）只管进。
 */
public class ThreadSafeCounterService implements CounterService {

    /** 计数状态：共享可变数据，所有读写都必须通过 synchronized 方法（锁=this） */
    private int count;

    /**
     * 线程安全地加一：整个方法体被 synchronized 锁住，同一时刻只有一个线程能执行
     * 为什么锁整个方法：count++ 底层是"读旧值→加一→写回"三步，任何一步被打断插入
     * 另一个线程的写操作，都会造成丢更新；锁住整体，三步一气呵成、互不干扰。
     */
    @Override
    public synchronized void increment() {
        count++;    // 临界区（多线程不能同时进入的代码段）：读-改-写三步被锁整体保护
    }

    /**
     * 线程安全地读取当前计数：同样 synchronized，保证读到的一定是某次已完成的写的结果
     * 为什么读也要锁：锁保证读到的值不会落在"写进行到一半"的中间时刻，
     * 同时也保证可见性（一个线程写回的值，其他线程读的时候一定看得到）。
     *
     * @return 当前计数值
     */
    @Override
    public synchronized int getCount() {
        return count;
    }
}
