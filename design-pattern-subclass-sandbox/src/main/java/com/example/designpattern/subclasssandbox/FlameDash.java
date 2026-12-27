package com.example.designpattern.subclasssandbox;

/**
 * 【子类沙盒模式】(Subclass Sandbox，游戏编程类)——烈焰冲锋技能：同一盒积木、不同图纸的第二件作品
 * 意图：演示"同一操作集可以组合出完全不同的技能"——与冲天起跳用同样的三块积木，
 *      只是顺序与用量不同，行为就截然不同。
 * 角色：具体子类（Concrete Subclass，技能二）——沙盒里的另一位玩家。
 * 类结构：继承 SuperPower，只覆写 activate()：playSound → moveForward 两次 →
 *         spawnParticles 的组合；与 SkyLaunch 构成两种组合方式对照，被 SubclassSandboxDemo 演示。
 * 设计思路：两个子类零重复的"系统代码"（那部分全在基类），差异只存在于"积木的
 *         排列组合"——这就是子类沙盒让行为定义变得像搭积木一样便宜的原因；
 *         子类之间互不感知、地位平等，加第三个技能也只是再写一张图纸。
 * 适用场景（真实框架对照）：游戏引擎中同类技能的不同变体——同一 Actor 基类、
 *         同一组引擎 API，不同子类脚本写出截然不同的角色行为。
 * 通俗理解：图纸 B——还是那盒积木，这次搭"火焰战车"：先装喇叭（playSound）、
 *         再连装两节推进器（moveForward 两次）、最后装火焰喷射件（spawnParticles），
 *         同一个盒子，另一件作品。
 */
public class FlameDash extends SuperPower {

    /**
     * 技能流程（子类自己的组合，与冲天起跳顺序/用量不同）：先声夺人 → 两段冲锋 → 粒子收尾
     */
    @Override
    public void activate() {
        System.out.println("  [烈焰冲锋] 技能发动！");
        playSound();        // 积木3：先声夺人
        moveForward();      // 积木1：第一段冲锋
        moveForward();      // 积木1：第二段冲锋（同一块积木可重复使用）
        spawnParticles();   // 积木2：烈焰粒子收尾（消耗 1 点能量）
        System.out.println("  [烈焰冲锋] 一路火光带闪电！（组合完成，剩余能量 " + getEnergy() + " 点）");
    }
}
