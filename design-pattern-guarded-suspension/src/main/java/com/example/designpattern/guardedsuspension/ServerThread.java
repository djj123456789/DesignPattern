package com.example.designpattern.guardedsuspension;

/**
 * 【保护性暂挂模式】(Guarded Suspension，并发模式)——取数据线程（ServerThread）：消费者
 * 职责：不断从请求队列取出请求并处理；队列空时自动暂挂，直到有新数据被唤醒；
 *      收到终止哨兵（poison pill）后退出循环，线程正常结束。
 * 角色：消费者/处理者（Server）——模式中的"取数据"一方，只管取，不管队列如何等待。
 * 类结构：实现 Runnable，run() 循环调用 requestQueue.takeRequest()，对普通请求模拟
 *        400ms 的处理耗时，对终止哨兵（编号为负）break 退出。
 * 设计思路：消费者不关心数据什么时候来——来了就干、没来就等，等待期间不占 CPU；
 *         线程间的"接力"完全靠 RequestQueue 的 wait/notify 机制协调。
 * 适用场景：后台处理线程、消息消费方、任务执行者等一切"来了数据才干活"的线程。
 * 通俗理解：后厨的厨师——台面上没单子就坐在一边歇着（暂挂），前台一喊"有单了"（notify）
 *         立刻起身做菜；看到"下班通知"（哨兵）就收拾下班。
 */
public class ServerThread implements Runnable {

    /** 处理一条请求的模拟耗时（毫秒）：刻意放慢，衬托"等待"的节奏感 */
    private static final long PROCESS_MILLIS = 400L;

    /** 所属的请求队列：数据全部从这里取 */
    private final RequestQueue requestQueue;

    /**
     * 构造取数据线程
     *
     * @param requestQueue 目标请求队列
     */
    public ServerThread(RequestQueue requestQueue) {
        this.requestQueue = requestQueue;
    }

    /**
     * 线程执行体：循环取数据 → 处理；收到终止哨兵后退出
     */
    @Override
    public void run() {
        try {
            while (true) {
                Request request = requestQueue.takeRequest(); // 队列空时会在此暂挂等待
                // 终止哨兵（poison pill）：编号为负的请求，表示"没有新数据了"，退出循环
                if (request.getId() < 0) {
                    System.out.println(Thread.currentThread().getName() + " 收到终止哨兵，收工下班");
                    break;
                }
                System.out.println(Thread.currentThread().getName() + " 开始处理 " + request);
                Thread.sleep(PROCESS_MILLIS); // 模拟处理耗时：让生产者有机会把队列填满
                System.out.println(Thread.currentThread().getName() + " 处理完成 " + request);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
