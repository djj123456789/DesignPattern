package com.example.designpattern.lazyinit;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【懒初始化模式】(Lazy Initialization，创建型惯用法)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ResourceHolder（容器——DCL 双重检查锁的懒加载持有者）、ExpensiveResource（昂贵资源——首次使用时才创建、之后复用缓存）等模式角色组装起来跑一遍
 * 类结构：LazyInitDemo 扮演编排者：先单线程演示"容器先有、资源后建、二次获取零开销"，
 *         再起 5 个线程并发抢首次获取，验证 DCL 保证"只创建一次"。
 * 设计思路：演示分三幕——第一幕证明"不用不建"（创建容器零成本）；
 *         第二幕用 System.currentTimeMillis 掐表对比首次获取（约 1 秒）与二次获取（约 0 毫秒）；
 *         第三幕用 CountDownLatch（白话：发令枪——让所有线程同一起跑线）让 5 个线程同时抢首次创建，
 *         最后断言创建次数恒为 1。
 * 适用场景：教学演示，完整覆盖懒初始化的三个卖点：延迟创建、复用缓存、并发安全。
 * 运行方式：java com.example.designpattern.lazyinit.LazyInitDemo
 * 通俗理解：一场"备用发电机"演练——先展示平时仓库里只有张存放证（容器空着，不花钱）；
 *         停电时掐表看第一个去推发电机的人花了多久（首次创建 1 秒）、第二个来借电的
 *         直接合闸（复用缓存，瞬间完成）；最后让 5 个"抢修员"同时冲进仓库，
 *         验出发电机只被推出过一次（并发只创建一个）。
 */
public class LazyInitDemo {

    /**
     * 程序入口：演示懒初始化的"不用不建、一次创建、复用缓存、并发安全"
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 懒初始化模式（Lazy Initialization）演示 ==========");

        // ---- 第一幕：容器先建，资源不建 ----
        System.out.println("\n【第一幕】不用不建：先创建容器，观察资源是否被创建");
        ResourceHolder holder = new ResourceHolder();
        // 演示特征：new ResourceHolder() 本身零成本——内部资源引用还是 null，
        //         昂贵资源（模拟 1 秒初始化）此时还没有被创建
        System.out.println("容器已创建，资源已创建？" + holder.isCreated() + "（false = 还没花一分钱建资源）");

        // ---- 第二幕：首次获取触发创建，二次获取直接复用 ----
        System.out.println("\n【第二幕】用时才建：首次获取 vs 二次获取的耗时对比");
        long t1 = System.currentTimeMillis();
        ExpensiveResource r1 = holder.getResource();
        long cost1 = System.currentTimeMillis() - t1;
        // 演示特征：第一次 getResource() 触发昂贵的初始化（约 1 秒）——这就是"第一次使用时才创建"
        System.out.println("首次获取耗时：" + cost1 + " ms（触发创建，很贵）");

        long t2 = System.currentTimeMillis();
        ExpensiveResource r2 = holder.getResource();
        long cost2 = System.currentTimeMillis() - t2;
        // 演示特征：第二次开始直接返回缓存的实例（约 0 ms），同一个对象长期复用
        System.out.println("二次获取耗时：" + cost2 + " ms（命中缓存，几乎免费）");
        System.out.println("两次获取是同一个对象？" + (r1 == r2) + "（true = 复用缓存，没有重复创建）");

        r1.query("SELECT * FROM t_user WHERE id = 1");

        // ---- 第三幕：并发抢首次创建，验证线程安全 ----
        System.out.println("\n【第三幕】并发安全：5 个线程同时抢首次获取，只允许创建一次");
        final ResourceHolder concurrentHolder = new ResourceHolder();
        final int threadCount = 5;
        // CountDownLatch 发令枪：让 5 个线程同时起跑，模拟"并发首次使用"的极端场景
        final CountDownLatch startGate = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        for (int i = 1; i <= threadCount; i++) {
            pool.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        startGate.await(); // 所有线程在此集合，等发令枪响
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    // 演示特征：5 个线程同时调 getResource()，DCL 双重检查锁保证
                    //         只有第一个进入创建区，其余 4 个复用它的成果
                    ExpensiveResource resource = concurrentHolder.getResource();
                    resource.query("SELECT 1（来自 " + Thread.currentThread().getName() + "）");
                }
            });
        }
        startGate.countDown(); // 发令枪响：5 个线程同时冲向 getResource()
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        // 演示特征：懒初始化正确性的硬指标——创建次数恒为 1，多一次少一次都是错的
        System.out.println("资源实际创建次数：" + concurrentHolder.getCreateCount()
                + "（必须为 1：证明并发下懒初始化也是线程安全的）");

        // ---- 收尾：关闭资源 ----
        System.out.println("\n【收尾】演示完毕，释放资源：");
        r1.close();
        concurrentHolder.getResource().close();

        System.out.println("\n==================================================");
    }
}
