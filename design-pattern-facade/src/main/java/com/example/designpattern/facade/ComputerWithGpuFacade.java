package com.example.designpattern.facade;

/**
 * 【外观模式】（Facade，结构型）——外观类：加装显卡的升级版电脑门面
 * 意图：为子系统中的一组接口提供一个统一的接口，外观定义了一个高层接口，使子系统更易使用。
 * 角色：外观（Facade）——聚合（整体持有部分的引用）5 个子系统（功能相对独立的多个类，
 *      组合起来完成一件事），把"开机/关机/重启"的固定调用顺序收敛到三个高层方法里。
 * 类结构：与 ComputerFacade 平行，是它的"加装显卡"变体：聚合 Power / Cpu / Memory /
 *         HardDrive / Gpu 五个子系统并负责创建；本模块中由 FacadeDemo 的 main 创建本类，
 *         演示子系统新增组件后，客户端仍只面对"一键开关机"的稳定入口。
 * 设计思路：本类演示外观模式"子系统可独立演进"的收益——新增显卡组件时，
 *         旧门面 ComputerFacade 与四个旧子系统一行都不用改，只需新增 Gpu 与一个
 *         新门面（或扩展现有门面）把新组件编排进固定顺序；客户端调用方式完全不变。
 *         另外提供 rebootComputer() 一键重启：内部先按逆序关机、再按正序开机，
 *         "重启要先停硬盘防数据损坏、再按正序上电"的顺序知识全部被外观屏蔽，
 *         客户端永远不用记"重启要先停什么后停什么"。
 * 适用场景：子系统新增可选组件（加装显卡、接入新外设），又不希望影响既有调用入口时；
 *         客户端只关心最终效果（开机/关机/重启）而不关心内部协作细节时。
 * 通俗理解：给机箱加装显卡后，开机键还是那颗开机键——用户不会因为多了一块显卡
 *         就要多按一个按钮；"先通电再亮屏、关机时先停硬盘"这类顺序，门面全包了。
 */
public class ComputerWithGpuFacade {

    /** 聚合的 5 个子系统：外观持有它们的引用（比基础门面多一块显卡） */
    private Power power;
    private Cpu cpu;
    private Memory memory;
    private HardDrive hardDrive;
    private Gpu gpu;

    /**
     * 构造时组装全部子系统（含显卡）：创建细节与依赖关系对外界隐藏
     */
    public ComputerWithGpuFacade() {
        power = new Power();
        cpu = new Cpu();
        memory = new Memory();
        hardDrive = new HardDrive();
        gpu = new Gpu();
    }

    /**
     * 一键开机：电源→CPU→内存→显卡→硬盘，顺序由外观内部保证
     */
    public void startComputer() {
        System.out.println("=== 一键开机（含显卡） ===");
        power.start();
        cpu.start();
        memory.start();
        gpu.start();          // 新增的显卡同样由外观统一编排进固定启动顺序，客户端感知不到任何变化
        hardDrive.start();
    }

    /**
     * 一键关机：硬盘→显卡→内存→CPU→电源（逆序，先停硬盘防数据丢失）
     */
    public void shutdownComputer() {
        System.out.println("=== 一键关机（含显卡） ===");
        hardDrive.stop();
        gpu.stop();           // 新增的显卡同样被外观编排进逆序关机流程
        memory.stop();
        cpu.stop();
        power.stop();
    }

    /**
     * 一键重启：内部先逆序关机、再正序开机，顺序知识全部屏蔽在外观内部
     */
    public void rebootComputer() {
        System.out.println("=== 一键重启 ===");
        // 重启 = 先关机再开机：关机必须逆序（先停硬盘防数据损坏）、开机必须正序，
        // 这些顺序细节客户端一概不知，只需调用本方法一次
        shutdownComputer();
        startComputer();
    }
}
