package com.example.designpattern.leaderfollower;

/**
 * 【领导者跟随模式】(Leader/Followers，并发模式)——任务（Task）：交给轮值组长办理的业务
 * 职责：封装一件待办业务（编号 + 名称 + 预计耗时），由"领导者"线程领取并执行。
 * 角色：任务（Task）——被处理的业务单元。
 * 类结构：三个 final 字段与 getter，创建后不可变（白话：创建后内容不许改），
 *      多线程共享天然安全；toString 便于输出观察。
 * 设计思路：任务只描述"做什么、做多久"，不关心谁来做——
 *      谁被提拔为领导者，谁就领取它；这是任务与执行者解耦的体现，
 *      也让同一批任务既能交给轮值池、也能交给固定线程池做对比演示。
 * 适用场景：银行叫号小票、外卖订单、待处理请求等排队办理的业务。
 * 通俗理解：组长桌上的派工单——上面写着"几号业务、要办多久"，
 *      轮到谁当组长，谁就拿起下一张单子去办。
 */
public class Task {

    /** 任务编号：递增，输出时一眼看清先后顺序 */
    private final int id;

    /** 任务名称：描述业务内容 */
    private final String name;

    /** 预计耗时（毫秒）：执行时用 sleep 模拟办业务的时间 */
    private final long durationMillis;

    /**
     * 构造一件任务
     *
     * @param id             任务编号
     * @param name           任务名称
     * @param durationMillis 预计耗时（毫秒）
     */
    public Task(int id, String name, long durationMillis) {
        this.id = id;
        this.name = name;
        this.durationMillis = durationMillis;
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
     * 取预计耗时
     *
     * @return 预计耗时（毫秒）
     */
    public long getDurationMillis() {
        return durationMillis;
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"任务#1(业务1, 预计300ms)"的字符串
     */
    @Override
    public String toString() {
        return "任务#" + id + "(" + name + ", 预计" + durationMillis + "ms)";
    }
}
