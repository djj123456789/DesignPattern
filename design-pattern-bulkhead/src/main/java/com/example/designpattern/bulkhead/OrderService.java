package com.example.designpattern.bulkhead;

/**
 * 【舱壁隔离模式】(Bulkhead，并发模式)——订单任务（OrderService）：慢任务组的代表
 * 职责：模拟订单接口调用：每单固定耗时 800ms（下游数据库慢查询），
 *      是故意设置的"慢任务"，用来占满订单舱的线程。
 * 角色：慢业务任务（SlowTask）——制造局部压力的一方。
 * 类结构：实现 Runnable，持有订单编号与演示起始时间戳；run() 打印相对开始/结束时间
 *      并 sleep 800ms。
 * 设计思路：800ms 的慢时长 × 只给 2 个线程的小舱室 = 必然塞车——
 *      6 个订单任务会让订单舱长期满负荷，为演示"订单舱堵死、
 *      用户舱不受影响"创造条件；打印相对时间戳让"排队"一眼可见。
 * 适用场景：真实业务里最常见的慢接口：复杂报表查询、第三方支付回调、批量导出。
 * 通俗理解：订单柜台办一单要 8 分钟（慢），只开 2 个窗口（小线程池）——
 *      6 个订单客户一拥而上，窗口立刻排长队；但旁边的用户柜台不受影响。
 */
public class OrderService implements Runnable {

    /** 每单耗时（毫秒）：故意设慢，模拟下游数据库慢查询 */
    private static final long ORDER_MILLIS = 800L;

    /** 订单编号：输出时识别是第几单 */
    private final int orderId;

    /** 演示起始时间戳：打印相对时间，便于看排队 */
    private final long demoStart;

    /**
     * 构造订单任务
     *
     * @param orderId   订单编号
     * @param demoStart 演示起始时间戳（毫秒）
     */
    public OrderService(int orderId, long demoStart) {
        this.orderId = orderId;
        this.demoStart = demoStart;
    }

    /**
     * 线程执行体：打印相对开始时间 → 模拟 800ms 慢处理 → 打印相对完成时间
     */
    @Override
    public void run() {
        Thread.currentThread().setName("订单线程-" + orderId); // 改名便于识别输出
        System.out.println("    [订单舱] 订单#" + orderId + " 开始处理（距开始 "
                + (System.currentTimeMillis() - demoStart) + "ms，耗时 " + ORDER_MILLIS + "ms）");
        try {
            Thread.sleep(ORDER_MILLIS); // 模拟慢查询：把本舱线程占住 800ms
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        System.out.println("    [订单舱] 订单#" + orderId + " 处理完成（距开始 "
                + (System.currentTimeMillis() - demoStart) + "ms）");
    }
}
