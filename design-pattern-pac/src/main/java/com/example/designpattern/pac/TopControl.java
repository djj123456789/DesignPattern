package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——顶层控制：接收下级上报并驱动顶层汇总与展示，也可向下级下发指令
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：控制（Control）——PAC 三元组中"协调"的部件，本类是顶层控制，
 *      既是本层（顶层）的调度中枢，也是与下级层沟通的唯一入口。
 * 类结构：持有本层抽象 TopAbstraction + 本层表示 TopPresentation；
 *         由底层控制 BottomControl 调用 receiveReport() 上报数据；
 *         通过 sendCalibration() 向底层控制下发指令；被演示客户端 PacDemo 驱动。
 * 设计思路：顶层控制把"收到下级上报"编排成固定剧本：先汇总进抽象（数据）、再刷新表示（显示）；
 *         同时保留向下发指令的能力，使层级间形成 自底向上上报 + 自顶向下控制 的双向协作，
 *         两条链路都只走"控制对控制"，抽象与表示从不越层交流。
 * 适用场景：任何 PAC 层级中负责调度本层部件、并代表本层对外协作的部件，尤其是处于层级顶端的协调者。
 * Swing 对照：Swing 顶层容器（如 JFrame）既接收子组件事件（上报）、又能向下广播状态变更，
 *         其"事件统一进出"的职责与本类一致。
 * 通俗理解：公司里"部门经理"——基层组长报上来的数，他安排会计记账（汇总进抽象）、
 *         安排汇报员念报表（刷新表示）；反过来他也能向下发指令（校准），基层照办。
 */
public class TopControl {

    /** 本层抽象：保存汇总数据 */
    private final TopAbstraction abstraction;

    /** 本层表示：展示汇总结果 */
    private final TopPresentation presentation;

    /**
     * 创建顶层控制：组装本层三元组中的抽象与表示
     * @param abstraction  顶层抽象
     * @param presentation 顶层表示
     */
    public TopControl(TopAbstraction abstraction, TopPresentation presentation) {
        this.abstraction = abstraction;
        this.presentation = presentation;
    }

    /**
     * 接收下级上报（自底向上的入口）：把温度汇总进顶层抽象，再刷新顶层表示
     * 职责说明：下级控制只与本方法打交道，顶层如何汇总、如何展示都是本层内部事务——分层自治
     * @param temperature 下级上报的温度值（℃）
     */
    public void receiveReport(double temperature) {
        System.out.println("  [顶层控制] 收到下级上报：" + temperature + "℃ → 汇总进顶层抽象 → 刷新顶层表示");
        abstraction.addReading(temperature);
        presentation.display();
    }

    /**
     * 向下级下发校准指令（自顶向下的出口）：把指令转交给指定的下级控制执行
     * 职责说明：与 receiveReport 方向相反，体现 PAC 层级间的双向协作；顶层只管下命令，怎么执行是下级的事
     * @param targetTemperature 目标温度（℃）
     * @param bottom            接收指令的下级控制
     */
    public void sendCalibration(double targetTemperature, BottomControl bottom) {
        System.out.println("  [顶层控制] 向底层控制下发校准指令：目标温度 " + targetTemperature + "℃");
        bottom.applyCommand(targetTemperature);
    }
}
