package com.example.designpattern.asynchronouscompletiontoken;

import java.util.ArrayList;
import java.util.List;

/**
 * 【异步完成令牌模式】(Asynchronous Completion Token，并发类)——异步操作管理器：发牌、开活、完工后凭牌通知
 * 意图：把"发起异步操作"的全套流程收拢成一个 submit——创建令牌、启动后台线程执行操作、
 *      操作完成后凭令牌触发回调；调用方只提交一次、拿一块牌，其余全不用管。
 * 角色：管理器（Manager）——令牌的发放方与后台工作的启动方（干洗店前台）。
 * 类结构：持有一个 List&lt;Thread&gt; 记录所有在跑的后台线程；submit(operationName, costMillis, handler)
 *         三步走：new AsyncToken 发牌 → new Thread 执行操作（模拟耗时 sleep 后产出结果）→
 *         线程收尾时 token.notifyCompleted(result) 凭牌通知；awaitAll() 把所有后台线程
 *         join 收工（保证演示干净退出）；被 AsynchronousCompletionTokenDemo 调用。
 * 设计思路：令牌模式的另一半价值在"收尾对账"——发起时发牌、完成时凭牌，两端都由管理器
 *         包办，调用方手里永远只多一块令牌、不多一个锁。sleep 模拟真实异步操作（磁盘 IO、
 *         网络请求等耗时动作），不同操作耗时不同，完成顺序自然与提交顺序无关。
 * 适用场景（真实框架对照）：线程池/异步框架的入口——ExecutorService.submit 返回 Future 凭证、
 *         Netty 的 Channel.write 返回 ChannelFuture/ChannelPromise、IOCP 投递异步读写时
 *         绑定 OVERLAPPED——都是"发起即发牌"的同一姿势。
 * 通俗理解：干洗店前台——顾客送洗（submit），前台撕一张取衣牌（令牌）给顾客，
 *         把衣服送进后场（后台线程）；洗好了后场按牌子上留的电话通知（notifyCompleted 回调）。
 *         本类就是那个前台：发牌、送洗、凭牌通知，一条龙。
 */
public class AsyncOperationManager {

    /** 后台工作线程登记表：记录所有在跑的异步操作线程，供 awaitAll 统一收工 */
    private final List<Thread> workers = new ArrayList<Thread>();

    /**
     * 提交一个异步操作：发令牌 → 启动后台线程干活 → 完工后凭令牌通知（回调或唤醒查询者）
     *
     * @param operationName 操作名（令牌上刻的名字，如"洗西装"）
     * @param costMillis    模拟操作耗时（毫秒，演示里用 sleep 假装在干重活）
     * @param handler       完成回调（可为 null：只发牌不通知，等调用方凭牌来查）
     * @return 本次操作的令牌（"取衣牌"，凭它回调或取结果）
     */
    public AsyncToken submit(final String operationName, final long costMillis,
                             final CompletionHandler handler) {
        // 1. 发牌：创建令牌，把"操作名 + 回调 + 结果槽"打包成一个对象跟着请求走
        final AsyncToken token = new AsyncToken(operationName, handler);
        // 2. 开活：启动后台线程执行操作——submit 立即返回，主线程完全不被阻塞
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(costMillis);   // 模拟异步操作在后台干重活（真实场景是磁盘 IO/网络请求）
                    String result = "结果(" + operationName + " 完成，耗时 " + costMillis + " 毫秒)";
                    // 3. 凭牌通知：操作完成，令牌把结果塞进结果槽，再按约定通知（回调/唤醒查询者）
                    token.notifyCompleted(result);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // 被中断则恢复中断标志，让线程体面收工
                }
            }
        }, "后台操作-" + operationName);
        workers.add(worker);
        worker.start();
        return token;   // 调用方只拿到一块牌，线程、锁、状态全部留在管理器内部
    }

    /**
     * 等待所有后台操作收工（join 所有工作线程），保证演示结束时所有线程干净退出
     *
     * @throws InterruptedException 主线程 join 等待时被中断
     */
    public void awaitAll() throws InterruptedException {
        for (Thread worker : workers) {
            worker.join();  // join：主线程等待该后台线程彻底结束
        }
    }
}
