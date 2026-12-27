package com.example.designpattern.threadpermessage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【每消息一线程模式】(Thread Per Message，并发模式)——线程池版宿主（PoolHost）：受理消息交给固定店员池
 * 职责：与 Host 对外行为完全一致——handle() 受理消息后立即返回、绝不阻塞调用方；
 *      内部改用固定 2 条线程的线程池派单：店员线程被复用，避免每单都新开线程的开销。
 * 角色：宿主（Host）的变体实现——同样是"受理与处理解耦"的派单枢纽，换了一种派单机制（线程池）。
 * 类结构：持有一个 Helper 与一个 ExecutorService（固定 2 条线程）；handle(Request) 把消息包装成
 *      任务交给线程池后立即返回；shutdown() 温和停机并限时等待全部任务完成。
 * 设计思路：每消息一线程（Host）的痛点在大并发——1000 单就是 1000 条线程，创建/切换/内存开销巨大；
 *      线程池是它的生产级改良：店员（线程）固定几个、复用不新建，请求一多先在队列排队。
 *      两版对照着看：对外"立即返回"的承诺不变（这是模式的灵魂），变的只是背后派单机制。
 * 适用场景（对照真实框架）：Tomcat BIO（每连接一线程）撑不住后的升级路线——连接复用/线程池；
 *      JDK 的 ExecutorService 就是"每消息一任务、线程复用"的现成实现。
 * 通俗理解：饭馆请不起"来一单就新招一个临时工"，改为固定 2 名正式店员——
 *      老板照样秒接单（handle 立即返回），单子按顺序交给闲下来的店员做（线程复用），
 *      高峰期排队的单子放在传菜口（线程池队列），店员数量始终只有 2 个。
 */
public class PoolHost {

    /** 实际处理者：复用线程调用它干活（与 Host 共用同一份处理逻辑） */
    private final Helper helper = new Helper();

    /** 固定 2 名店员的线程池：线程复用、上限封顶（池满则任务排队） */
    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    /**
     * 受理一条消息：交给线程池立即返回（变体二：线程池复用版）
     *
     * @param request 要受理的消息
     */
    public void handle(Request request) {
        System.out.println("老板已受理 " + request + "，交线程池派单并立即返回");
        pool.execute(new Runnable() {
            @Override
            public void run() {
                helper.process(request); // 由池中某条复用线程处理：线程名固定为 pool-1-thread-1/2
            }
        }); // execute 与 new Thread 版一样"受理即返回"，调用方依旧不被阻塞
    }

    /**
     * 温和停机：不再受理新消息，等待池中已受理的消息全部处理完
     * 说明：shutdown() 即两阶段终止的第一阶段（请停），awaitTermination() 即第二阶段（确认退出）。
     */
    public void shutdown() {
        pool.shutdown(); // 温和停机：已提交的任务继续跑完
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                System.out.println("警告：店员线程未在 5 秒内处理完全部消息");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
