package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——具体访问者：手机打印访问者，只实现 PhoneVisitor（新元素类型的配套访问者）
 * 意图：手机元素"新增上线"时配套新写的访问者——只实现 PhoneVisitor 小接口，
 *      用于证明"新增元素类型时，只需给关心它的访问者加能力，其他访问者零改动"。
 * 角色：具体访问者（ConcreteVisitor）——无环访问者模式中随新元素类型配套新增的访问者。
 * 类结构：只实现 PhoneVisitor 一个类型级小接口；visit(Phone) 打印手机信息；
 *         被客户端（AcyclicVisitorDemo）传给各元素。
 * 设计思路：新元素类型（Phone）+ 新小接口（PhoneVisitor）+ 新访问者（本类）
 *         三者"抱团新增"，与已有体系（Book/Computer、BookVisitor/ComputerVisitor、
 *         PrintingVisitor）完全隔离——新增方向上的改动不波及已有代码，
 *         这正是"无环"（依赖不构成环）带来的扩展自由。
 * 适用场景：新设备/新单据类型上线时，为关心它的访问者单独增配能力。
 * 通俗理解：新开"手机体检科"新招的医生——只考手机科证，跟内科、眼科老医生互不相干。
 */
public class PhonePrintingVisitor implements PhoneVisitor {

    /**
     * 访问手机：打印手机信息
     * @param phone 被访问的手机元素
     */
    @Override
    public void visit(Phone phone) {
        System.out.println("    [手机打印访问者] 正在访问手机：" + phone.getModel());
    }
}
