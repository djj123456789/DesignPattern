package com.example.designpattern.workerthread;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【工作者线程模式】(Worker Thread，并发模式)——通道（Channel）：请求队列 + 固定工作者线程
 * 职责：接收客户端投递的请求放入队列，由固定数量的工作者线程逐个取出执行；屏蔽线程创建细节。
 * 角色：通道（Channel）——模式的核心枢纽：对生产者提供 takeRequest()，对内维护
 *       请求队列（ArrayBlockingQueue）与固定工作者线程池（ThreadPoolExecutor）。
 * 类结构：Channel 内部持有 ThreadPoolExecutor（固定 3 个核心线程 = 3 名固定工作者）、
 *         有界阻塞队列 ArrayBlockingQueue（容量 10，队列满时提交会被拒绝）、
 *         自定义 ThreadFactory（给线程起名 Worker-1/2/3，输出更直观）。
 * 设计思路：JDK 8 的 ExecutorService 就是 Worker Thread 模式的现成实现——"提交任务"与"执行任务"
 *         天然解耦。这里显式构造 ThreadPoolExecutor 而不是用 Executors.newFixedThreadPool 的默认封装，
 *         是为了把"队列"这个角色摆到台面上：可以随时查看排队中的请求数（getQueue().size()），
 *         让"请求队列 + 固定工作者线程"这两大组成看得见、摸得着。
 * 适用场景：任何需要"削峰填谷"（白话：任务来得猛，用队列暂存、由固定线程慢慢消化）的场景：
 *         Web 容器线程池、MQ 消费端、后台批处理等。
 * 通俗理解：银行营业厅——取号机出来的号单进入"待办队列"，营业厅固定开 3 个窗口（固定工作者）；
 *         窗口办完一号才叫下一号，队列负责吸收客流高峰，窗口数量不随人数暴涨而增加。
 */
public class Channel {

    /** 固定工作者线程数：无论来多少请求，同时干活的线程永远是 3 个 */
    private static final int WORKER_COUNT = 3;

    /** 请求队列容量：最多暂存 10 个等待处理的请求（有界队列，防止内存被无限塞爆） */
    private static final int QUEUE_CAPACITY = 10;

    /** 请求队列 + 工作者线程池：ThreadPoolExecutor 的核心是"线程池 + 任务队列"二合一 */
    private final ThreadPoolExecutor pool;

    /** 线程编号发生器：给每个工作者线程起名字（Worker-1、Worker-2...），输出时一眼分清 */
    private final AtomicInteger workerNo = new AtomicInteger(1);

    /**
     * 创建通道：初始化固定 3 名工作者 + 容量 10 的请求队列
     */
    public Channel() {
        // ThreadFactory：自定义线程命名，比默认的 pool-1-thread-1 更直观
        ThreadFactory factory = new ThreadFactory() {
            /**
             * 匿名线程工厂实现：把线程池新建的线程命名为 Worker-N 并设为前台线程
             * 说明：该匿名类是 ThreadFactory 函数式接口的匿名实现，线程池每次需要新线程时调用它；
             * 起名字是为了演示输出时一眼分清"哪个 Worker 在干活"。
             *
             * @param r 新线程要执行的任务
             * @return 命名并配置好的新线程
             */
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Worker-" + workerNo.getAndIncrement());
                t.setDaemon(false); // 前台线程：演示结束前要显式 shutdown，保证任务跑完
                return t;
            }
        };
        // 核心线程数=最大线程数=3 → 固定 3 名工作者（这正是 Worker Thread 模式的"固定"所在）
        this.pool = new ThreadPoolExecutor(WORKER_COUNT, WORKER_COUNT,
                0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(QUEUE_CAPACITY), factory);
    }

    /**
     * 把请求投入队列，等待工作者线程处理（客户端/生产者只调用这一个方法）
     * 说明：execute 是非阻塞投递——请求被放入队列后立即返回，由工作者线程异步取出执行，
     * 这就是"请求队列"存在的意义：生产者不用等任务做完就能继续干别的。
     *
     * @param request 待处理的请求（Runnable 任务对象）
     */
    public void takeRequest(Request request) {
        System.out.println("  客户端投递 请求#" + request.getTaskId()
                + "，当前排队中请求数：" + pool.getQueue().size());
        pool.execute(request);
        // 打印投递后队列状态：如果工作者都在忙，队列会逐渐积压，直观展示"排队"
        System.out.println("  投递完成，队列长度：" + pool.getQueue().size()
                + "，正在工作的线程数：" + pool.getActiveCount());
    }

    /**
     * 优雅关闭：不再接收新任务，等待队列中已提交的任务全部执行完后退出
     * 为什么重要：线程池里的线程是非守护线程，不 shutdown 程序将永远不结束；
     * shutdown 是"温和停机"——先把手上和排队的活干完再关门（对比 shutdownNow 是直接打断）。
     */
    public void shutdown() {
        pool.shutdown();
        try {
            // 最多等 10 秒，任务没跑完就打印提示（教学演示足够）
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("警告：工作者线程未在 10 秒内完成全部任务");
            } else {
                System.out.println("通道已关闭：全部请求处理完毕，工作者线程安全退出");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
