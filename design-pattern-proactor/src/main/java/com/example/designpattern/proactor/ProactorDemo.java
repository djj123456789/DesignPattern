package com.example.designpattern.proactor;

/**
 * 【前摄器模式】(Proactor，并发模式)——演示客户端：先看裸异步+直接回调（变体一），
 * 再看前摄器托管完成事件（变体二），观察"投递即返回、完成事件驱动、完成顺序与投递顺序无关"。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Proactor（前摄器——完成事件的收集与分派中枢）、AsyncOperation（异步操作——投递即返回）、LogCompletionHandler（完成处理器——统一回调）等模式角色组装起来跑一遍
 * 类结构：ProactorDemo 扮演编排者（发起方）：变体一直接 new AsyncOperation 并 execute，
 *         变体二创建前摄器 Proactor 并 submit 三个异步操作，与 CompletionHandler/
 *         LogCompletionHandler/CompletionEvent/AsyncOperation 协作演示。
 * 设计思路：分六步演示——(1) 裸异步：投递后发起方只能自己 join 干等（没有系统帮通知）；
 *         (2) 创建前摄器（内部启动完成事件分派线程）；(3) 连续投递 3 个耗时不同的异步操作，
 *         每次投递都立即返回；(4) 发起方忙自己的事；(5) 等待前摄器把完成事件全部回调，
 *         观察"先完成的先通知、与投递顺序无关"；(6) 对照 Reactor（本项目 reactor 模块）。
 * 适用场景：教学演示，直观对比"裸回调"与"前摄器托管"两种写法，感受完成事件驱动。
 * 运行方式：java com.example.designpattern.proactor.ProactorDemo
 * 通俗理解：看两套收快递的姿势——第一套（变体一）：寄完件不敢走，站门口干等快递员回来
 *         （发起方自己 join）；第二套（变体二）：寄完件转身忙别的，包裹进快递柜后
 *         柜子系统（前摄器）按取件码通知取件人（完成回调），先到的先通知。
 */
public class ProactorDemo {

    /**
     * 程序入口：演示前摄器模式——投递即返回、完成事件驱动、统一回调完成处理器
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 join 等待时被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 前摄器模式（Proactor）演示 ==========");
        System.out.println("玩法：投递异步操作立刻返回，操作完成后系统投递完成事件、统一回调处理器\n");

        // 1. 变体一：裸异步 + 直接回调（没有前摄器托管）
        //    演示特征：反衬前摄器的价值——没有系统帮通知，发起方投递后只能自己
        //    join 干等（或 sleep 猜时间），完成回调还发生在操作线程里、发起方管不着
        System.out.println("【第一步】变体一：裸异步+直接回调（没有前摄器托管）");
        LogCompletionHandler handler1 = new LogCompletionHandler("日志处理器");
        AsyncOperation op1 = new AsyncOperation("裸异步-报告生成", "quarterly report", 300L, handler1);
        Thread worker1 = op1.execute();
        System.out.println("  >> 投递完成，继续干别的？不行——发起方得自己 join 干等结果（这就是没有前摄器的尴尬）");
        worker1.join(); // 发起方自己盯结果：操作线程完成后直接回调处理器
        System.out.println();

        // 2. 变体二：创建前摄器（构造时即启动内部"完成事件分派线程"值班）
        //    演示特征：前摄器=完成事件的收集与分派中枢——系统准备好"帮发起方盯结果"
        System.out.println("【第二步】变体二：创建前摄器（内部完成事件分派线程上岗值班）");
        Proactor proactor = new Proactor();
        System.out.println("  >> 前摄器已就绪，开始接收异步操作投递\n");

        // 3. 连续投递 3 个耗时不同的异步操作，每次投递都立即返回
        //    演示特征：投递即返回——submit 只负责启动操作，发起方不等结果、不被阻塞
        System.out.println("【第三步】连续投递 3 个异步操作（耗时 500/200/800 毫秒），每次投递都立即返回");
        proactor.submit(new AsyncOperation("生成日报", "daily report", 500L,
                new LogCompletionHandler("日志处理器")));
        System.out.println("  >> 投递完成，继续干别的（操作1 生成日报 在后台跑着）");
        proactor.submit(new AsyncOperation("生成周报", "weekly report", 200L,
                new LogCompletionHandler("日志处理器")));
        System.out.println("  >> 投递完成，继续干别的（操作2 生成周报 在后台跑着）");
        proactor.submit(new AsyncOperation("生成月报", "monthly report", 800L,
                new LogCompletionHandler("日志处理器")));
        System.out.println("  >> 投递完成，继续干别的（操作3 生成月报 在后台跑着）\n");

        // 4. 发起方忙自己的事：完全不盯后台操作
        //    演示特征：发起方被解放——投递完就自由了，后台操作由前摄器盯着
        System.out.println("【第四步】发起方忙自己的事，完全不盯后台操作...");
        System.out.println("  发起方：写代码、开会、喝茶...（3 个异步操作正在后台执行）");
        Thread.sleep(100L); // 发起方忙自己的（此时 3 个操作都还没完成）
        System.out.println();

        // 5. 等待前摄器把全部完成事件回调完毕
        //    演示特征：完成事件驱动——操作完成后系统（前摄器）从完成队列取出事件、
        //    统一回调处理器；观察输出顺序：周报(200ms)先于日报(500ms)、月报(800ms)被通知，
        //    先完成的先通知，与投递顺序无关——这是前摄器"完成事件驱动"的直接体现
        System.out.println("【第五步】等待前摄器分派全部完成事件...");
        proactor.awaitAllDispatched();
        System.out.println("  >> 3 个完成事件全部回调完毕：先完成的先通知（周报→日报→月报），与投递顺序无关\n");

        // 6. 对照讲解：前摄器 vs 反应器（本项目 reactor 模块）
        //    演示特征：两种事件驱动模型的边界——前摄器=完成事件驱动（系统通知我来处理），
        //    反应器=就绪事件驱动（事件就绪了我主动去处理）
        System.out.println("【第六步】对照：前摄器 vs 反应器");
        System.out.println("  - 前摄器（Proactor）：完成事件驱动——操作完成后系统通知处理器来取结果");
        System.out.println("    （快递柜：放进柜子后系统通知你取件；Windows IOCP / Netty 异步回调）");
        System.out.println("  - 反应器（Reactor）：就绪事件驱动——事件就绪后我主动去读去处理");
        System.out.println("    （快递员敲门：门铃响了我主动去开门；NIO epoll / Netty 事件循环）");
        System.out.println("  - 一句话：Reactor=我主动去处理，Proactor=系统通知我来处理");

        System.out.println("\n==================================================");
        System.out.println("总结：前摄器=投递即返回+完成事件队列+系统统一回调，发起方全程不被阻塞");
    }
}
