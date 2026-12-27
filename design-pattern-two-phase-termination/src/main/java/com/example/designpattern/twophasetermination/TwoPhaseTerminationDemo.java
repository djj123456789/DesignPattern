package com.example.designpattern.twophasetermination;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【两阶段终止模式】(Two-Phase Termination，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 GracefulWorker（工作者线程——收到停止请求后干完手头任务、finally 清理再退出）等模式角色组装起来跑一遍
 * 类结构：TwoPhaseTerminationDemo 扮演编排者：启动 1 名 GracefulWorker 让它循环干活，
 *      时机成熟后主线程先"请停"（第一阶段）、再 join 等它体面退出（第二阶段）；
 *      最后用 JDK 的 ExecutorService.shutdown()+awaitTermination() 重演同一流程作为变体对比。
 * 设计思路：演示四步走——(1) worker 持续干活，展示"长命线程"的状态；
 *      (2) 主线程在它任务做到一半时请停，展示"手头任务做完才退"（不烂尾）；
 *      (3) join 返回即"确认退出"，展示"等它真退了才收工"（不提前走人）；
 *      (4) 变体对比：JDK 现成的 shutdown()+awaitTermination() 重演同一流程。
 * 适用场景：教学演示，直观观察"请停-等待-确认"的优雅停机全过程。
 * 运行方式：java com.example.designpattern.twophasetermination.TwoPhaseTerminationDemo
 * 通俗理解：像看一次"体面下班"的实况——同事（worker）正专心干活，你（主线程）过去
 *      轻拍一下："忙完手头这份就下班吧"；他没有掀桌子走人，而是把手头活儿利索收尾、
 *      关电脑、关灯（清理资源），你确认他真走了（join 返回）才锁门离开。
 */
public class TwoPhaseTerminationDemo {

    /**
     * 程序入口：演示"第一阶段请求停止 → worker 干完手头任务 → 第二阶段 join 确认退出"的完整流程
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join/awaitTermination 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 两阶段终止模式（Two-Phase Termination）演示 ==========");
        System.out.println("原则：不能粗暴 kill 线程（会留烂摊子）；先发停止请求，等它体面退出后再确认\n");

        // ---- 第一步：启动 worker，让它循环干活 ----
        // 演示特征：worker 是长命线程，一轮一轮处理任务（每任务约 600ms），不会自己停
        System.out.println("【第一步】启动工作者线程，开始循环干活...");
        GracefulWorker worker = new GracefulWorker("送餐骑手线程");
        Thread workerThread = new Thread(worker, "送餐骑手线程");
        workerThread.start();

        // 主线程等 900ms：此刻任务#1 已做完（600ms），任务#2 正做到一半（900ms 落在任务#2 中间）
        Thread.sleep(900);

        // ---- 第二步：第一阶段——请求停止 ----
        // 演示特征：shutdown() 只"请停"（置标志 + interrupt 唤醒），不杀线程；
        //          worker 被叫醒后先把手头任务#2 做完，才退出循环——任务不烂尾
        System.out.println("\n【第二步】主线程请求停止（第一阶段：请停一下）");
        worker.shutdown();

        // ---- 第三步：第二阶段——等待并确认退出 ----
        // 演示特征：主线程 join 死等 worker 真正退场（join：停下来等子线程结束）；
        //          worker 在 finally 中完成清理后线程才结束，join 才返回——"确认退出"有了实锤
        System.out.println("\n【第三步】主线程 join 等待 worker 体面退出（第二阶段：确认退出）...");
        workerThread.join(); // 等到 worker 干完手头任务、清理完资源、线程结束，这里才返回
        System.out.println("主线程确认：worker 已体面退出（join 返回），停机流程全部完成");

        // ---- 第四步：变体对比——JDK 现成的两阶段终止 ----
        // 演示特征：ExecutorService 的 shutdown() 就是"第一阶段请停"（不再接新任务、温和停机），
        //          awaitTermination() 就是"第二阶段确认退出"（限时等待线程池所有线程结束）；
        //          与本模块手写 GracefulWorker 的 shutdown()+join 一一对应
        System.out.println("\n【第四步】变体对比：JDK ExecutorService 重演两阶段终止");
        ExecutorService pool = Executors.newSingleThreadExecutor();
        pool.execute(new Runnable() {
            @Override
            public void run() {
                System.out.println("    [" + Thread.currentThread().getName() + "] 处理一笔模拟任务（sleep 500ms）...");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // 被中断：恢复中断标志（并发编程的礼貌做法）
                }
                System.out.println("    [" + Thread.currentThread().getName() + "] 模拟任务完成");
            }
        });
        pool.shutdown(); // 第一阶段：温和停机——已提交的任务继续跑完，新任务不再受理
        boolean terminated = pool.awaitTermination(5, TimeUnit.SECONDS); // 第二阶段：限时确认退出
        System.out.println("JDK 版两阶段终止完成：" + (terminated ? "线程池线程全部体面退出" : "超时未退出"));

        System.out.println("\n==================================================");
        System.out.println("总结：shutdown()=请停一下；join/awaitTermination()=确认退出；finally=清理资源——三件套缺一不可");
    }
}
