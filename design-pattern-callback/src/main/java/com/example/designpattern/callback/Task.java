package com.example.designpattern.callback;

/**
 * 【回调模式】（Callback，行为型）——任务执行器：在后台线程执行任务，完成后回调通知
 * <p>
 * 意图：把"任务完成后要做什么"作为参数传给任务执行方，执行方完成后反过来调用它。
 * 角色：执行方（Executor），回调模式三大角色之一——持有任务逻辑并负责触发回调。
 * 类结构：封装任务名、模拟耗时与是否模拟失败标记；核心方法 execute(callback)
 *         接收回调接口并启动新线程执行任务：任务成功则调用 callback.onSuccess(result)，
 *         抛出异常则调用 callback.onFailure(e)；无论成败，回调必被调用一次。
 * 设计思路：执行方与回调解耦——执行方不认识任何具体回调实现，只面向
 *         Callback 接口编程，今天通知 A、明天通知 B 都不用改一行执行代码；
 *         异步执行让调用方提交任务后即可返回，不被慢任务拖住（阻塞）。
 * 适用场景：文件下载、报表生成、耗时计算等异步任务；消息队列消费后的事件通知等。
 * <p>
 * 【通俗理解】本类就是后厨：顾客下单后，后厨自己开火做菜（新线程执行），
 * 做完按小票上的电话打给顾客（调用回调）。后厨不关心电话那头是谁——
 * 可以是本人、可以是代收的朋友（换成任何回调实现都行），只保证"做完必打"。
 * 顾客点完单（execute 返回）就可以去逛街，菜好了自然会接到电话。
 */
public class Task {

    /** 任务名称 */
    private final String name;

    /** 模拟任务耗时（毫秒） */
    private final long costMillis;

    /** 是否模拟执行失败：true 表示任务注定抛异常，用于演示失败回调 */
    private final boolean willFail;

    /**
     * 构造一个正常执行的任务
     * @param name       任务名称（用于结果中标识）
     * @param costMillis 模拟执行耗时（毫秒），用它代替真实任务的工作量
     */
    public Task(String name, long costMillis) {
        this(name, costMillis, false);
    }

    /**
     * 构造一个任务（可指定是否模拟失败）
     * @param name       任务名称（用于结果中标识）
     * @param costMillis 模拟执行耗时（毫秒）
     * @param willFail   是否模拟执行失败（true 则任务执行到一半抛异常）
     */
    public Task(String name, long costMillis, boolean willFail) {
        this.name = name;
        this.costMillis = costMillis;
        this.willFail = willFail;
    }

    /**
     * 异步执行任务：另起线程执行，执行完毕（成功或失败）后回调通知
     * @param callback 回调接口，任务成功调 onSuccess、失败调 onFailure
     */
    public void execute(final Callback<TaskResult> callback) {
        // 启动一个新线程：execute 立即返回，调用方不被任务耗时阻塞（阻塞：线程停住等待）
        new Thread(new Runnable() {
            @Override
            public void run() {
                long start = System.currentTimeMillis();
                try {
                    // 模拟耗时任务（如下载文件、生成报表）
                    Thread.sleep(costMillis);
                    // 模拟"执行到一半出问题"：抛异常用于演示失败回调路径
                    if (willFail) {
                        throw new RuntimeException(name + " 执行失败（模拟网络中断）");
                    }
                    // 成功：把结果打包，回打电话通知调用方——回调模式的"灵魂一跳"
                    callback.onSuccess(new TaskResult(name, name + " 的处理结果", System.currentTimeMillis() - start));
                } catch (Exception e) {
                    // 失败：同样通过回调把异常交给调用方处理，而不是抛给无人接听的地方
                    callback.onFailure(e);
                }
            }
        }).start();
    }
}
