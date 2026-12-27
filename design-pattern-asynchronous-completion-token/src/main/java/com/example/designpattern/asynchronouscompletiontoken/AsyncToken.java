package com.example.designpattern.asynchronouscompletiontoken;

/**
 * 【异步完成令牌模式】(Asynchronous Completion Token，并发类)——异步完成令牌：请求的"取衣牌"，关联操作、回调与完成状态
 * 意图：发起异步操作时立刻拿到一块令牌，之后无论是系统来回调你，还是你自己凭牌查询，
 *      都靠这块令牌把"当初的请求"和"迟到的结果"对上号——调用方不用自己保存一摊子状态。
 * 角色：令牌（Token）——模式的核心角色：一块小而全的凭据，记住"操作叫什么、
 *      完成了要通知谁、结果放哪"，随请求而生、伴结果而用。
 * 类结构：持有 operationName（操作名）、handler（完成回调，可为 null 表示查询式令牌）、
 *         completed（完成标志）、result（完成结果）；notifyCompleted() 由后台线程在操作
 *         完成时调用：置完成标志→触发回调→唤醒等待者；awaitResult() 供查询式使用，
 *         未完成就 wait 睡觉、完成才返回结果；被 AsyncOperationManager 创建，
 *         被 AsynchronousCompletionTokenDemo 演示。
 * 设计思路：异步世界最大的麻烦是"结果回来时，我早忘了当初要了什么"——令牌把所有
 *         上下文（操作名、回调、结果槽）打包成一个对象跟着请求走。同步机制只集中
 *         在 notifyCompleted/awaitResult 两个小方法上（synchronized + wait/notifyAll），
 *         保证"完成"与"取结果"两个动作互斥且可见。回调式令牌=推（系统主动叫你），
 *         查询式令牌=拉（你自己来问）——两种用法共用一块令牌。
 * 适用场景（真实框架对照）：Windows 的 IOCP——每次投递异步 IO 都带一个 OVERLAPPED 结构
 *         充当令牌，完成通知里原样带回，凭它找到对应请求；Netty 的 ChannelPromise——
 *         写操作返回 Promise（承诺凭证），写完成或失败时凭 Promise 通知监听器。
 * 通俗理解：干洗店取衣牌——送洗时拿块牌子就走（submit 返回令牌），衣服洗好
 *         （异步操作完成）后：要么店员按你留的电话通知你（回调式），要么你自己
 *         凭牌子来柜台问"好了没"（查询式）；没有牌子，几百件衣服里谁也认不出你的那件。
 */
public class AsyncToken {

    /** 操作名：令牌记住"当初发起的是什么操作" */
    private final String operationName;

    /** 完成回调：操作完成时通知谁；为 null 表示"查询式令牌"（调用方自己来取） */
    private final CompletionHandler handler;

    /** 完成标志：true=操作已完成（共享可变状态，所有读写都在 synchronized 方法里） */
    private boolean completed;

    /** 完成结果：操作完成后塞进来的产出，凭令牌可取 */
    private Object result;

    /**
     * 创建令牌：绑定操作名与完成回调（handler 可传 null，表示只存结果、等调用方来查）
     *
     * @param operationName 操作名（标识"当初发起的是什么操作"）
     * @param handler       完成回调（可为 null：查询式令牌）
     */
    public AsyncToken(String operationName, CompletionHandler handler) {
        this.operationName = operationName;
        this.handler = handler;
        this.completed = false;
    }

    /**
     * 完成通知（由后台工作线程在操作真正完成后调用）：置完成标志、触发回调、唤醒所有等待取结果的人
     * 为什么整个方法 synchronized：completed/result 是共享可变状态，"置标志+存结果+唤醒"
     *         必须一气呵成——不能让等待者刚被唤醒却还看不到结果；notifyAll 广播唤醒，
     *         让所有凭牌查询的等待者都醒过来重新检查完成标志。
     *
     * @param result 操作产出（完成后塞进令牌的结果槽）
     */
    public synchronized void notifyCompleted(Object result) {
        if (completed) {
            return;     // 幂等保护：只允许完成一次，重复通知直接忽略（防止双重回调）
        }
        this.completed = true;
        this.result = result;
        if (handler != null) {
            // 回调式令牌：令牌亲自通知完成回调（推模式：系统主动叫你；回调在后台线程里执行）
            handler.onCompleted(this, result);
        }
        notifyAll();    // 叫醒所有在 awaitResult 里睡觉的查询者（拉模式：等你来拿）
    }

    /**
     * 阻塞等待结果（查询式令牌专用）：未完成就一直 wait 睡觉，完成后醒来返回结果
     * 为什么用 while 循环重查：被唤醒不代表条件一定满足（可能被别的等待者抢先或虚假唤醒），
     *         醒来后必须重新检查 completed 标志，不满足继续睡。
     *
     * @return 操作完成后的结果
     * @throws InterruptedException 等待中被中断
     */
    public synchronized Object awaitResult() throws InterruptedException {
        while (!completed) {
            wait();     // 没完成就睡（wait：释放锁睡觉，等 notifyAll 叫醒，不烧 CPU）
        }
        return result;
    }

    /**
     * 查询是否已完成（非阻塞，供查询式令牌轮询使用）
     *
     * @return true=已完成，false=还在路上
     */
    public synchronized boolean isCompleted() {
        return completed;
    }

    /**
     * 获取操作名
     *
     * @return 操作名
     */
    public String getOperationName() {
        return operationName;
    }

    /**
     * 获取完成结果（仅完成之后有意义）
     *
     * @return 完成结果（未完成时为 null）
     */
    public synchronized Object getResult() {
        return result;
    }
}
