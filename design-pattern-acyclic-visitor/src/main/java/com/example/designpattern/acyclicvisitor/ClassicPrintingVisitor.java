package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——对照反例：经典打印访问者，被迫实现总接口的全部方法（含不关心的电脑）
 * 意图：作为无环访问者的对照反例——只想访问图书，却因为实现了经典总接口，
 *      被迫给电脑也写一个 visit 方法（哪怕只能空实现）。
 * 角色：经典具体访问者（对照反例，不是无环模式角色）——教学上用来反衬"按需实现小接口"的自由。
 * 类结构：实现 ClassicVisitor 总接口；visit(Book) 打印图书信息（真正关心的逻辑），
 *         visit(Computer) 只能打印"被迫实现"（不关心也得写的空壳方法）。
 * 设计思路：经典访问者的"全量负担"在本类暴露无遗——访问者没有选择权，
 *         总接口有几个方法就必须实现几个；元素类型越多，每个访问者的空方法越多。
 *         更糟的是新增元素（手机）时本类必须同步修改（加 visit(Phone)），
 *         否则编译直接报错——对比无环方案下 PrintingVisitor 一行不用改。
 * 适用场景：仅作教学对照，展示经典访问者在"访问者只关心部分类型"时的尴尬。
 * 通俗理解：被迫"全科上岗"的医生——只想看内科，却因为拿了全科执照，
 *         必须连眼科诊室也守着（空方法），新科室一开还得重新考（改类）。
 */
public class ClassicPrintingVisitor implements ClassicVisitor {

    /**
     * 访问图书：打印图书信息（本访问者真正关心的逻辑）
     * @param book 被访问的图书元素
     */
    @Override
    public void visit(Book book) {
        System.out.println("    [经典打印访问者] 正在访问图书：《" + book.getTitle() + "》");
    }

    /**
     * 访问电脑：被迫实现的空壳方法（本访问者并不关心电脑——经典方案的负担）
     * @param computer 被访问的电脑元素
     */
    @Override
    public void visit(Computer computer) {
        // 经典方案的痛点：不关心电脑也得实现这个方法；若新增手机元素，
        // 总接口加 visit(Phone) 后本类还要再被迫加一个空壳——连环改动
        System.out.println("    [经典打印访问者] 被迫实现 visit(Computer)：我对电脑不感兴趣，只能空实现");
    }
}
