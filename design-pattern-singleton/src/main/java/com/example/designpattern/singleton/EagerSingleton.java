package com.example.designpattern.singleton;

/**
 * 【单例模式】（Singleton，创建型；白话：单例 = 整个程序运行期间只允许创建这一个实例，所有人共用）——饿汉式：类加载即创建实例
 * 意图：保证一个类仅有一个实例，并提供访问它的全局访问点。
 * 角色：单例（Singleton）——具体单例（ConcreteSingleton）：自己创建并持有全局唯一实例
 * 类结构：EagerSingleton 是"饿汉式"具体单例，实例由自身静态常量在类加载时完成创建，
 *         不依赖任何外部工厂；本模块中由 SingletonDemo 的 main 调用 EagerSingleton.getInstance()
 *         获取实例，并通过两次调用比对引用与 hashCode 演示全局唯一性。
 * 设计思路：静态常量 INSTANCE 在类加载的初始化阶段即完成 new，借助 JVM 类加载机制天然保证
 *         线程安全——类的初始化（clinit）只执行一次且由 JVM 内部加锁，因此无需任何同步代码，
 *         实现最简单；代价是"用空间换简单"：即使运行期从未使用该单例，实例也会被创建，
 *         若构造逻辑较重（占用内存、初始化耗时），则会造成资源浪费。
 * 优点：实现简单、线程安全；缺点：类加载即实例化，可能造成资源浪费（未使用也创建）。
 * 适用场景：单例对象轻量、创建成本低且确定会被使用；或希望启动阶段即完成初始化、
 *         尽早暴露配置/初始化错误的场景（fail-fast 思想）。
 * 通俗理解：整个公司只有一个公章——谁要用都来盖这个章，章本身只有一个，永远盖出同一个印。
 *         饿汉式就像"公司成立当天就把公章刻好放进柜子里"：不管有没有人来盖，先备着，
 *         第一个要盖章的人来了直接取用。对应到代码，INSTANCE 在类加载时就已创建好，
 *         首次调用 getInstance() 时直接拿到现成的实例，不用现场刻。
 */
public final class EagerSingleton {

    /**
     * 静态常量在类加载阶段初始化，由 JVM 保证线程安全
     * 为什么安全：类初始化（clinit）由 JVM 执行且全程加锁、只会发生一次，
     * 因此 INSTANCE 的创建天然原子且线程安全，不需要任何同步代码。
     */
    private static final EagerSingleton INSTANCE = new EagerSingleton();

    /**
     * 私有构造：杜绝外部 new
     * 为什么私有：构造器是产生新实例的唯一入口，私有化之后外界只能走 getInstance()，
     * 从根上杜绝"外部随意创建"，保证全局只有一个实例。
     */
    private EagerSingleton() {
    }

    /**
     * 获取全局唯一实例
     * 为什么无需同步：INSTANCE 在类加载阶段就已创建完毕，方法体只是读取并返回常量，
     * 读操作天然线程安全——这也是饿汉式比懒汉式实现更简单、无需加锁的根本原因。
     *
     * @return 唯一的 EagerSingleton 实例（每次调用返回同一个对象）
     */
    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
