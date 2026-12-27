package com.example.designpattern.bulkhead;

/**
 * 【舱壁隔离模式】(Bulkhead，并发模式)——用户任务（UserService）：快任务组的代表
 * 职责：模拟用户信息查询：每次固定耗时 100ms（普通缓存查询），
 *      是"快任务"，用来验证"订单舱被占满时用户舱依然快速响应"。
 * 角色：快业务任务（FastTask）——验证隔离效果的一方。
 * 类结构：实现 Runnable，持有用户编号与演示起始时间戳；run() 打印相对开始/结束时间
 *      并 sleep 100ms。
 * 设计思路：快任务是与慢任务形成对比的另一半——在舱壁隔离下它几乎立刻办完，
 *      在无隔离的公共池里却要排在慢任务后面 800ms 才能开工；
 *      同一批任务、两种环境、两种命运，隔离的价值一眼可见。
 * 适用场景：真实业务里的常规快接口：缓存查询、用户信息读取、轻量校验。
 * 通俗理解：用户柜台办一件事只要 1 分钟（快）——订单窗口排长队时，
 *      用户柜台这边随到随办，完全不受影响；这就是隔水舱的功劳。
 */
public class UserService implements Runnable {

    /** 每次查询耗时（毫秒）：轻量缓存查询，很快 */
    private static final long USER_MILLIS = 100L;

    /** 用户编号：输出时识别是第几个 */
    private final int userId;

    /** 演示起始时间戳：打印相对时间，便于看响应快慢 */
    private final long demoStart;

    /**
     * 构造用户任务
     *
     * @param userId    用户编号
     * @param demoStart 演示起始时间戳（毫秒）
     */
    public UserService(int userId, long demoStart) {
        this.userId = userId;
        this.demoStart = demoStart;
    }

    /**
     * 线程执行体：打印相对开始时间 → 模拟 100ms 快处理 → 打印相对完成时间
     */
    @Override
    public void run() {
        Thread.currentThread().setName("用户线程-" + userId); // 改名便于识别输出
        System.out.println("    [用户舱] 用户查询#" + userId + " 开始处理（距开始 "
                + (System.currentTimeMillis() - demoStart) + "ms，耗时 " + USER_MILLIS + "ms）");
        try {
            Thread.sleep(USER_MILLIS); // 模拟缓存查询：很快就办完
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
        System.out.println("    [用户舱] 用户查询#" + userId + " 处理完成（距开始 "
                + (System.currentTimeMillis() - demoStart) + "ms）");
    }
}
