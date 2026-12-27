package com.example.designpattern.subclasssandbox;

/**
 * 【子类沙盒模式】(Subclass Sandbox，游戏编程类)——冲天起跳技能：只用基类积木搭出的第一件作品
 * 意图：演示子类只通过沙盒操作集组合行为——技能的全部动作都来自基类的三块积木，
 *      不 new 任何系统类、不碰任何系统状态。
 * 角色：具体子类（Concrete Subclass，技能一）——沙盒里的"玩家"，拿积木搭作品。
 * 类结构：继承 SuperPower，只覆写 activate()：moveForward → spawnParticles →
 *         playSound 三步组合出自己的技能；与 FlameDash 构成两种组合方式对照，
 *         被 SubclassSandboxDemo 演示。
 * 设计思路：子类代码里没有一行"系统实现"——冲刺怎么跑的、粒子怎么喷的、音效怎么放的，
 *         子类统统不知道也不该知道；它只决定"用哪几块积木、按什么顺序搭"。
 *         这正是子类沙盒与模板方法的分野：模板方法由基类定流程（骨架固定），
 *         子类沙盒由子类定流程（基类只供积木，随便搭）。
 * 适用场景（真实框架对照）：游戏里每个技能/角色行为都是一个这样的子类——
 *         Unity 中继承 MonoBehaviour 的脚本类，只调引擎提供的操作组合自己的逻辑。
 * 通俗理解：图纸 A——用盒里的积木搭"火箭人"：先装推进器（moveForward）、
 *         再装喷射火焰件（spawnParticles）、最后装喇叭（playSound），按图纸顺序拼好即成品。
 */
public class SkyLaunch extends SuperPower {

    /**
     * 技能流程（子类自己的组合）：冲刺起跳 → 粒子推进 → 音效收尾
     */
    @Override
    public void activate() {
        System.out.println("  [冲天起跳] 技能发动！");
        moveForward();      // 积木1：先冲刺蓄力
        spawnParticles();   // 积木2：再迸发粒子推进升空（消耗 1 点能量）
        playSound();        // 积木3：音效收尾
        System.out.println("  [冲天起跳] 腾空而起！（组合完成，剩余能量 " + getEnergy() + " 点）");
    }
}
