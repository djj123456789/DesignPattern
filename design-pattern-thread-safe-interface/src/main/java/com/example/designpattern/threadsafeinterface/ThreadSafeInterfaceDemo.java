package com.example.designpattern.threadsafeinterface;

/**
 * 【线程安全接口模式】(Thread-Safe Interface，并发类)——演示客户端：同一套并发测试跑在两种实现上，看计数一正一误
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 CounterService（接口——只承诺业务方法、不暴露锁概念）、ThreadSafeCounterService（线程安全实现——同步藏在组件内部）、UnsafeCounterService（线程不安全实现——无同步的反例）等模式角色组装起来跑一遍
 * 类结构：ThreadSafeInterfaceDemo 扮演编排者：创建 20 个线程（每个累加 1000 次）并发打
 *         同一个 CounterService——先打线程安全版 ThreadSafeCounterService（计数分毫不差），
 *         再打线程不安全版 UnsafeCounterService（计数丢失）；与 CounterService 接口协作，
 *         全程只面向接口调用，测试代码一行同步代码都不写。
 * 设计思路：分五步演示——(1) 说明接口契约：调用方只见 increment/getCount，不见任何锁；
 *         (2) 并发测试线程安全版：20 线程×1000 次=期望 20000，验证"组件内部同步"让
 *         调用方零同步也正确（且每次运行结果都确定）；(3) 同样的测试原封不动跑在
 *         不安全版上：结果小于 20000，丢更新现形；(4) 再跑一次不安全版：每次结果都
 *         不同——竞态（结果取决于线程执行顺序）的随机性；(5) 对照真实框架讲解。
 *         所有测试线程都 join 收工（join：主线程等待该线程结束），演示干净退出。
 * 适用场景：教学演示，直观感受"接口不暴露锁概念、组件内部处理并发"带来的调用方解放。
 * 运行方式：java com.example.designpattern.threadsafeinterface.ThreadSafeInterfaceDemo
 * 通俗理解：同一批人推两种门——真自动门（安全版）和假自动门（不安全版）外观一模一样：
 *         20 个人同时进出 1000 趟，真自动门进出计数一次不差（20000），假自动门
 *         因为两个人常挤在一起被当成一次（丢更新），计数明显偏少，而且每次挤丢多少人还不一样。
 */
public class ThreadSafeInterfaceDemo {

    /** 并发测试的线程数 */
    private static final int THREAD_COUNT = 20;

    /** 每个线程累加的次数 */
    private static final int INCREMENTS_PER_THREAD = 1000;

    /**
     * 程序入口：演示线程安全接口模式——同一套零同步的调用代码，安全版分毫不差、不安全版丢更新
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 join 等待工作线程时被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 线程安全接口模式（Thread-Safe Interface）演示 ==========");
        System.out.println("玩法：20 个线程并发给同一个计数器各加 1000 次（期望 20000），调用方一行同步代码都不写\n");

        // 1. 演示模式特性：接口不暴露锁概念——CounterService 上只有业务方法，
        //    调用方想"忘记加锁"都不可能，因为契约里压根没有锁
        System.out.println("【第一步】接口契约：CounterService 只有 increment/getCount 两个业务方法，没有任何锁概念");
        System.out.println("  >> 加不加锁、怎么加锁，是组件内部的事——这就是线程安全接口模式的核心承诺\n");

        // 2. 并发测试线程安全版
        //    演示特征：组件内部处理并发——所有 synchronized 都藏在实现类里，
        //    调用方代码零同步，20 线程并发也必然得到精确的 20000（确定性：每次运行都一样）
        System.out.println("【第二步】变体一：线程安全版 ThreadSafeCounterService（同步封装在组件内部）");
        CounterService safeCounter = new ThreadSafeCounterService();
        runConcurrentTest(safeCounter);
        System.out.println("  期望计数：" + THREAD_COUNT * INCREMENTS_PER_THREAD
                + "，实际计数：" + safeCounter.getCount()
                + " —— 分毫不差（组件内部同步兜底，调用方不用加锁）\n");

        // 3. 同样的测试原封不动跑在不安全版上
        //    演示特征：接口一样、调用方式一样，唯独内部没有同步——丢更新现形：
        //    多线程同时 count++ 互相覆盖，最终计数通常小于期望值
        System.out.println("【第三步】变体二：线程不安全版 UnsafeCounterService（反例，无任何同步）");
        CounterService unsafeCounter = new UnsafeCounterService();
        runConcurrentTest(unsafeCounter);
        System.out.println("  期望计数：" + THREAD_COUNT * INCREMENTS_PER_THREAD
                + "，实际计数：" + unsafeCounter.getCount()
                + " —— 少了 " + (THREAD_COUNT * INCREMENTS_PER_THREAD - unsafeCounter.getCount())
                + " 次（丢更新：并发写操作互相覆盖）\n");

        // 4. 再跑一次不安全版：结果又不一样
        //    演示特征：竞态条件的随机性——丢多少取决于线程执行顺序，每次运行都不同；
        //    这正是并发 bug 最阴险的地方：测试时可能"偶尔正常"，生产上才爆发
        System.out.println("【第四步】同样的不安全版再测一次（每次丢的数量都不一样）");
        CounterService unsafeCounter2 = new UnsafeCounterService();
        runConcurrentTest(unsafeCounter2);
        System.out.println("  实际计数：" + unsafeCounter2.getCount()
                + "（与上次的 " + unsafeCounter.getCount() + " 不同——竞态的随机性，并发 bug 因此难查）\n");

        // 5. 对照真实框架
        //    演示特征：模式在 JDK 中的落地——同步藏在组件内部，接口与调用方无感
        System.out.println("【第五步】对照真实世界：JDK 里的线程安全接口");
        System.out.println("  - ConcurrentHashMap：多线程 put/get 都安全，用法与普通 Map 无异（内部 CAS + 分段锁）");
        System.out.println("  - Vector / Hashtable：所有方法内部 synchronized，调用方无感知");
        System.out.println("  - Collections.synchronizedMap：给普通 Map 包一层同步包装，同样对外零锁概念");
        System.out.println("  - 反例：多线程共享 HashMap 做 put 会丢数据甚至死循环——锁若不封装，早晚有人漏锁");

        System.out.println("\n==================================================");
        System.out.println("总结：接口只承诺业务，锁封装在组件内部——调用方零同步即线程安全，想漏锁都难");
    }

    /**
     * 并发测试：启动 THREAD_COUNT 个线程，每个线程对计数器累加 INCREMENTS_PER_THREAD 次，全部 join 后返回
     * 为什么 join：保证所有线程都跑完再读计数，避免"测试还没结束就读结果"的假象；
     * 也保证所有线程干净退出、演示确定收尾。
     *
     * @param counter 被测计数器（测试代码只面向 CounterService 接口，不感知实现是否同步）
     * @throws InterruptedException 主线程 join 等待时被中断
     */
    private static void runConcurrentTest(final CounterService counter) throws InterruptedException {
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            final int threadNo = i;
            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int j = 0; j < INCREMENTS_PER_THREAD; j++) {
                        counter.increment();    // 调用方眼里这只是一个普通方法调用，不需要任何加锁动作
                    }
                }
            }, "累加线程-" + (threadNo + 1));
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();  // join：主线程等待该线程结束，保证"全部跑完再读结果"
        }
        System.out.println("  " + THREAD_COUNT + " 个线程已全部收工（join 等待完毕）");
    }
}
