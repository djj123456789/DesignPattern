package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）——抽象元素：声明接受访问者的入口，完成双重分派的一半
 * <p>
 * 意图：表示一个作用于某对象结构中的各元素的操作，使你可以在不改变各元素类的前提下
 *      定义作用于这些元素的新操作。
 * 角色：抽象元素（Element），访问者模式四大角色之一。
 * 类结构：被具体元素 BookElement/FruitElement 实现；
 *         客户端遍历对象结构时调用 accept(visitor)，
 *         具体元素在 accept 中回调 visitor.visit(this) 完成第二次分派。
 * 设计思路：元素只负责"接受访问者"，对访问者将要执行什么操作一无所知，
 *         因此新增操作（新访问者）时元素类完全不用改动，
 *         解决稳定对象结构上需要频繁增加新操作的痛点。
 * 适用场景：购物车计价、编译器语法树分析、报表统计、规则检查等结构稳定、操作多变的场景。
 */
public interface Element {

    /**
     * 接受访问者：把"自己"交给访问者处理（双重分派的第二次分派）
     * @param visitor 访问者对象，具体元素会回调它的 visit 重载方法
     */
    void accept(Visitor visitor);
}
