package com.example.designpattern.futurepromise;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/**
 * 【承诺模式】(Future Promise，并发模式)——异步执行器（AsyncExecutor）：提交任务、马上开跑、立即发凭证
 * 职责：接收一个 Callable 任务，内部开一条执行线程去跑；自己一秒都不等，
 *      立刻把"取结果凭证"（Promise）交给调用方，调用方爱什么时候取就什么时候取。
 * 角色：异步执行器（AsyncExecutor）——相当于外卖平台：你下单它接单，接单后马上把取餐凭证给你，
 *      厨房（执行线程）出不出餐是它背后的事。
 * 类结构：execute(Callable) 里三步走——new 一个 Promise 凭证、开一条执行线程跑任务、
 *      任务结束（无论成败）回调凭证的 setResult/setException、方法立刻返回凭证；
 *      另提供 executeWithJdkFutureTask(Callable) 作为变体二：改用 JDK 现成的 FutureTask 实现同样效果。
 * 设计思路：调用方要的是"以后的结果"，不是"干活的线程"——所以 execute 的返回值是 Promise 而不是 Thread，
 *      调用方完全不用碰线程，拿凭证走人（关注点分离：白话——各管各的，谁也别操心谁）。
 *      执行线程里 try/catch 包住 task.call()：任务抛的异常绝不让它漏进线程（会白白丢掉），
 *      而是回填到凭证上，让取结果的人处理。
 * JDK 对照：ExecutorService.submit(Callable) 返回 Future、CompletableFuture.supplyAsync(...) 返回
 *      可挂回调的 CompletableFuture——三者思想一致：提交与取结果在时间上解耦。
 * 适用场景：任何"请求方不想被慢活卡住"的场景：下单后异步出票、报表异步生成、
 *      页面数据异步预加载（Spring 的 @Async 方法即由容器代做本类的事）。
 * 通俗理解：外卖平台接单台——你（调用方）点完单，接单员（AsyncExecutor）秒回你一张取餐凭证（Promise），
 *      然后把单子丢给后厨（执行线程）慢慢做；你拿凭证该干嘛干嘛，想吃饭了再来取。
 */
public class AsyncExecutor {

    /**
     * 提交任务并立即返回"结果凭证"（变体一：手写 Promise，wait/notify 实现）
     * 说明：方法在"开好线程"之后马上 return，不等待任务结束——
     * 这正是承诺模式与普通同步调用的分水岭：同步调用是"叫了菜就站着等"，这里是"拿了号就走"。
     *
     * @param task 要异步执行的 Callable 任务（有返回值、允许抛受检异常）
     * @param <T>  任务返回的结果类型
     * @return Promise 凭证：任务完成前 get() 会阻塞，完成后 get() 立即返回结果或抛异常
     */
    public <T> Promise<T> execute(final Callable<T> task) {
        final Promise<T> promise = new Promise<T>();
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    T value = task.call();      // 执行线程真正干活的时刻（可能很慢）
                    promise.setResult(value);   // 成功：把结果回填到凭证上，并叫醒等结果的线程
                } catch (Exception e) {
                    promise.setException(e);    // 失败：把异常回填到凭证上，异常跟着凭证走
                }
            }
        }, "执行线程");
        worker.start(); // 开跑：调用方完全不等
        return promise; // 立即返回凭证：方法耗时约等于 0，调用方拿到凭证走人
    }

    /**
     * 提交任务并立即返回 JDK 版凭证（变体二：JDK 现成的 FutureTask，实现思想相同）
     * 说明：同样的"开线程 + 立即返回"流程，凭证换成 JDK 内置的 FutureTask——
     * 对比两处返回类型会发现：Promise 的 get() 抛原始异常，FutureTask 的 get() 抛 ExecutionException 包装异常，
     * 但"先拿凭证、后取结果"的玩法一模一样。
     *
     * @param task 要异步执行的 Callable 任务
     * @param <T>  任务返回的结果类型
     * @return FutureTask 凭证：JDK 1.5 起的官方"取餐凭证"
     */
    public <T> FutureTask<T> executeWithJdkFutureTask(final Callable<T> task) {
        FutureTask<T> futureTask = new FutureTask<T>(task);
        Thread worker = new Thread(futureTask, "JDK执行线程");
        worker.start();
        return futureTask; // 同样立即返回：JDK 把"容器+等待通知"都封装好了，调用方零感知
    }
}
