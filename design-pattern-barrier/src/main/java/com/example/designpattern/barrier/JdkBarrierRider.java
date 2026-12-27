package com.example.designpattern.barrier;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

/**
 * 【屏障模式】(Barrier，并发模式)——JDK 屏障乘客（JdkBarrierRider）：CyclicBarrier 对照用参与者
 * 职责：与 TouristTask 同角色，但使用的是 JDK 现成的 CyclicBarrier，
 *      用来和手写 Barrier 对照——行为一致，证明手写版的语义与 JDK 版相同。
 * 角色：参与者（Participant）——JDK 屏障上的成员，仅作对照演示。
 * 类结构：实现 Runnable，持有 CyclicBarrier、乘客名与赶路耗时；run() 参加一轮集合。
 * 设计思路：JDK 的 CyclicBarrier 与本模块手写 Barrier 机制一致（计数 + 轮次 + 唤醒），
 *      还多支持"到齐回调"（barrier action）与"损坏检测"（BrokenBarrierException：
 *      有成员在等待中被中断/超时，屏障即判定损坏，其他成员立刻收到异常）。
 * 适用场景：教学对照：手写版与 JDK 版行为一致性的验证。
 * 通俗理解：同一个春游团，这次坐的是 JDK 旅行社的现成大巴（CyclicBarrier）——
 *      上车规则和手写版一模一样，人齐才发车。
 */
public class JdkBarrierRider implements Runnable {

    /** JDK 循环屏障：本乘客参加集合的地点 */
    private final CyclicBarrier barrier;

    /** 乘客名字：输出时识别是谁 */
    private final String riderName;

    /** 赶路耗时（毫秒）：故意各不相同，制造到达顺序 */
    private final long delayMillis;

    /**
     * 构造 JDK 屏障乘客
     *
     * @param barrier     JDK 循环屏障
     * @param riderName   乘客名字
     * @param delayMillis 赶路耗时（毫秒）
     */
    public JdkBarrierRider(CyclicBarrier barrier, String riderName, long delayMillis) {
        this.barrier = barrier;
        this.riderName = riderName;
        this.delayMillis = delayMillis;
    }

    /**
     * 线程执行体：赶路 → 到达集合点 await → 人齐后发车出发
     */
    @Override
    public void run() {
        try {
            Thread.sleep(delayMillis); // 模拟赶路：有人快有人慢
            System.out.println("    [JDK屏障] " + riderName + " 到达集合点");
            barrier.await(); // JDK 的 await：没齐就阻塞，齐了全体放行
            System.out.println("    [JDK屏障] " + riderName + " 上车出发");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        } catch (BrokenBarrierException e) {
            System.out.println("    [JDK屏障] " + riderName + " 发现屏障损坏（有同伴没来）");
        }
    }
}
