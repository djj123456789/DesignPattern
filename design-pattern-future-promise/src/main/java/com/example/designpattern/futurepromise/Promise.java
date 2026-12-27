package com.example.designpattern.futurepromise;

/**
 * 【承诺模式】(Future Promise，并发模式)——承诺（Promise）：一张"结果凭证"
 * 职责：代表一个"将来才会有结果"的异步任务。执行线程算完后把结果/异常回填到凭证上，
 *      取结果的线程凭凭证 get()：没算完就阻塞等待，算完了立刻拿到结果（或异常）。
 * 角色：承诺/凭证（Promise）——模式的核心角色，同时承担"未来结果的容器"与
 *      "生产线程和消费线程之间的同步点（白话：两拨线程交接结果的地方）"两个职责。
 * 类结构：三个字段——result（任务结果）、exception（任务抛出的异常）、done（是否已完成）；
 *      回填方法 setResult(T)/setException(Exception) 由执行线程调用，取结果方法 get() 由调用方线程调用，
 *      isDone() 供调用方不阻塞地探询"好了没"；全部方法 synchronized，用 wait()/notifyAll() 完成"等待-通知"。
 * 设计思路：点外卖时"下单"与"取餐"在时间上是分开的——下单立刻拿到取餐凭证，先干别的，
 *      需要时再凭凭证取餐。Promise 就是这个凭证：setResult 相当于"出餐了，叫号"（notifyAll 唤醒等餐的人），
 *      get() 相当于"凭号取餐"（没叫到号就 wait 等着，叫到了立刻取走）。
 *      状态标志 done 用 while 循环检查而不是 if——线程被唤醒后要重新确认结果真的就绪（防止虚假唤醒/竞争）。
 * JDK 对照：JDK 1.5 起内置了同一思想的两个实现——FutureTask（提交任务立即返回 Future，
 *      用 get() 同步等结果）与 CompletableFuture（结果就绪时自动触发回调，即"异步回调"）。
 *      本类手写 wait/notify 版是为了让"结果容器 + 等待通知"这两个机制看得见、摸得着。
 * 适用场景：任何"调用方不想傻等、但早晚要拿结果"的异步计算：远程调用、慢查询、批量任务；
 *      Spring 的 @Async 返回 Future、JDK 的 ForkJoinTask 都是这个思想。
 * 通俗理解：外卖取餐凭证——下单（提交任务）马上拿到小票（Promise），先去开会、刷手机（干别的），
 *      饿了想吃饭时凭小票取餐（get()）；餐没好（未完成）就在取餐口等着（wait 阻塞），
 *      厨师出餐叫号（setResult + notifyAll）后立刻拿走。菜做砸了（异常）也能凭小票讨说法（get 抛异常）。
 */
public class Promise<T> {

    /** 任务的计算结果：只有任务成功完成才被回填（由执行线程写入） */
    private T result;

    /** 任务执行中抛出的异常：任务失败时被回填，取结果时原样抛出（由执行线程写入） */
    private Exception exception;

    /** 完成标志：任务无论成功还是失败，只要"尘埃落定"就置 true */
    private boolean done;

    /**
     * 探询任务是否已完成（成功/失败都算完成），由调用方线程调用。
     * 说明：isDone() 不阻塞——调用方可以"隔一会儿问一次"（轮询：反复询问检查），
     * 与 get() 的"一问就死等"形成两种取结果的姿势。
     *
     * @return true=结果已就绪（含失败），false=任务还在路上
     */
    public synchronized boolean isDone() {
        return done;
    }

    /**
     * 回填成功结果：由执行任务的线程在任务正常结束后调用
     * 说明：置好结果、翻转完成标志，然后 notifyAll() 叫醒所有等在 get() 上的线程——
     * 相当于厨师出餐后"叫号"，等餐的人听到号就醒来取餐。
     *
     * @param result 任务计算出的结果
     */
    public synchronized void setResult(T result) {
        if (done) {
            return; // 凭证只能回填一次：已经完成（比如异常先到）就不能再覆盖
        }
        this.result = result;
        this.done = true;
        notifyAll(); // 唤醒所有正在 get() 里 wait 的线程：结果到了，可以取餐了
    }

    /**
     * 回填失败异常：由执行任务的线程在任务抛异常时调用
     * 说明：异常也通过凭证"转交"——执行线程把异常放进凭证并叫号，
     * 取结果的线程再凭凭证把异常拿到自己手上处理，异常跟着任务走，不留在执行线程里。
     *
     * @param exception 任务执行中抛出的异常
     */
    public synchronized void setException(Exception exception) {
        if (done) {
            return; // 凭证只能回填一次
        }
        this.exception = exception;
        this.done = true;
        notifyAll();
    }

    /**
     * 取结果（阻塞版）：任务没完成就原地等待，完成后返回结果或抛出任务异常
     * 说明：这是 Promise 的"同步面"——调用方在这一刻把自己与任务对齐：
     * 任务早已完成时 get() 立刻返回（凭证在手，随到随取）；
     * 任务还没完成时 get() 进入 wait 阻塞（在取餐口等着），直到 setResult/setException 的 notifyAll 唤醒。
     *
     * @return 任务的计算结果（任务失败时不会返回，而是抛出异常）
     * @throws InterruptedException 等待期间当前线程被中断
     * @throws Exception             任务本身执行失败时抛出的原始异常
     */
    public synchronized T get() throws InterruptedException, Exception {
        // 守护条件必须用 while 循环检查：被唤醒后要重新确认结果真的就绪（防止虚假唤醒、防止竞争）
        while (!done) {
            wait(); // 释放锁并进入等待（阻塞）：把锁让出去，好让执行线程能进来 setResult/setException
        }
        if (exception != null) {
            throw exception; // 任务失败：把执行线程捕获的异常"转交"给取结果的线程
        }
        return result;
    }
}
