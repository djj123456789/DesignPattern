package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——顶层表示：只负责把顶层汇总结果展示出来，不存数据、不协调
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：表示（Presentation）——PAC 三元组中"给人看"的部件，本类是顶层（汇总）表示。
 * 类结构：持有顶层抽象 TopAbstraction 的引用，通过 display() 读取并打印汇总数据；
 *         被顶层控制 TopControl 在收到下级上报后调用刷新。
 * 设计思路：顶层表示只读抽象、只做输出，与底层表示职责对称——
 *         这正是 PAC 的妙处：每一层的三元组结构相同（表示-抽象-控制），
 *         层级可以递归叠加，而每层的代码套路完全一致、易学易维护。
 * 适用场景：任何 PAC 层级中负责展示状态的部件。
 * Swing 对照：Swing 的渲染器职责同样是"只画不改"，模型（抽象）一变，组件（控制）就通知重绘。
 * 通俗理解：公司里"给领导念报表的人"——汇总结果念出来就行，
 *         数据是会计（顶层抽象）记的，什么时候念由组长（顶层控制）安排。
 */
public class TopPresentation {

    /** 本层表示所展示的顶层抽象（汇总数据来源） */
    private final TopAbstraction abstraction;

    /**
     * 创建顶层表示：绑定要展示的顶层抽象
     * @param abstraction 顶层抽象（表示的数据来源）
     */
    public TopPresentation(TopAbstraction abstraction) {
        this.abstraction = abstraction;
    }

    /**
     * 展示顶层汇总：从顶层抽象读取次数、总和、平均值并打印
     * 职责说明：表示只"读"抽象、只"输出"，与底层表示形成对称的分层结构
     */
    public void display() {
        System.out.println("      [顶层表示] 汇总看板：已汇总 " + abstraction.getReportCount()
                + " 次上报，累计 " + abstraction.getTemperatureSum()
                + "℃，平均温度 " + abstraction.getAverageTemperature() + "℃");
    }
}
