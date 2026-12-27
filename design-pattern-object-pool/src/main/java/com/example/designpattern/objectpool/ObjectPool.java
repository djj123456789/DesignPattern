package com.example.designpattern.objectpool;

import java.util.ArrayList;
import java.util.List;

/**
 * 【对象池模式】（Object Pool，创建型）——对象池：统一保管资源，支持借出（borrow）与归还（return）
 * <p>
 * 意图：预先创建并保管一组可复用的对象，借出时取用、用完归还，避免昂贵对象的反复创建销毁。
 * 角色：对象池（Pool），对象池模式三大角色的核心——资源的"仓库 + 管家"。
 * 类结构：泛型类（JDK 8，类名后的 &lt;T&gt; 表示池中存放的资源类型，编译时确定）ObjectPool&lt;T&gt;；
 *         内部用 List（JDK 8 的 java.util.List 接口，有序集合）保存空闲资源，
 *         用 synchronized 代码块（Java 内置锁，同一时刻只允许一个线程进入的互斥区域）
 *         配合 wait()/notifyAll()（让线程原地等待 / 唤醒所有等待线程的同步机制）协调多线程；
 *         持有 ResourceFactory&lt;T&gt; 以便"池空且未达上限"时新建资源。
 * 设计思路：借用策略为——优先复用空闲资源（归还的资源回到空闲列表）；
 *         池空且已创建数量未达上限 maxTotal 时新建；池空且已达上限时调用 wait() 等待，
 *         直到有人归还并 notifyAll() 唤醒，这正是连接池"排队等可用连接"的真实行为。
 * 适用场景：数据库连接池（Druid/HikariCP 的原理）、线程池、网络连接池等资源复用场景。
 * <p>
 * 【通俗理解】本类就是"泳圈管理处"：泳圈用完还回来放在架子上（空闲列表），
 * 游客来借，架上有就直接给（复用）；架子空了但泳圈总数没超上限，就现场造一个（新建）；
 * 泳圈全借光且已到上限，游客只能排队等（wait 等待）有人还泳圈，
 * 管理处再喊他进场（notifyAll 唤醒）。
 */
public class ObjectPool<T> {

    /** 空闲资源列表：归还的资源都放回这里，等待下次被借出 */
    private final List<T> idleResources = new ArrayList<T>();

    /** 池中允许同时存在的资源总数上限（借出中 + 空闲的总和不超过它） */
    private final int maxTotal;

    /** 已经创建的资源总数（借出中 + 空闲） */
    private int totalCreated = 0;

    /** 资源工厂：池空且未达上限时，调用它来新建资源 */
    private final ResourceFactory<T> factory;

    /** 锁对象：synchronized 同步块与 wait/notifyAll 的协调基础 */
    private final Object lock = new Object();

    /**
     * 构造一个对象池
     * @param maxTotal 池中资源总数上限
     * @param factory  资源工厂，池需要新建资源时调用其 create() 方法
     */
    public ObjectPool(int maxTotal, ResourceFactory<T> factory) {
        this.maxTotal = maxTotal;
        this.factory = factory;
    }

    /**
     * 借出一个资源：优先复用空闲资源；池空且未达上限则新建；池空且达上限则等待归还
     * @return 一个可用的资源（可能是旧资源，也可能是新建的）
     * @throws InterruptedException 等待期间线程被中断时抛出（调用方需处理）
     */
    public T borrow() throws InterruptedException {
        synchronized (lock) {
            // 池里没有空闲资源，且已达上限无法新建 → 等待别人归还（连接池"排队等连接"的真实行为）
            while (idleResources.isEmpty() && totalCreated >= maxTotal) {
                System.out.println("      [池] 资源已用尽（0 空闲 / 共 " + maxTotal + " 个），线程进入等待队列...");
                lock.wait();
            }
            // 有空闲资源：直接从空闲列表取一个（最近归还的先被借出，即"栈"式取用）
            if (!idleResources.isEmpty()) {
                T resource = idleResources.remove(idleResources.size() - 1);
                System.out.println("      [池] 借出空闲资源（复用，不新建），当前空闲 " + idleResources.size() + " 个");
                return resource;
            }
            // 池空但未达上限：先登记"新建一个"，总数加一
            totalCreated++;
        }
        // 新建动作放在锁外执行：创建资源可能很慢，没必要让其他线程陪着一起等
        System.out.println("      [池] 无空闲资源且未达上限（" + totalCreated + "/" + maxTotal + "），新建一个...");
        return factory.create();
    }

    /**
     * 归还一个资源：放回空闲列表，并唤醒正在等待借资源的线程
     * @param resource 用完后要归还的资源对象
     */
    public void returnResource(T resource) {
        synchronized (lock) {
            // 归还的资源放回空闲列表，等待下次被借出
            idleResources.add(resource);
            System.out.println("      [池] 资源已归还，当前空闲 " + idleResources.size() + " 个");
            // 唤醒所有等待借资源的线程：它们会重新检查池状态，借到资源或被再次挂起
            lock.notifyAll();
        }
    }

    /**
     * 获取当前空闲资源数量（用于演示中打印池状态）
     * @return 空闲资源个数
     */
    public int getIdleCount() {
        synchronized (lock) {
            return idleResources.size();
        }
    }
}
