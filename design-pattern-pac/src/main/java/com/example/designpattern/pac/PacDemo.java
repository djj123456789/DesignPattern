package com.example.designpattern.pac;

/**
 * 【表示-抽象-控制模式】（Presentation-Abstraction-Control，架构类）——演示客户端：搭建底层+顶层两个 PAC 层级，
 * 演示 自底向上上报 与 自顶向下指令 两条协作链路
 * <p>
 * 意图：把交互式系统按"层级"组织，每个层级内部再拆成 表示（显示）、抽象（数据与逻辑）、控制（协调）三元组，
 *      层内自治、层间通过"控制"角色协作，从而让复杂界面/系统分层可控。
 * 角色：客户端（Client）——负责装配各层三元组并触发演示。
 * 类结构：先装配顶层三元组（TopAbstraction + TopPresentation + TopControl），
 *         再装配底层三元组（BottomAbstraction + BottomPresentation + BottomControl），
 *         用 BottomControl.setSuperior() 建立"下级控制 → 上级控制"的汇报通道。
 * 设计思路：演示两种数据流——变体一（自底向上）：传感器变化 → 底层控制更新本层抽象与表示 → 上报顶层；
 *         变体二（自顶向下）：顶层控制下发校准指令 → 底层控制执行并刷新本层。
 *         两条链路都只走"控制对控制"，证明 PAC 层级间解耦、层内自治。
 * 适用场景：交互式系统、分层监控系统（如电信网管系统——网元层向上汇报告警，网管层向下下发配置）。
 * 通俗理解：公司上下级汇报线——底层传感器报数（事件），组长（底层控制）先让员工记账、
 *         让汇报员念数，再向经理（顶层控制）汇报；经理让会计汇总、让汇报员念报表；
 *         反过来经理也能下发校准命令，基层照办。每层都是"干活的人 + 汇报的人 + 协调的人"一套班子。
 * 运行方式：java com.example.designpattern.pac.PacDemo
 */
public class PacDemo {

    /**
     * 程序入口：演示 PAC 模式——搭建两层三元组，分别走通自底向上、自顶向下两条协作链路
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 表示-抽象-控制模式（PAC）演示 ==========");

        // 1. 搭建顶层三元组：抽象（汇总数据）+ 表示（展示汇总）+ 控制（协调）
        //    演示特征：PAC 的每一层都由"抽象 + 表示 + 控制"三个部件组成，结构完全一致
        TopAbstraction topAbstraction = new TopAbstraction();
        TopPresentation topPresentation = new TopPresentation(topAbstraction);
        TopControl topControl = new TopControl(topAbstraction, topPresentation);
        System.out.println("1. 顶层三元组就绪：顶层抽象（汇总）+ 顶层表示（展示）+ 顶层控制（协调）");

        // 2. 搭建底层三元组：抽象（温度数据）+ 表示（展示温度）+ 控制（协调），并把上级挂到顶层控制
        //    演示特征：层间唯一的联系是"下级控制 → 上级控制"，抽象和表示从不跨层交流（分层解耦）
        BottomAbstraction bottomAbstraction = new BottomAbstraction("s1");
        BottomPresentation bottomPresentation = new BottomPresentation(bottomAbstraction);
        BottomControl bottomControl = new BottomControl(bottomAbstraction, bottomPresentation);
        bottomControl.setSuperior(topControl);
        System.out.println("2. 底层三元组就绪，并已挂接上级（底层控制 → 顶层控制）\n");

        // 3. 变体一：自底向上协作——传感器变化两次
        //    演示特征：事件先到本层控制，控制按"更新抽象 → 刷新表示 → 上报上级"编排，
        //    每一层先自治（管好自己），再向上协作（转告上级）
        System.out.println("--- 变体一：自底向上（传感器变化 → 本层自治 → 向上级上报）---");
        bottomControl.sensorChanged(23.5);
        System.out.println();
        bottomControl.sensorChanged(24.1);
        System.out.println();

        // 4. 变体二：自顶向下控制——顶层下发校准指令
        //    演示特征：层级间协作是双向的；顶层只下命令，具体怎么执行由底层控制自治完成
        System.out.println("--- 变体二：自顶向下（顶层控制下发校准指令 → 底层控制执行）---");
        topControl.sendCalibration(25.0, bottomControl);
        System.out.println();

        // 5. 指令执行后底层再次自底向上上报：验证两条链路可以交替协作
        //    演示特征：校准生效后，底层把新温度再报上去，顶层汇总随之更新——形成完整闭环
        System.out.println("--- 校准后再上报：两条链路交替，形成完整闭环 ---");
        bottomControl.sensorChanged(25.2);

        System.out.println("==================================================");
        System.out.println("要点：PAC 每个层级都是 表示-抽象-控制 三元组，分层自治 + 向上协作，适合交互式系统");
    }
}
