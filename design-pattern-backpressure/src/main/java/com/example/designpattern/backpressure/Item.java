package com.example.designpattern.backpressure;

/**
 * 【背压模式】(Backpressure，响应式架构模式)——数据项：流水线上流转的工件
 * 职责：被生产、被传送、被消费的数据载体，编号用于演示中追踪每件工件的去向。
 * 角色：数据项（Item）——模式各角色共同操作的数据对象。
 * 类结构：被 Producer 生产、经 ItemChannel 传输、被 SlowConsumer 消费；
 *         本模块中由 BackpressureDemo 让生产者生产 10 件、消费者消费 10 件演示背压。
 * 设计思路：数据项保持简单不可变（编号创建后不再变），多线程共享时无需加锁——
 *         不可变对象（创建后状态不再改变的对象）天然线程安全。
 * 适用场景：流水线/队列中的业务数据。对照：Reactive Streams 规范中 onNext 推送的
 *         数据元素（element）、JDK 阻塞队列里流转的元素。
 * 通俗理解：流水线上的产品——一件一件贴着编号（id）的货，从上游工位流向传送带、
 *         再流向下游工位，编号方便我们看清每一件的去向。
 */
public class Item {

    /** 工件编号：唯一标识，创建后不再改变（不可变对象，线程安全） */
    private final int id;

    /**
     * 构造数据项
     *
     * @param id 工件编号
     */
    public Item(int id) {
        this.id = id;
    }

    /**
     * 获取工件编号
     *
     * @return 工件编号
     */
    public int getId() {
        return id;
    }

    /**
     * 可读形式：演示打印用
     *
     * @return "工件#编号" 形式的字符串
     */
    @Override
    public String toString() {
        return "工件#" + id;
    }
}
