package com.example.designpattern.guardedsuspension;

/**
 * 【保护性暂挂模式】(Guarded Suspension，并发模式)——放数据线程（ClientThread）：生产者
 * 职责：不断向请求队列投放请求；队列满时自动暂挂，直到队列有空位被唤醒；
 *      投放完毕后送入一条"终止哨兵"（poison pill）请求，通知取数据线程下班。
 * 角色：生产者/请求者（Client）——模式中的"放数据"一方，只管放，不管队列如何等待。
 * 类结构：实现 Runnable，run() 循环调用 requestQueue.putRequest(...)；结束后投放
 *        一条编号为负的终止哨兵请求。
 * 设计思路：生产者不关心队列状态——满不满、谁在等，全由 RequestQueue 处理；
 *         生产者的节奏（每次投放间隔）刻意调快，制造"队列满 → 暂挂"的演示效果。
 * 适用场景：日志写入线程、任务提交方、消息发送方等一切"只管投递数据"的线程。
 * 通俗理解：给饭店送菜的供应商——到店把菜往台面一放就走；台面堆满了就拎着筐
 *         在门口等着（暂挂），后厨腾出位置再进去放。
 */
public class ClientThread implements Runnable {

    /** 所属的请求队列：数据全部投放到这里 */
    private final RequestQueue requestQueue;

    /** 本线程要投放的普通请求数（不含最后的终止哨兵） */
    private final int requestCount;

    /**
     * 构造放数据线程
     *
     * @param requestQueue 目标请求队列
     * @param requestCount 要投放的普通请求数
     */
    public ClientThread(RequestQueue requestQueue, int requestCount) {
        this.requestQueue = requestQueue;
        this.requestCount = requestCount;
    }

    /**
     * 线程执行体：连续投放 requestCount 条请求，最后投放终止哨兵
     */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= requestCount; i++) {
                // 投放速度很快（几乎无间隔），队列容量有限 → 很快会"满"，触发暂挂等待
                Request request = new Request(i, Thread.currentThread().getName() + " 的第 " + i + " 条数据");
                System.out.println(Thread.currentThread().getName() + " 准备投放 " + request);
                requestQueue.putRequest(request);
            }
            // 终止哨兵（poison pill，白话：一封"下班通知"）：取数据线程收到它就知道
            // 没有新数据了，可以安全退出循环
            System.out.println(Thread.currentThread().getName() + " 投放终止哨兵(poison pill)");
            requestQueue.putRequest(new Request(-1, "BYE"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
