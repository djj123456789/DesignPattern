package com.example.designpattern.proactor;

/**
 * 【前摄器模式】(Proactor，并发模式)——异步操作：被投递后立刻返回、在后台线程慢慢执行的操作
 * 意图：把耗时操作（模拟磁盘/网络 IO）包装成"一投递就返回"的异步操作；
 *      操作在后台线程执行，完成后要么直接回调处理器（变体一裸异步），
 *      要么向前摄器投递完成事件（变体二前摄器托管）。
 * 角色：异步操作（AsyncOperation）——前摄器模式中的发起对象（被发起方创建并投递的任务本身）。
 * 类结构：持有操作名 name、输入数据 input、模拟耗时 costMillis、完成处理器 handler；
 *         execute() 开线程执行并完成后直接回调 handler（变体一）；
 *         execute(Proactor) 开线程执行并完成后投递完成事件给前摄器（变体二）；
 *         两者都立即返回 Thread 引用（教学演示用，便于演示 join 等待）。
 * 设计思路：execute() 只做"开一条新线程"这件轻活，因此调用方立刻拿到返回继续干别的；
 *         真正的处理在线程里 sleep 模拟耗时后完成。结果格式化为一条描述字符串，
 *         便于处理器打印演示。操作完成后自己并不处理结果，只负责"把结果交出去"——
 *         交给谁由变体决定（直接回调 / 投递事件），这是前摄器"完成事件驱动"的关键衔接点。
 * 适用场景：文件读写、网络请求、数据库查询等耗时操作的异步化包装。
 * 通俗理解：本类就是"一个快递包裹"——寄件人（发起方）把包裹交给快递员（execute 投递）
 *         转身就忙别的；包裹在路上走（后台线程跑耗时操作），到了目的地后
 *         快递柜系统（前摄器）发取件通知，取件人（完成处理器）按通知取件。
 */
public class AsyncOperation {

    /** 操作名（演示输出用，便于区分是哪个操作完成了） */
    private final String name;

    /** 输入数据（被"处理"的原材料） */
    private final String input;

    /** 模拟耗时（毫秒）：sleep 这么久，模拟磁盘/网络等耗时操作 */
    private final long costMillis;

    /** 完成处理器：操作完成后要通知的人 */
    private final CompletionHandler handler;

    /**
     * 构造异步操作
     * @param name       操作名
     * @param input      输入数据
     * @param costMillis 模拟耗时（毫秒）
     * @param handler    完成处理器（完成后回调它）
     */
    public AsyncOperation(String name, String input, long costMillis, CompletionHandler handler) {
        this.name = name;
        this.input = input;
        this.costMillis = costMillis;
        this.handler = handler;
    }

    /**
     * 变体一：裸异步执行——内部开线程执行，完成后由操作线程直接回调处理器（不经过前摄器）
     * @return 承载本次操作的后台线程（教学演示用，便于调用方 join 等待）
     */
    public Thread execute() {
        // 变体一：不经过前摄器，完成后直接回调 handler
        return startWorker(null);
    }

    /**
     * 变体二：前摄器托管执行——内部开线程执行，完成后向前摄器投递完成事件（由前摄器统一回调处理器）
     * @param proactor 托管完成事件的前摄器
     * @return 承载本次操作的后台线程
     */
    public Thread execute(Proactor proactor) {
        // 变体二：完成后把完成事件投递给前摄器，由前摄器统一分派回调
        return startWorker(proactor);
    }

    /**
     * 启动后台线程执行本操作（立即返回，不阻塞调用方）
     * @param proactor 前摄器引用；为 null 表示变体一（直接回调），非 null 表示变体二（投递完成事件）
     * @return 后台线程
     */
    private Thread startWorker(final Proactor proactor) {
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // 模拟耗时操作（如读盘/网络请求）：睡 costMillis 毫秒
                    Thread.sleep(costMillis);
                } catch (InterruptedException e) {
                    // 被打断则恢复中断标记并收工（操作未完成，不产生完成事件）
                    Thread.currentThread().interrupt();
                    return;
                }
                // 操作完成：产出结果（把输入转大写，模拟"处理数据"）
                Object result = "任务[" + name + "]完成：把 \"" + input + "\" 处理为 \""
                        + input.toUpperCase() + "\"（模拟耗时 " + costMillis + " 毫秒的 IO 操作）";
                if (proactor == null) {
                    // 变体一：裸异步——操作线程自己直接回调处理器（发起方得自己盯结果）
                    handler.onCompleted(result);
                } else {
                    // 变体二：前摄器托管——把完成事件投进前摄器的完成队列，
                    // 由前摄器统一取出并回调处理器（系统通知，发起方不用盯）
                    proactor.postCompletion(new CompletionEvent(name, result, handler));
                }
            }
        }, "异步操作-" + name);
        // 启动后台线程并立即返回：调用方拿到线程引用时，操作已在后台跑起来了
        worker.start();
        return worker;
    }

    /**
     * 查询操作名
     * @return 操作名
     */
    public String getName() {
        return name;
    }
}
