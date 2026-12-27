package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）——抽象访问者：为每种具体元素声明对应的访问操作
 * <p>
 * 意图：表示一个作用于某对象结构中的各元素的操作，使你可以在不改变各元素类的前提下
 *      定义作用于这些元素的新操作。
 * 角色：抽象访问者（Visitor），访问者模式四大角色之一。
 * 类结构：被具体访问者（同包独立类 ShoppingCartVisitor、DiscountVisitor）实现；
 *         具体元素在 accept() 中回调 visit()，与 accept 一起构成双重分派。
 * 设计思路：visit 按元素类型重载，把"对每种元素执行什么操作"集中到一个访问者类中，
 *         新增操作只需新增一个访问者实现类，元素类与已有访问者零改动。
 * 适用场景：对象结构稳定但需要不断叠加新操作（计价、打折、统计、导出）的场景。
 * 说明：visit 按元素类型重载，与元素 accept 一起构成双重分派——
 *      先按元素类型、再按访问者类型定位到具体的处理逻辑。
 */
public interface Visitor {

    /**
     * 访问图书元素：执行针对图书的操作（由元素 accept 回调触发）
     * @param book 被访问的图书元素
     */
    void visit(BookElement book);

    /**
     * 访问水果元素：执行针对水果的操作（由元素 accept 回调触发）
     * @param fruit 被访问的水果元素
     */
    void visit(FruitElement fruit);
}
