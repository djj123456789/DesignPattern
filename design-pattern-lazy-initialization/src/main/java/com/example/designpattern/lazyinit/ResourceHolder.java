package com.example.designpattern.lazyinit;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【懒初始化模式】(Lazy Initialization，创建型惯用法)——资源持有者（ResourceHolder）：懒加载容器
 * 职责：对外提供 getResource()；第一次调用时才真正创建 ExpensiveResource，
 *       之后的调用直接返回已创建的实例——"第一次使用才创建，之后永远复用"。
 * 角色：懒加载容器（Lazy Holder）——模式的实现主体，负责"推迟创建 + 全局复用 + 线程安全"三件事。
 * 类结构：ResourceHolder 持有 volatile 的 ExpensiveResource 引用（初始为 null）、
 *         一个 AtomicInteger 计数器（记录实际创建次数，用于验证"只创建一次"），
 *         getResource() 用"双重检查锁"（Double-Checked Locking，DCL，白话：先查一次要不要创建，
 *         加锁后再查一次，都通过才创建）实现线程安全的懒初始化。
 * 设计思路：懒初始化的两大难点——(1) 何时创建？答案：第一次用到时；
 *         (2) 多线程同时第一次使用时怎么保证只创建一个？答案：DCL + volatile。
 *         volatile 保证"引用可见 + 禁止指令重排"（白话：创建动作完整完成后，引用才对其他线程可见），
 *         否则别的线程可能看到"半个对象"。
 * 适用场景：任何创建成本高、又不一定用得上的单例式资源：连接池、配置加载器、缓存预热等。
 * 通俗理解：公司里的备用发电机——平时仓库里只有一张"发电机存放证"（null 引用），
 *         停电时第一个赶到的人负责把发电机推出来（第一次 getResource 真正创建），
 *         之后停电大家直接共用这一台；要是两个人同时赶到（并发），锁保证只有一个人
 *         真的去推发电机，另一个在外面等着，推出来后共用同一台。
 */
public class ResourceHolder {

    /** 被懒加载的资源引用：volatile 保证多线程下"创建完成"的可见性与顺序性（DCL 的关键） */
    private volatile ExpensiveResource resource;

    /** 实际创建次数：无论多少线程调用，正确实现下这个值永远是 1（并发验证的判据） */
    private final AtomicInteger createCount = new AtomicInteger(0);

    /**
     * 获取资源：第一次调用时创建，之后直接返回缓存的实例（懒初始化 + 线程安全）
     * 双重检查锁（DCL）流程：
     * 第一次判空（不加锁，快路径）：大多数调用走到这里发现资源已存在，直接返回，几乎零开销；
     * 加锁：两个线程可能同时通过第一次判空，用 synchronized 保证只有一个进入创建区；
     * 第二次判空（加锁后）：后拿到锁的线程再查一次，发现已被创建就不再重复创建。
     *
     * @return 唯一的 ExpensiveResource 实例（第一次调用创建，之后复用同一个）
     */
    public ExpensiveResource getResource() {
        // 第一次判空：资源已存在就直接返回，避免每次都加锁（加锁有开销）
        if (resource == null) {
            // 同步块：只锁"创建"这段关键区，保证并发下只创建一个实例
            synchronized (this) {
                // 第二次判空：拿到锁后发现别人已经创建好了，就直接用现成的
                if (resource == null) {
                    System.out.println("    [懒初始化触发] 第一次使用资源，开始创建（仅此一次）...");
                    resource = new ExpensiveResource("数据库连接");
                    createCount.incrementAndGet(); // 计数器 +1：验证并发下也只会走到这里一次
                }
            }
        }
        return resource;
    }

    /**
     * 查询资源是否已被创建
     *
     * @return true = 已创建（发生过懒初始化）；false = 尚未创建
     */
    public boolean isCreated() {
        return resource != null;
    }

    /**
     * 查询实际创建次数
     * 说明：懒初始化正确性的硬指标——无论多少线程并发调用，创建次数必须恒为 1。
     *
     * @return 资源实际被创建的次数
     */
    public int getCreateCount() {
        return createCount.get();
    }
}
