package com.example.designpattern.activeobject;

/**
 * 【主动对象模式】(Active Object，并发模式)——任务（Task）：被排队的方法调用
 * 职责：把一次"方法调用"封装成一个对象（任务名 + 入参 + 要执行的代码 + 结果槽），
 *      由调用线程投递、由调度线程执行。
 * 角色：消息/命令对象（MethodRequest）——模式的核心发明：调用不再是"直接调方法"，
 *      而是"造一个消息对象扔进队列"。
 * 类结构：实现 Runnable（run 即执行体），字段有任务编号、任务名、模拟耗时、入参；
 *      执行结果写入私有字段并配合 wait/notify 提供 getResult()——这就是
 *      "未来结果"（Future，白话：现在拿不到、将来能拿到的结果凭据）。
 * 设计思路：把"做什么"（run 里的代码）与"谁来做"（调度线程）、"何时做"（排队顺序）
 *      三者解耦。getResult() 用 wait/notify 实现"结果还没好就等着"
 *      （与保护性暂挂模式同一套手法，可对照学习）。
 * 适用场景：所有"调用后不必马上要结果"的请求，如日志写盘、发邮件、订单落库、UI 线程提交任务。
 * 通俗理解：餐厅的纸质点菜单——顾客（调用线程）在单子上写清"要什么菜"（任务），
 *      把单子放进取餐台（队列）就回座位了；后厨（调度线程）按单子顺序做菜；
 *      顾客回座位时菜还没好，就拿着"小票"（Future）等叫号，叫到了再去取（拿结果）。
 */
public class Task implements Runnable {

    /** 任务编号：按提交顺序递增，输出时一眼看清排队先后；负数表示停机哨兵 */
    private final int taskId;

    /** 任务名：描述这个调用要干什么，如"计算平方" */
    private final String name;

    /** 模拟执行耗时（毫秒）：不同的任务耗时不同，展示异步调度的交错效果 */
    private final long costMillis;

    /** 任务入参：调用方传进来的数据（如要计算平方的数） */
    private final int argument;

    /** 执行结果：由调度线程执行 run 后写入，调用方通过 getResult() 读取 */
    private String result;

    /** 结果是否已就绪：false 时调用 getResult() 的线程要等待 */
    private boolean ready;

    /**
     * 构造任务（消息对象）：记录"这次调用要做什么"
     *
     * @param taskId     任务编号（负数表示停机哨兵）
     * @param name       任务名
     * @param costMillis 模拟执行耗时（毫秒）
     * @param argument   任务入参
     */
    public Task(int taskId, String name, long costMillis, int argument) {
        this.taskId = taskId;
        this.name = name;
        this.costMillis = costMillis;
        this.argument = argument;
    }

    /**
     * 执行任务（由调度线程调用）：模拟耗时计算，写入结果，然后唤醒所有等待结果的线程
     */
    @Override
    public synchronized void run() {
        try {
            Thread.sleep(costMillis); // 模拟真实任务耗时（如计算、写库）
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // 组装结果字符串：任务名 + 入参的平方（演示"确实执行了计算"）
        result = name + " 的结果：" + argument + " 的平方 = " + (argument * argument);
        ready = true;
        notifyAll(); // 结果就绪，唤醒等待 getResult() 的调用线程
    }

    /**
     * 获取执行结果（供调用线程调用）：结果未就绪时阻塞等待（等待-通知，同保护性暂挂）
     *
     * @return 任务执行结果字符串
     * @throws InterruptedException 等待结果时被中断
     */
    public synchronized String getResult() throws InterruptedException {
        while (!ready) { // while 循环：被唤醒后重新确认结果确实就绪（防虚假唤醒）
            wait();
        }
        return result;
    }

    /**
     * 取任务编号
     *
     * @return 任务编号
     */
    public int getTaskId() {
        return taskId;
    }

    /**
     * 取任务名
     *
     * @return 任务名
     */
    public String getName() {
        return name;
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"任务#3(计算平方,入参=5)"的字符串
     */
    @Override
    public String toString() {
        return "任务#" + taskId + "(" + name + ",入参=" + argument + ")";
    }
}
