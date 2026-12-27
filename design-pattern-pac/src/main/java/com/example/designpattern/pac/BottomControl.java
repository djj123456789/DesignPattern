package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——底层控制：协调本层三元组（改抽象、刷表示），并向上级转发变化
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：控制（Control）——PAC 三元组中"协调"的部件，本类是底层（传感器层）控制，
 *      既是本层的调度中枢，也是与上级层沟通的唯一出口。
 * 类结构：持有本层抽象 BottomAbstraction + 本层表示 BottomPresentation，
 *         并持有上级控制 TopControl 的引用；被演示客户端 PacDemo 驱动。
 * 设计思路：外部事件（传感器变化、上级指令）一律先到控制，由控制按固定剧本编排：
 *         先更新抽象（数据）、再刷新表示（显示）、最后上报上级（协作）；
 *         抽象与表示彼此不直接通信，所有"谁先谁后"的协调逻辑集中在本类，这就是"层内自治"。
 * 适用场景：任何 PAC 层级中负责调度本层部件、并代表本层对外协作的部件。
 * Swing 对照：Swing 组件的事件分发（Controller）就是控制的工业实现——按钮点击先到组件
 *         （控制）再决定改哪个 Model、刷新哪块 View。
 * 通俗理解：公司里"基层组长"——传感器（员工）报了新温度，组长安排：先让员工记下数据
 *         （更新抽象），再让汇报员念一遍（刷新表示），最后自己向更上级汇报（向上协作）。
 */
public class BottomControl {

    /** 本层抽象：保存传感器数据 */
    private final BottomAbstraction abstraction;

    /** 本层表示：展示传感器状态 */
    private final BottomPresentation presentation;

    /** 上级控制：本层向上协作的唯一通道（PAC 规定：只与直接上级沟通，不越级） */
    private TopControl superior;

    /**
     * 创建底层控制：组装本层三元组中的抽象与表示
     * @param abstraction  底层抽象
     * @param presentation 底层表示
     */
    public BottomControl(BottomAbstraction abstraction, BottomPresentation presentation) {
        this.abstraction = abstraction;
        this.presentation = presentation;
    }

    /**
     * 挂接上级控制：建立"下级控制 → 上级控制"的汇报通道
     * @param superior 上级控制（本演示中是顶层控制）
     */
    public void setSuperior(TopControl superior) {
        this.superior = superior;
    }

    /**
     * 处理传感器变化（自底向上的事件流）：先更新本层抽象、再刷新本层表示、最后向上级上报
     * 职责说明：这就是 PAC 的"层内自治 + 向上协作"——本层先把自己收拾好，再把变化转告上级
     * @param newTemperature 新的温度采集值（℃）
     */
    public void sensorChanged(double newTemperature) {
        System.out.println("  [底层控制] 收到传感器事件：温度变为 " + newTemperature + "℃");
        // 第 1 步：更新本层抽象（数据先行）
        abstraction.updateTemperature(newTemperature);
        // 第 2 步：刷新本层表示（显示跟着数据走）
        presentation.display();
        // 第 3 步：向上级控制上报（本层不越级处理上级的事，只负责转告）
        System.out.println("  [底层控制] 向上级（顶层控制）上报温度变化：" + newTemperature + "℃");
        superior.receiveReport(newTemperature);
    }

    /**
     * 执行上级指令（自顶向下的控制流）：更新本层抽象并刷新表示，不向上回传
     * 职责说明：与 sensorChanged 方向相反——上级发号施令，本层照办，体现 PAC 层级间的双向协作
     * @param targetTemperature 上级下达的目标温度（℃），如校准值
     */
    public void applyCommand(double targetTemperature) {
        System.out.println("  [底层控制] 执行上级校准指令：目标温度 " + targetTemperature + "℃");
        abstraction.updateTemperature(targetTemperature);
        presentation.display();
    }
}
