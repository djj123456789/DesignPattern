package com.example.designpattern.monostate;

/**
 * 【单态模式】(Monostate，创建型变体)——对照基准：普通计数器，每个实例各有一份自己的状态
 * 意图：作为单态模式的对照基准——常规写法：状态存在实例字段里，
 *      每 new 一个对象就多一份独立状态，实例之间互不影响。
 * 角色：普通计数器（对照基准，不是模式角色）——教学上用来反衬单态"共享状态"的特殊之处。
 * 类结构：持有实例字段 count；实现 Counter 接口；被客户端（MonostateDemo）在变体一里演示。
 * 设计思路：实例字段（instance field）属于对象本身——每个 new 出来的对象各持一份，
 *          这是绝大多数类的最常见写法；单态模式正是把这一步"偷偷"换成了静态字段。
 * 适用场景：教学对照；真实系统中所有"各用各的"普通对象都是这种写法。
 * 通俗理解：普通计数器就是"人手一个小算盘"——你拨你的、我拨我的，谁都不影响谁。
 */
public class NormalCounter implements Counter {

    /** 实例字段：属于对象本身，每个实例各有一份（实例字段 = 每 new 一个对象就复制一份的字段） */
    private int count;

    /**
     * 计数加 1（只影响当前实例自己的计数）
     */
    @Override
    public void increment() {
        count++;
    }

    /**
     * 读取当前实例自己的计数值
     * @return 当前实例的计数
     */
    @Override
    public int getCount() {
        return count;
    }
}
