package com.example.designpattern.halfsynchalfasync;

/**
 * 【半同步半异步模式】(Half-Sync/Half-Async，并发模式)——任务（Task）：要在同步层办理的一笔业务
 * 职责：封装一笔待办理业务——编号、名称（办理什么）、耗时（要办多久），
 *       在排队区（阻塞队列）中传递：异步层受理它，同步层的柜台线程办理它。
 * 角色：任务（Task）——模式中的"号单"：异步层受理后投进排队区，同步层按号办理。
 * 类结构：三个 final 字段（编号、名称、耗时）与 getter，创建后不可变，多线程共享天然安全；
 *         用 id 为负数表示"下班通知单"（终止哨兵，poison pill，白话：下班通知），
 *         柜台线程收到后退出循环。
 * 设计思路：数据与执行分离——Task 只描述"办什么、办多久"，"谁来办、什么时候办"
 *         完全由同步层决定；耗时是演示特意加的字段，用它模拟"慢业务"，
 *         衬出异步层受理有多快。
 * 适用场景：银行叫号、订单处理、报表生成等"受理快、办理慢"的业务建模。
 * 通俗理解：银行的叫号单——上面印着业务类型（开户/取款）和大致耗时，
 *         顾客拿着单子去排队区等，窗口叫到号就按单子办理；本类就是这张叫号单。
 */
public class Task {

    /** 任务编号：递增，输出时一眼看清先后顺序；负数表示下班通知单 */
    private final int id;

    /** 任务名称：描述这笔业务办什么 */
    private final String name;

    /** 办理耗时（毫秒）：模拟这笔业务的办理时间 */
    private final long costMillis;

    /**
     * 构造一笔任务
     *
     * @param id         任务编号（负数表示下班通知单）
     * @param name       任务名称（如"开户"）
     * @param costMillis 办理耗时（毫秒）
     */
    public Task(int id, String name, long costMillis) {
        this.id = id;
        this.name = name;
        this.costMillis = costMillis;
    }

    /**
     * 取任务编号
     *
     * @return 任务编号
     */
    public int getId() {
        return id;
    }

    /**
     * 取任务名称
     *
     * @return 任务名称
     */
    public String getName() {
        return name;
    }

    /**
     * 取办理耗时
     *
     * @return 办理耗时（毫秒）
     */
    public long getCostMillis() {
        return costMillis;
    }

    /**
     * 是否为下班通知单（终止哨兵）：编号为负表示"打烊了，柜台办完手上和排队的单就下班"
     *
     * @return true 表示是下班通知单
     */
    public boolean isPoisonPill() {
        return id < 0;
    }

    /**
     * 构造一张下班通知单（静态工厂方法，语义比 new Task(-1,...) 更直白）
     *
     * @return 编号为负的下班通知单
     */
    public static Task poisonPill() {
        return new Task(-1, "下班通知单", 0L);
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"任务#1(开户,需耗时 700ms)"的字符串
     */
    @Override
    public String toString() {
        return "任务#" + id + "(" + name + ",需耗时 " + costMillis + "ms)";
    }
}
