package com.example.designpattern.iterator;

/**
 * 【迭代器模式】（Iterator，行为型）——迭代器接口：顺序访问聚合对象元素的标准入口
 * 意图：提供一种方法顺序访问聚合对象中的各个元素，而又不暴露该对象的内部表示。
 * 角色：迭代器（Iterator）
 * 类结构：由容器（Container.getIterator()）创建并返回，客户端持有迭代器后通过
 *         hasNext()/next() 顺序消费元素；具体迭代器（同包独立类
 *         NameIterator）实现本接口，且只与具体容器内部结构打交道。
 * 设计思路：把"如何遍历"从"存了什么"中剥离出来——遍历的游标、边界判断等细节
 *         全部收敛在迭代器对象内部，客户端面向统一的 hasNext/next 契约即可完成
 *         遍历，聚合对象的内部结构（数组/链表/树）对客户端完全不可见。
 * 适用场景：需要顺序访问聚合对象又不希望暴露其内部结构时使用；支持对同一集合
 *         同时发起多个互不干扰的独立遍历（各自持有独立游标）。
 * 说明：教学用自建接口，结构与 JDK 的 java.util.Iterator 一致（hasNext/next），
 *       区别是 next() 返回 Object 而非泛型 E；实际开发中可直接使用
 *       java.util.Iterator 并配合增强 for 完成同样的顺序遍历。
 */
public interface Iterator {

    /**
     * 判断是否还有下一个元素
     *
     * @return true=还有元素可遍历，false=已到末尾
     */
    boolean hasNext();

    /**
     * 返回当前元素并把游标移到下一位
     *
     * @return 当前元素；越界时打印提示并返回 null
     */
    Object next();
}
