package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——手机访问者小接口：演示"新增元素类型"时新加的小接口
 * 意图：作为"手机"这个新元素类型的访问能力声明——它是演示中途"新增加"的元素类型
 *      （手机 Phone）配套的小接口，用于证明无环访问者的核心卖点：
 *      新增元素类型只需加一个小接口，已有小接口与已有访问者一行不改。
 * 角色：类型级访问者接口（Type-level Visitor）——无环访问者模式按元素类型细分出的小接口。
 * 类结构：继承空标记接口 AcyclicVisitor，声明 visit(Phone) 一个方法；
 *         被具体访问者 PhonePrintingVisitor 实现；
 *         被元素 Phone.accept 用 instanceof 判断后强转调用。
 * 设计思路：对照经典访问者——经典总接口新增 visit(Phone) 时，所有访问者实现类
 *         被迫同步修改（编译都过不了）；无环方案下本接口独立存在，别的访问者
 *         想支持手机就加实现、不想支持就完全不受影响（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：元素类型持续演进（不断有新型号/新实体）的访问者系统。
 * 通俗理解：新开的"手机体检科"发的专科证——新科室想招医生就发新证，
 *         老科室的证和老医生都不用重新考试。
 */
public interface PhoneVisitor extends AcyclicVisitor {

    /**
     * 访问手机元素
     * @param phone 被访问的手机元素
     */
    void visit(Phone phone);
}
