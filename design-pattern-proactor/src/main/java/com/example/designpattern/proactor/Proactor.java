package com.example.designpattern.proactor;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【前摄器模式】(Proactor，并发模式)——前摄器：接收异步操作的投递，内部维护完成队列并统一分派完成事件
 * 意图：发起方把异步操作投递给前摄器后立刻获得返回；操作完成后由操作线程把完成事件
 *      投进完成队列，前摄器内部的分派线程从队列取出事件、按事件上登记的处理器统一回调——
 *      即"完成事件驱动"：操作完成是系统负责的事，完成后系统通知处理器来处理结果。
 * 角色：前摄器（Proactor）——前摄器模式的核心角色，完成事件的收集与分派中枢。
 * 类结构：持有完成队列 BlockingQueue&lt;CompletionEvent&gt;（线程安全的阻塞队列）、
 *         已投递/已分派计数器（AtomicInteger 原子计数）；构造时启动分派线程；
 *         submit() 投递异步操作、postCompletion() 接收完成事件入队、
 *         awaitAllDispatched() 等待全部完成事件分派完毕。
 * 设计思路：投递与执行分离——submit 只登记数量并启动异步操作（立即返回）；
 *         分派线程轮询完成队列（poll 带超时），取出事件就回调事件上的处理器；
 *         当"已分派数 == 已投递数"时说明全部事件处理完毕，分派线程下班。
 *         完成队列按完成先后排列事件——先完成的操作先被通知（完成顺序与投递顺序无关），
 *         这正是"完成事件驱动"的直观体现。
 * 适用场景：高性能异步 IO 框架的核心循环（Windows IOCP 的完成端口即此思想）。
 * 框架对照：Windows IOCP（完成端口：IO 完成后系统把完成包投进队列，工作线程取出处理）、
 *          Netty 的异步事件通知（操作完成回调 ChannelFutureListener）；
 *          与本项目 reactor 模块对比：Reactor=就绪事件驱动（事件就绪了我主动去读去处理），
 *          Proactor=完成事件驱动（系统把结果处理好后通知我来取）。
 * 通俗理解：本类就是"快递柜总控系统"——寄件人投递（submit）后立刻走人；
 *         快递员送完货把包裹放进柜子（postCompletion 入队）；柜子系统后台值班员
 *         （分派线程）盯着柜子（完成队列），一有新包裹就按预留电话通知取件人
 *         （回调处理器）；先到的包裹先通知，跟寄件顺序无关。
 */
public class Proactor {

    /** 完成队列：存放已完成的完成事件，线程安全（阻塞队列自带并发控制） */
    private final BlockingQueue<CompletionEvent> completionQueue =
            new LinkedBlockingQueue<CompletionEvent>();

    /** 已投递的异步操作数量（原子计数：多个操作线程并发投递也不会数错） */
    private final AtomicInteger submittedCount = new AtomicInteger(0);

    /** 已分派（回调完毕）的完成事件数量 */
    private final AtomicInteger dispatchedCount = new AtomicInteger(0);

    /** 分派线程：轮询完成队列、统一回调完成处理器 */
    private final Thread dispatcherThread;

    /**
     * 构造前摄器：启动内部的分派线程，开始轮询完成队列
     */
    public Proactor() {
        dispatcherThread = new Thread(new Runnable() {
            @Override
            public void run() {
                // 分派循环：从完成队列取事件、回调处理器（详见 demultiplex 方法）
                demultiplex();
            }
        }, "前摄器-完成事件分派线程");
        // 前摄器一建好就上岗值班，等待完成事件到来
        dispatcherThread.start();
    }

    /**
     * 投递异步操作：登记数量并启动该操作，立即返回（不阻塞发起方）
     * @param operation 要投递的异步操作
     */
    public void submit(AsyncOperation operation) {
        // 先登记投递数量（分派线程据此判断"是否全部完成"），再启动异步操作
        submittedCount.incrementAndGet();
        // 启动异步操作：内部开线程执行，本方法立即返回——发起方投递完就能继续干别的
        operation.execute(this);
    }

    /**
     * 接收完成事件入队（由异步操作线程在操作完成后调用）
     * @param event 完成事件
     */
    public void postCompletion(CompletionEvent event) {
        // 完成事件入队：offer 不会阻塞，队列容量无限（LinkedBlockingQueue 无界）
        completionQueue.offer(event);
    }

    /**
     * 等待全部已投递操作的完成事件被分派完毕（阻塞调用方直到所有处理器都被回调完）
     * @throws InterruptedException 等待分派线程时被中断
     */
    public void awaitAllDispatched() throws InterruptedException {
        // 分派线程处理完全部事件后会自己下班，join 等待它收工即"全部回调完毕"
        dispatcherThread.join();
    }

    /**
     * 分派循环：轮询完成队列，取出完成事件并回调其处理器；全部处理完则线程下班
     */
    private void demultiplex() {
        while (true) {
            CompletionEvent event = null;
            try {
                // 带超时轮询：200 毫秒内没等到事件就先醒来检查一次"是否全部处理完了"
                event = completionQueue.poll(200, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                // 分派线程被打断则收工（演示中不会走到这里）
                Thread.currentThread().interrupt();
                return;
            }
            if (event != null) {
                // 分派完成事件：统一回调事件上登记的完成处理器——"系统通知处理器来处理结果"
                System.out.println("  [前摄器] 从完成队列取出完成事件：" + event.getOperationName());
                event.getHandler().onCompleted(event.getResult());
                dispatchedCount.incrementAndGet();
            } else if (dispatchedCount.get() > 0 && dispatchedCount.get() == submittedCount.get()) {
                // 队列已空且已投递的操作全部处理完毕：分派线程下班（演示约定：先投递完再等待；
                // dispatchedCount > 0 防止前摄器刚建好、还没有任何投递时就提前下班）
                return;
            }
        }
    }
}
