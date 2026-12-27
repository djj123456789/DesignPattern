package com.example.designpattern.timeout;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 【超时模式】（Timeout，架构类）——超时执行器：给任意任务套上“最多等 timeoutMs”的紧箍咒，超时即取消
 * 意图：任何跨服务调用都要设置超时，超时立即取消任务并抛异常（快速失败：尽早失败、绝不无限等待），
 *      防止调用线程无限等待、堆积成雪崩。
 * 角色：超时执行器（TimeoutExecutor）——调用方的“时间管家”，替调用方掐表并果断止损。
 * 类结构：内部持 ExecutorService 线程池（复用线程干活的地方）；
 *         execute(Callable, long) 提交任务后用 Future.get(timeout, TimeUnit)（带时限的等待）限时等待，
 *         超时则 future.cancel(true) 取消任务并抛 TimeoutException（超时异常）；shutdown() 关闭线程池；
 *         被演示客户端 TimeoutDemo 调用。
 * 设计思路：JDK 的 Future.get(timeout, unit) 是超时模式的现成地基——任务在别的线程跑，调用线程只“限时等待”；
 *         超时后必须主动 cancel(true)（取消任务并中断其线程），否则任务线程还在白白占资源，超时就失去了意义；
 *         超时时间要按服务能力设置（SLA：服务等级协议，承诺的服务响应时间上限）——设太短误杀正常任务，
 *         设太长起不到保护作用。
 * 适用场景：远程 HTTP 调用、数据库查询、MQ 发送等一切“可能很慢”的跨服务调用。
 * Spring 对照：Hystrix 的 execution.isolation.thread.timeoutInMilliseconds、Resilience4j 的 TimeLimiter、
 *             Spring 的 RestTemplate/WebClient 超时配置，底层都是本类这套 Future.get(timeout) 玩法；
 *             JDK 自身的 SocketTimeoutException（网络读写超时）也是同一思想的底层实现。
 * 通俗理解：餐厅催菜——菜（任务）交给后厨（线程池）做，顾客（调用线程）只肯等 10 分钟（超时时间）；
 *         到点还没上菜就拍桌走人（抛 TimeoutException）并通知后厨别做了（取消任务），绝不死等；
 *         反过来菜很快上齐（任务按时完成），顾客正常吃完买单（正常返回）。
 */
public class TimeoutExecutor {

    /** 工作线程池：任务被提交到这里面的线程执行，调用线程只负责“限时等待结果” */
    private final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * 带超时执行任务：任务最多允许跑 timeoutMs 毫秒，超时立即取消并抛超时异常
     * 流程：提交任务拿 Future（凭证：任务结果的“取餐小票”）→ 限时等待 timeoutMs → 等到了返回结果；
     *      等不到就取消任务、抛 TimeoutException。
     *
     * @param task      要执行的任务（Callable：有返回值的任务）
     * @param timeoutMs 超时时间（毫秒）：调用方最多等待这么久
     * @param <T>       任务返回类型
     * @return 任务在超时时间内完成时的返回结果
     * @throws TimeoutException 任务超过 timeoutMs 仍未完成：任务已被取消，调用方应快速失败（此异常包含在 Exception 中）
     * @throws Exception        任务执行过程中自身抛出的异常（原样转交调用方处理）
     */
    public <T> T execute(Callable<T> task, long timeoutMs) throws Exception {
        System.out.println("  [超时执行器] 提交任务，最多等待 " + timeoutMs + " ms（超时阈值）...");
        Future<T> future = executor.submit(task); // 提交任务：任务在池中线程执行，本方法不阻塞
        try {
            // 带时限的等待：任务按时完成则立刻返回结果；超过 timeoutMs 则抛 TimeoutException（超时异常）
            T result = future.get(timeoutMs, TimeUnit.MILLISECONDS);
            System.out.println("  [超时执行器] 任务在阈值内完成，正常返回结果");
            return result;
        } catch (TimeoutException e) {
            // 超时：立即取消任务（中断任务线程），避免它继续白占线程资源，然后向上抛异常让调用方快速失败
            boolean cancelled = future.cancel(true);
            System.out.println("  [超时执行器] 超时取消：等待超过 " + timeoutMs + " ms，已取消任务"
                    + "（cancel 结果：" + cancelled + "），抛 TimeoutException");
            throw e;
        }
    }

    /**
     * 关闭线程池（演示结束后调用，释放工作线程）
     */
    public void shutdown() {
        executor.shutdownNow(); // 立刻关闭：中断所有还在跑的任务线程
        System.out.println("  [超时执行器] 线程池已关闭");
    }
}
