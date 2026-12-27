package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——图书访问者小接口：只声明"访问图书"一种能力
 * 意图：把"会访问图书"这一种能力做成一个独立小接口——访问者想支持图书就实现它，
 *      不想支持就不实现，没有任何空方法负担。
 * 角色：类型级访问者接口（Type-level Visitor）——无环访问者模式按元素类型细分出的小接口。
 * 类结构：继承空标记接口 AcyclicVisitor，声明 visit(Book) 一个方法；
 *         被具体访问者 PrintingVisitor、AllPrinterVisitor 实现；
 *         被元素 Book.accept 用 instanceof 判断后强转调用。
 * 设计思路：经典访问者把所有 visit 方法塞进一个总接口——所有访问者被迫实现全部方法；
 *         无环访问者把每个元素类型的 visit 拆成独立小接口——访问者按需实现
 *         （按需实现：只实现自己关心的类型，其余类型通过"没实现对应小接口"天然表示不支持）。
 * 适用场景：访问者只关心部分元素类型的场景（本模块中打印访问者只关心图书）。
 * 通俗理解：小接口就是"专科证"——想开内科就考内科证（实现 BookVisitor），
 *         不用因为拿了个"医生证"就被迫把外科、儿科全学会。
 */
public interface BookVisitor extends AcyclicVisitor {

    /**
     * 访问图书元素
     * @param book 被访问的图书元素
     */
    void visit(Book book);
}
