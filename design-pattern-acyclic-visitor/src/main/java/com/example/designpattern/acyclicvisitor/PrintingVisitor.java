package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——具体访问者：打印访问者，只实现 BookVisitor（只会访问图书）
 * 意图：扮演"只看内科的医生"——只声明自己会访问图书（只实现 BookVisitor 小接口），
 *      对电脑、手机等类型一概不关心、零空方法。
 * 角色：具体访问者（ConcreteVisitor）——无环访问者模式中自选支持范围的访问者。
 * 类结构：只实现 BookVisitor 一个类型级小接口（间接继承 AcyclicVisitor 标记接口）；
 *         visit(Book) 打印图书信息；被客户端（AcyclicVisitorDemo）传给各元素。
 * 设计思路：访问者的支持范围 = 它实现了哪些小接口——这是无环访问者与经典访问者
 *         最直观的差别：经典访问者被迫实现总接口的全部 visit 方法（不关心的类型
 *         也要写空方法），无环访问者只实现自己关心的小接口，其余类型由元素的
 *         instanceof 判断自动跳过（运行时安全忽略，不需要访问者写任何代码）。
 * 适用场景：只处理部分元素类型的访问者——报表只统计图书、审计只关心电脑等。
 * 通俗理解：一位内科医生——只考了内科证（BookVisitor），看不了眼科、外科；
 *         但这不是他的负担：他不用假装会看眼科，患者（元素）自己会绕开他。
 */
public class PrintingVisitor implements BookVisitor {

    /**
     * 访问图书：打印图书信息（本访问者唯一支持的元素类型）
     * @param book 被访问的图书元素
     */
    @Override
    public void visit(Book book) {
        System.out.println("    [打印访问者] 正在访问图书：《" + book.getTitle() + "》");
    }
}
