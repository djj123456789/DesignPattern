package com.example.designpattern.singleton;

/**
 * 【单例模式】（Singleton，创建型）——静态内部类（Holder）式：把实例交给静态内部类的类加载时机创建，懒加载与线程安全兼得
 * 意图：保证一个类仅有一个实例，并提供访问它的全局访问点。
 * 角色：单例（Singleton）——具体单例（ConcreteSingleton）：借助静态内部类按需创建并持有全局唯一实例
 * 类结构：HolderSingleton 是"静态内部类（Holder）式"具体单例，实例不在本类加载时创建，
 *         而是放在静态内部类 SingletonHolder 的静态常量里；本模块中由 SingletonDemo 的 main
 *         两次调用 getInstance() 演示——首次调用触发内部类加载并创建实例，之后调用直接复用
 *         （比对 hashCode 验证唯一性）。
 * 设计思路：静态内部类式综合了饿汉式与懒汉式的优点：外部类 HolderSingleton 被加载时，
 *         内部类 SingletonHolder 并不会被加载，只有首次调用 getInstance() 访问
 *         SingletonHolder.INSTANCE 时，JVM 才会加载内部类并执行 INSTANCE 的初始化——
 *         天然实现懒加载（不用不创建，不浪费资源）；而类的初始化（clinit）由 JVM
 *         保证只执行一次且全程加锁，因此 INSTANCE 的创建天然线程安全，
 *         无需 volatile、无需 synchronized 同步代码，代码量与饿汉式一样精简。
 *         这是《Effective Java》推荐的"既能延迟初始化又线程安全"的经典实现，
 *         也是"用 JVM 类加载机制代替自己写同步代码"的典型范例。
 * 优点：懒加载 + 线程安全 + 无同步开销 + 实现简单；比 DCL 更优雅（省去 volatile 与双检判空的细节）。
 * 适用场景：单例对象创建成本较高、希望延迟到首次使用时再创建，同时要求线程安全、
 *         又不想写 DCL 双重检查锁细节的生产场景。
 * 通俗理解：整个公司只有一个公章——谁要用都来盖这个章，章本身只有一个，永远盖出同一个印。
 *         静态内部类式就像"公章放在内部储物间（SingletonHolder）里"：
 *         公司（外部类）成立时并不急着刻章（类加载不创建实例），
 *         第一个来盖章的人打开储物间门的那一刻（首次调用 getInstance() 触发内部类加载），
 *         JVM 这间"只有一个门卫且只开一次门"的屋子才把章刻好放进去（INSTANCE 初始化），
 *         之后再来的人直接取用，安全又省心。
 */
public final class HolderSingleton {

    /**
     * 私有构造：杜绝外部 new
     * 为什么私有：封死"外部 new"这条产生新实例的通道，迫使所有调用方走 getInstance()，
     * 从而保证实例只能由该类自己创建且全局唯一。
     */
    private HolderSingleton() {
    }

    /**
     * 静态内部类：单例实例的真正"藏身之处"
     * 为什么这样设计：外部类 HolderSingleton 被加载时，内部类 SingletonHolder 并不会被加载；
     * 只有首次调用 getInstance() 访问 SingletonHolder.INSTANCE 时，JVM 才会加载并初始化内部类，
     * 从而把"创建实例"推迟到真正使用的那一刻——这就是懒加载（不用不创建）的来源。
     */
    private static class SingletonHolder {

        /**
         * 静态常量在内部类加载时初始化，由 JVM 的类初始化机制保证线程安全
         * 为什么安全：类初始化（clinit）由 JVM 执行且全程加锁、只会发生一次，
         * 因此 INSTANCE 的创建天然原子且线程安全，不需要 volatile 与 synchronized。
         */
        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    /**
     * 获取全局唯一实例（静态内部类 Holder 式的核心）
     * 为什么无需任何同步代码：本方法只做一件事——返回 SingletonHolder.INSTANCE；
     * 首次访问该字段时 JVM 加载内部类并初始化 INSTANCE（由 JVM 保证只执行一次、线程安全），
     * 之后每次调用只是读取一个已初始化好的常量，读操作天然线程安全。
     *
     * @return 唯一的 HolderSingleton 实例（首次调用时随内部类加载而创建，之后调用直接复用）
     */
    public static HolderSingleton getInstance() {
        return SingletonHolder.INSTANCE;    // 访问静态内部类的静态常量：首次访问触发内部类加载并创建实例，之后直接返回已创建好的同一实例
    }
}
