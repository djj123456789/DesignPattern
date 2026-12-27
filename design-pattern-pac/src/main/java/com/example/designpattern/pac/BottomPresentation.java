package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——底层表示：只负责把底层抽象的状态展示出来，不存数据、不协调
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：表示（Presentation）——PAC 三元组中"给人看"的部件，本类是底层（传感器）表示。
 * 类结构：持有底层抽象 BottomAbstraction 的引用，通过 display() 读取并打印其状态；
 *         被底层控制 BottomControl 在数据变化后调用刷新。
 * 设计思路：表示层只做"读取 + 呈现"，绝不直接修改抽象（改数据必须走控制），
 *         把"怎么显示"与"数据是什么"解耦——将来把打印换成图形界面，只需改表示层。
 * 适用场景：任何 PAC 层级中负责展示状态的部件。
 * Swing 对照：Swing 组件的 View（渲染器）就是表示的工业实现——TableModel 变化后由组件
 *         触发重新绘制，渲染器只负责画，不负责改数据。
 * 通俗理解：公司里"汇报的人"——领导问温度多少，他把员工手里的数据念出来，
 *         只负责转述和展示，自己不动数据、也不安排工作。
 */
public class BottomPresentation {

    /** 本层表示所展示的底层抽象（数据来源） */
    private final BottomAbstraction abstraction;

    /**
     * 创建底层表示：绑定要展示的底层抽象
     * @param abstraction 底层抽象（表示的数据来源）
     */
    public BottomPresentation(BottomAbstraction abstraction) {
        this.abstraction = abstraction;
    }

    /**
     * 展示底层状态：从底层抽象读取当前温度并打印
     * 职责说明：表示只"读"抽象、只"输出"，改数据是控制的事，这是 PAC 的职责分离核心
     */
    public void display() {
        System.out.println("      [底层表示] 实时看板：" + abstraction.toString());
    }
}
