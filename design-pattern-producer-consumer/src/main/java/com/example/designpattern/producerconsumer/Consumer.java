package com.example.designpattern.producerconsumer;

/**
 * 【生产者消费者模式】(Producer-Consumer，并发模式)——消费者（Consumer）：消化产品的一方
 * 职责：不断从管道取出产品并"消费"（模拟 300ms 处理耗时）；管道空时自动阻塞；
 *      收到终止哨兵后退出循环，线程正常结束。
 * 角色：消费者（Consumer）——只管"吃"，吃完了继续等下一件，与生产者零耦合。
 * 类结构：实现 Runnable，持有管道引用；run() 无限循环 take()，
 *         对普通产品模拟消费耗时，对哨兵 break 退出。
 * 设计思路：消费者不知道产品是谁生产的、还有没有下一件——它只对"哨兵"这一个约定负责。
 *         消费比生产慢（300ms &gt; 150ms），队列会经常被"吃空"，消费者频繁进入阻塞等待，
 *         这正是阻塞队列"空了取不出来就等"的现场。
 * 适用场景：消息消费方、订单处理线程、日志落盘线程等。
 * 通俗理解：自助餐厅的食客——从取餐台拿一道菜慢慢吃；台子空了就坐回去等新菜；
 *         看到厨师挂出"收工"牌子（哨兵）就结账走人。
 */
public class Consumer implements Runnable {

    /** 消费一件产品的耗时（毫秒）：模拟吃一道菜要花的时间，比生产慢，制造"吃空"场面 */
    private static final long CONSUME_MILLIS = 300L;

    /** 消费管道：产品全部从这里取 */
    private final PCQueue queue;

    /**
     * 构造消费者
     *
     * @param queue 目标管道
     */
    public Consumer(PCQueue queue) {
        this.queue = queue;
    }

    /**
     * 线程执行体：循环取货、消费；收到终止哨兵后退出
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            while (true) {
                Product product = queue.take(); // 空则自动阻塞，不需要自己写等待代码
                if (product.isPoisonPill()) { // 终止哨兵：生产结束，消费者下班
                    System.out.println(name + " 收到终止哨兵，消费任务结束");
                    break;
                }
                System.out.println(name + " 开始消费 " + product);
                Thread.sleep(CONSUME_MILLIS); // 模拟消费耗时
                System.out.println(name + " 消费完成 " + product);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
