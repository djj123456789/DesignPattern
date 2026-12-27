package com.example.designpattern.producerconsumer;

/**
 * 【生产者消费者模式】(Producer-Consumer，并发模式)——产品（Product）：生产与消费之间的货物
 * 职责：封装一件待消费的数据（编号 + 生产者名），在阻塞队列中传递。
 * 角色：产品/数据项（Product）——模式中唯一的货物，生产线程生产它、消费线程消费它。
 * 类结构：两个 final 字段（编号、生产者名）与 getter，创建后不可变，多线程共享天然安全；
 *         用 id 为负数表示"终止哨兵"（poison pill，白话：下班通知单）。
 * 设计思路：数据与同步分离——Product 只承载业务数据，入队出队的等待逻辑全部交给
 *         阻塞队列（ArrayBlockingQueue），这样队列可以复用给任何类型的产品。
 * 适用场景：订单、日志记录、消息、任务等任何在生产方与消费方之间传递的数据。
 * 通俗理解：餐厅的菜品——厨师（生产者）做好一道菜就放到取餐台（阻塞队列），
 *         服务员（消费者）从取餐台端走；菜本身只是被端来端去的东西。
 */
public class Product {

    /** 产品编号：递增，输出时一眼看清先后顺序；负数表示终止哨兵 */
    private final int id;

    /** 生产者名字：标记这件产品是谁生产的 */
    private final String producerName;

    /**
     * 构造一件产品
     *
     * @param id           产品编号（负数表示终止哨兵）
     * @param producerName 生产者名字
     */
    public Product(int id, String producerName) {
        this.id = id;
        this.producerName = producerName;
    }

    /**
     * 取产品编号
     *
     * @return 产品编号
     */
    public int getId() {
        return id;
    }

    /**
     * 取生产者名字
     *
     * @return 生产者名字
     */
    public String getProducerName() {
        return producerName;
    }

    /**
     * 是否为终止哨兵（poison pill）：编号为负的产品表示"生产结束，消费者可以下班"
     *
     * @return true 表示是终止哨兵
     */
    public boolean isPoisonPill() {
        return id < 0;
    }

    /**
     * 转为可读字符串，便于输出观察
     *
     * @return 形如"产品#3(来自 生产者-1)"的字符串
     */
    @Override
    public String toString() {
        return "产品#" + id + "(来自 " + producerName + ")";
    }
}
