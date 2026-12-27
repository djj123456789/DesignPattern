package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——具体访问者：全能打印访问者，同时实现 BookVisitor 和 ComputerVisitor
 * 意图：演示"访问者自选支持范围"——一个访问者想支持几种元素，就实现几个小接口
 *      （本类同时支持图书与电脑），不支持的手机类型由元素自动跳过。
 * 角色：具体访问者（ConcreteVisitor）——无环访问者模式中"组合多个小接口"的访问者。
 * 类结构：同时实现 BookVisitor、ComputerVisitor 两个类型级小接口；
 *         visit(Book) 打印图书信息、visit(Computer) 打印电脑信息；被客户端传给各元素。
 * 设计思路：与经典访问者的关键差异——经典访问者的支持范围是"被迫全量"
 *         （总接口有几个方法就必须实现几个），无环访问者的支持范围是"主动组合"
 *         （想支持谁就实现谁的小接口），能力可增可减、组合自由。
 * 适用场景：需要覆盖多个（但不是全部）元素类型的访问者——统计图书与电脑、忽略手机。
 * 通俗理解：一位"内外科双证医生"——考了两张证就看两科；手机科证没考，
 *         手机体检者自动绕开他。想多开几科？多考几张证（多实现几个小接口）即可。
 */
public class AllPrinterVisitor implements BookVisitor, ComputerVisitor {

    /**
     * 访问图书：打印图书信息
     * @param book 被访问的图书元素
     */
    @Override
    public void visit(Book book) {
        System.out.println("    [全能打印访问者] 正在访问图书：《" + book.getTitle() + "》");
    }

    /**
     * 访问电脑：打印电脑信息
     * @param computer 被访问的电脑元素
     */
    @Override
    public void visit(Computer computer) {
        System.out.println("    [全能打印访问者] 正在访问电脑：" + computer.getBrand());
    }
}
