package com.example.designpattern.monostate;

/**
 * 【单态模式】(Monostate，创建型变体)——单态计数器：随便 new 多个实例，但它们共享同一份静态状态
 * 意图：允许多个实例存在，却让所有实例共享同一份状态——"多块公告板，贴的都是同一张纸"。
 *      与单例（Singleton）目标相同（全局只有一份状态），手段相反（单例限制实例数量，
 *      单态限制实例状态）。
 * 角色：单态（Monostate）——单态模式的核心角色：用静态字段承载"全局唯一状态"的类。
 * 类结构：持有静态字段 count（static：属于类本身、整个程序只有一份）；
 *         实例方法 increment()/getCount() 读写的是这个静态字段；构造器保持公开
 *         （客户端可以随便 new）；实现 Counter 接口；被客户端（MonostateDemo）在变体二里演示。
 * 设计思路：静态字段属于类而不是对象——无论 new 出多少个实例，它们读写的都是
 *         类上那一份字段，于是"多实例 + 一份状态"同时成立。对客户端完全透明
 *         （透明：调用方察觉不到内部机制）：客户端照常 new、照常调方法，
 *         以为各用各的，其实在共享。注意：共享的静态状态在多线程下需要自行同步
 *         （演示为单线程教学，不涉及并发）。
 * 适用场景：全局配置对象（各框架的全局配置类：实例随意建，读写同一份配置）、
 *         进程级开关/标志位的载体；JDK 的 java.util.TimeZone 默认时区就是
 *         "全局共享一份状态"的典型（setDefault 后所有调用看到同一个默认时区）。
 * 通俗理解：公司公告栏——多块公告板（多个实例）挂在不同楼层，但贴的都是
 *         同一张纸（同一份静态状态）：在三楼板上写个字（a.increment），
 *         五楼的板子立刻也能看到（b.getCount 也变了）。
 */
public class MonostateCounter implements Counter {

    /** 静态字段：属于类本身，整个程序只有一份——所有实例读写的都是它（单态的根基） */
    private static int count;

    /**
     * 计数加 1（改的是共享的静态字段——任何实例加 1，其他实例都能看到）
     */
    @Override
    public void increment() {
        // 静态字段无 this 可指——它不属于任何具体实例，而是属于 MonostateCounter 这个类
        count++;
    }

    /**
     * 读取计数值（读的是共享的静态字段——从哪个实例读，值都一样）
     * @return 全局共享的计数值
     */
    @Override
    public int getCount() {
        return count;
    }
}
