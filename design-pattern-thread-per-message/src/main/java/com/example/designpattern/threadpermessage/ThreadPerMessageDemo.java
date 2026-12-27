package com.example.designpattern.threadpermessage;

/**
 * 【每消息一线程模式】(Thread Per Message，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Host（受理者——每条消息开一条新线程）、Request（消息/请求）、Helper（同步处理者——反例对比）、PoolHost（线程池受理者——线程复用变体）等模式角色组装起来跑一遍
 * 类结构：ThreadPerMessageDemo 扮演编排者：用 Host 连续受理 3 条消息，证明 handle 立即返回、
 *      各消息在独立线程并发处理；再用"同步串行"反例对比耗时；最后用 PoolHost 变体演示线程复用。
 * 设计思路：演示五步走——(1) 连续受理 3 单并计时，证明"受理耗时≈0、与处理耗时无关"；
 *      (2) 老板继续忙自己的，展示"受理方不被处理进度拖累"；
 *      (3) 观察 3 个店员线程并发干活（约 300ms 干完 3 单，而非串行 900ms）；
 *      (4) 反例对比：老板亲自同步串行做 3 单，耗时约 900ms 且期间无法接单；
 *      (5) 变体对比：PoolHost 固定 2 名店员处理 4 单，观察线程名复用（线程不新建、省开销）。
 * 适用场景：教学演示，直观感受"每消息一线程"的响应速度、并发隔离与线程开销。
 * 运行方式：java com.example.designpattern.threadpermessage.ThreadPerMessageDemo
 * 通俗理解：看一场饭馆高峰实况——老板（主线程）连按三个电话（受理 3 单），
 *      每单都秒回"已受理"（handle 立即返回），三个新店员（新线程）同时开工做菜（并发处理）；
 *      对比"老板自己做"（同步串行）的龟速；最后换固定 2 名正式店员（线程池）看线程复用。
 */
public class ThreadPerMessageDemo {

    /**
     * 程序入口：演示"受理即返回 + 每消息一线程并发处理"，并对比同步串行与线程池变体
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 每消息一线程模式（Thread Per Message）演示 ==========");
        System.out.println("玩法：受理一条消息 → 立刻新开一条线程处理 → 受理方马上接下一单\n");

        Host host = new Host();

        // ---- 第一步：连续受理 3 单，handle 立即返回 ----
        // 演示特征：受理与处理解耦——3 次 handle 的总耗时 ≈ 0ms（只花在开线程上），
        //          与每单 300ms 的处理耗时完全无关；老板接单速度不受做菜速度拖累
        System.out.println("【第一步】老板连续受理 3 单外卖，handle 立即返回...");
        long start = System.currentTimeMillis();
        Thread worker1 = host.handle(new Request(1, "宫保鸡丁"));
        Thread worker2 = host.handle(new Request(2, "鱼香肉丝"));
        Thread worker3 = host.handle(new Request(3, "麻婆豆腐"));
        long handleCost = System.currentTimeMillis() - start;
        System.out.println("3 单全部受理完毕，handle 总耗时 " + handleCost + " ms（每单都是「已受理，立即返回」）");

        // ---- 第二步：老板继续忙自己的，不受处理进度影响 ----
        // 演示特征：调用方线程自由了——3 个店员线程在后台做菜，老板继续接单、擦桌子
        System.out.println("\n【第二步】老板继续接第 4 单电话、擦桌子...（3 个店员线程正在后台并发做菜）");
        Thread.sleep(100); // 主线程忙自己的（3 单 300ms 的菜还在锅里）

        // ---- 第三步：join 等 3 个店员收工，看并发总耗时 ----
        // 演示特征：3 单在 3 条独立线程并发处理，总耗时约 300ms（而非串行的 900ms）——
        //          每消息一线程的并发加速与天然隔离（一单出错不拖累别的单）
        worker1.join();
        worker2.join();
        worker3.join();
        long totalCost = System.currentTimeMillis() - start;
        System.out.println("\n【第三步】3 个店员线程全部收工，从受理到做完总耗时约 " + totalCost + " ms（3 单并发，约等于一单的 300ms）");

        // ---- 第四步：反例对比——同步串行处理 ----
        // 演示特征：没有模式时只能"老板自己做"：一单一单串行做，总耗时约 900ms，
        //          期间老板被做菜占住、无法接新单——这正是每消息一线程要解决的问题
        System.out.println("\n【第四步】反例对比：老板亲自动手，同步串行处理 3 单...");
        Helper helper = new Helper();
        long syncStart = System.currentTimeMillis();
        helper.process(new Request(4, "清炒时蔬"));
        helper.process(new Request(5, "米饭"));
        helper.process(new Request(6, "酸辣汤"));
        long syncCost = System.currentTimeMillis() - syncStart;
        System.out.println("同步串行 3 单总耗时 " + syncCost + " ms（约 900ms），期间老板无法接单");

        // ---- 第五步：变体对比——PoolHost 线程池版（线程复用） ----
        // 演示特征：固定 2 名店员处理 4 单，观察线程名：只有 pool-1-thread-1/2 两条线程，
        //          前 2 单做完了继续做后 2 单——线程复用、不新建，大并发下的生产级改良
        System.out.println("\n【第五步】变体对比：PoolHost 线程池版——固定 2 名店员复用处理 4 单...");
        PoolHost poolHost = new PoolHost();
        poolHost.handle(new Request(7, "回锅肉"));
        poolHost.handle(new Request(8, "水煮鱼"));
        poolHost.handle(new Request(9, "干煸豆角"));
        poolHost.handle(new Request(10, "紫菜蛋花汤"));
        poolHost.shutdown(); // 温和停机：等 4 单全部做完（shutdown+awaitTermination 即两阶段终止）
        System.out.println("线程池版 4 单处理完成：2 条线程复用了 4 次派单，总耗时约 600ms（2 批并发）");

        System.out.println("\n==================================================");
        System.out.println("总结：每消息一线程=响应快、天然隔离，但线程开销大，适合短任务；"
                + "量大请换线程池版（Tomcat BIO→线程池/NIO 同路线）");
    }
}
