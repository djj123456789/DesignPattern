package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——电脑访问者小接口：只声明"访问电脑"一种能力
 * 意图：把"会访问电脑"这一种能力做成独立小接口——与图书访问者小接口地位平等、互不依赖，
 *      访问者想支持电脑就实现它，不想支持就不实现。
 * 角色：类型级访问者接口（Type-level Visitor）——无环访问者模式按元素类型细分出的小接口。
 * 类结构：继承空标记接口 AcyclicVisitor，声明 visit(Computer) 一个方法；
 *         被具体访问者 AllPrinterVisitor 实现；
 *         被元素 Computer.accept 用 instanceof 判断后强转调用。
 * 设计思路：与 BookVisitor 完全同构——每个元素类型一个小接口，新增元素类型时
 *         "加一个新小接口"即可，已有小接口（BookVisitor）与已有访问者一行不改；
 *         访问者的支持范围 = 它实现了哪些小接口（自选支持范围）。
 * 适用场景：访问者只关心部分元素类型的场景；也作为新增元素类型时的扩展示范。
 * 通俗理解：这就是"电脑科专科证"——拿不拿这张证由医生自己决定，
 *         不拿也不影响他继续当他的内科医生。
 */
public interface ComputerVisitor extends AcyclicVisitor {

    /**
     * 访问电脑元素
     * @param computer 被访问的电脑元素
     */
    void visit(Computer computer);
}
