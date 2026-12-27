package com.example.designpattern.subclasssandbox;

/**
 * 【子类沙盒模式】(Subclass Sandbox，游戏编程类)——演示客户端：两个技能子类各玩各的积木，再看沙盒边界如何保护系统
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 SuperPower（基类沙盒）、SkyLaunch/FlameDash（技能子类）等模式角色组装起来跑一遍
 * 类结构：SubclassSandboxDemo 扮演编排者：变体一用 SkyLaunch（积木组合 A）、
 *         变体二用 FlameDash（积木组合 B）演示"同一操作集、不同作品"；
 *         再用"能量预算耗尽"演示沙盒边界的保护；与 SuperPower/SkyLaunch/FlameDash 协作演示。
 * 设计思路：分五步演示——(1) 创建两个技能子类（各自领到同一盒积木）；(2) 变体一：
 *         冲天起跳按"A 图纸"组合；(3) 变体二：烈焰冲锋按"B 图纸"组合——同一操作集
 *         两种行为；(4) 沙盒边界演示：基类能量只有 3 点，连放技能把能量用完，
 *         粒子终因能量耗尽被拒——子类全程摸不到 energy 私有字段，规则由基类守护；
 *         (5) 对照游戏引擎与 JUnit 讲解，并厘清与模板方法模式的区别。
 * 适用场景：教学演示，直观感受"基类给操作集、子类自由组合、边界受保护"。
 * 运行方式：java com.example.designpattern.subclasssandbox.SubclassSandboxDemo
 * 通俗理解：看两个小朋友用同一盒乐高——一个按图纸 A 搭火箭人，一个按图纸 B 搭
 *         火焰战车；盒子（基类）只给固定积木，盒外的零件房锁着门（private 状态），
 *         谁也别想多拿一块（能量预算）。
 */
public class SubclassSandboxDemo {

    /**
     * 程序入口：演示子类沙盒模式——基类供积木、子类自由组合、沙盒边界保护系统
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 子类沙盒模式（Subclass Sandbox）演示 ==========");
        System.out.println("玩法：基类发一盒固定积木（protected 操作集），子类只许拿盒里的搭自己的技能\n");

        // 1. 创建两个技能子类
        //    演示特征：子类代码只有"组合"没有"实现"——冲刺/音效/粒子怎么实现的，
        //    子类一行不知道，它们只负责决定用哪几块积木、按什么顺序
        System.out.println("【第一步】两个技能子类就位（各领到同一盒积木）");
        SuperPower skyLaunch = new SkyLaunch();
        SuperPower flameDash = new FlameDash();
        System.out.println("  >> 基类提供的积木：moveForward / playSound / spawnParticles（均为 protected，子类专用）\n");

        // 2. 变体一：冲天起跳的组合
        //    演示特征：子类在沙盒内自由组合——基类只给积木不给定流程，
        //    流程是子类自己在 activate() 里排的（对照模板方法：那里流程由基类写死）
        System.out.println("【第二步】变体一：冲天起跳（图纸A：冲刺→粒子→音效）");
        skyLaunch.activate();
        System.out.println();

        // 3. 变体二：烈焰冲锋的组合
        //    演示特征：同一盒积木、另一张图纸——操作集完全一样，仅顺序与用量不同，
        //    行为就截然不同；两个子类互不感知、地位平等
        System.out.println("【第三步】变体二：烈焰冲锋（图纸B：音效→两段冲锋→粒子）");
        flameDash.activate();
        System.out.println();

        // 4. 沙盒边界演示：能量预算耗尽
        //    演示特征：子类不能碰系统其余部分——energy 是基类 private 字段，子类摸不到；
        //    连续放技能把 3 点能量用完，最后一次粒子生成被基类拦截（规则由基类守护，子类改不了）
        System.out.println("【第四步】沙盒边界：能量预算耗尽（基类的私有规则在保护系统）");
        System.out.println("  >> 连放三次冲天起跳（基类能量预算总共只有 3 点）：");
        skyLaunch.activate();   // 第 2 次发动：能量 2→1
        skyLaunch.activate();   // 第 3 次发动：能量 1→0
        skyLaunch.activate();   // 第 4 次发动：能量 0，粒子生成被基类拦截——边界生效
        System.out.println("  >> 点评：子类摸不到 energy 私有字段，只能通过沙盒操作间接消耗——");
        System.out.println("     想绕过预算直接刷粒子？连门都找不到。子类不能碰系统其余部分，边界由基类守住\n");

        // 5. 对照真实框架
        //    演示特征：模式在真实框架中的落地，以及与近亲模板方法的分野
        System.out.println("【第五步】对照真实世界");
        System.out.println("  - Unity MonoBehaviour：脚本类继承引擎基类，通过 transform/Rigidbody 等操作驱动角色");
        System.out.println("  - 游戏引擎 Actor 基类：渲染、物理、音效全套 API 由基类提供，子类只写行为组合");
        System.out.println("  - JUnit TestCase 基类：子类只写 testXxx，断言/初始化/清理等操作集由基类提供");
        System.out.println("  - 与模板方法模式对比：模板方法=基类写死流程骨架、子类填空；");
        System.out.println("    子类沙盒=基类只供积木、流程由子类自由组合——一个管流程，一个管工具");

        System.out.println("\n==================================================");
        System.out.println("总结：子类沙盒=基类提供 protected 操作集，子类在安全边界内自由组合出各自行为");
    }
}
