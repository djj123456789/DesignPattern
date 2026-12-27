package com.example.designpattern.acyclicvisitor;

/**
 * 【无环访问者模式】(Acyclic Visitor，行为型变体)——元素契约：被访问的对象，负责用 instanceof 判断访问者是否支持自己
 * 意图：声明"可被访问"的统一入口 accept(AcyclicVisitor)——元素接收任意访问者，
 *      自己判断对方支不支持自己：支持就调用对应小接口的 visit，不支持就安全跳过。
 * 角色：元素（Element）——访问者模式中"被访问者"的统一契约（接口）。
 * 类结构：声明 accept(AcyclicVisitor) 一个方法；被具体元素 Book（图书）、
 *         Computer（电脑）、Phone（手机）实现；由客户端（AcyclicVisitorDemo）
 *         把访问者传给元素触发分派。
 * 设计思路：经典访问者的元素只面向"总访问者接口"（必须认识所有元素类型）；
 *         无环访问者的元素只面向空标记接口（不认识任何具体类型）——元素与访问者
 *         之间只通过 instanceof 判断"对方是否具备访问我的能力"，两边都不再
 *         依赖对方的完整类型清单，依赖环因此被切断。
 * 适用场景：所有"访问者按类型处理元素"的场景，尤其是元素类型会不断新增的场景。
 * 通俗理解：本接口就是"体检者须知"——每个体检者（元素）见到医生（访问者）时
 *         自己核对医生的专科证（instanceof 判断小接口）：有我这个科的证就让他查
 *         （调用 visit），没有就礼貌跳过，谁也不用认识"全体医生"。
 */
public interface Element {

    /**
     * 接受访问者：由元素自己判断访问者是否支持本元素类型，支持则分派对应 visit 方法
     * @param visitor 前来访问的访问者（可能是任意 AcyclicVisitor 子接口实现）
     */
    void accept(AcyclicVisitor visitor);
}
