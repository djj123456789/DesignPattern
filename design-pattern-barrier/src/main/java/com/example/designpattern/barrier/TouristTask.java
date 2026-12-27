package com.example.designpattern.barrier;

/**
 * 【屏障模式】(Barrier，并发模式)——游客线程（TouristTask）：到集合点等人齐的游客
 * 职责：先"在路上走一段"（不同时长），到达集合点后 await 等人齐，
 *      人齐放行后打印"上车出发"——一轮集合完整过程。
 * 角色：参与者（Participant）——在屏障处互相等待的成员。
 * 类结构：实现 Runnable，持有屏障、游客名与路上耗时；run() 参加一轮集合。
 * 设计思路：给 5 名游客故意设置不同的"路上耗时"（100~900ms），
 *      保证到达顺序天然错开——先到的必须等慢的，把"先到先等"演出来；
 *      每名游客每轮只 await 一次，多轮演示由主线程重新发团实现，
 *      从而突出"同一个屏障可循环使用"。
 * 适用场景：并行计算分阶段对齐、多人游戏开局匹配、模拟集合发车。
 * 通俗理解：春游的游客——有人住得近先到，有人住得远后到；
 *      先到的在集合点聊天等，最后一人到了才一起上车。
 */
public class TouristTask implements Runnable {

    /** 屏障：本游客参加集合的地点 */
    private final Barrier barrier;

    /** 游客名字：输出时识别是谁 */
    private final String touristName;

    /** 路上耗时（毫秒）：故意各不相同，制造到达顺序 */
    private final long walkMillis;

    /**
     * 构造游客线程
     *
     * @param barrier     要参加的屏障
     * @param touristName 游客名字
     * @param walkMillis  路上耗时（毫秒）
     */
    public TouristTask(Barrier barrier, String touristName, long walkMillis) {
        this.barrier = barrier;
        this.touristName = touristName;
        this.walkMillis = walkMillis;
    }

    /**
     * 线程执行体：赶路 → 到达集合点 await 等人齐 → 人齐后上车出发
     */
    @Override
    public void run() {
        try {
            Thread.sleep(walkMillis); // 模拟赶路：有人快有人慢
            System.out.println("    [游客] " + touristName + " 到达集合点");
            barrier.await(); // 到集合点等同伴：没齐就睡觉，齐了才被放行
            System.out.println("    [游客] " + touristName + " 上车出发");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 被中断时恢复中断标记，让上层感知
        }
    }
}
