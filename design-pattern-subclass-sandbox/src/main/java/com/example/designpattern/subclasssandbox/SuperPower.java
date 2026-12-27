package com.example.designpattern.subclasssandbox;

/**
 * 【子类沙盒模式】(Subclass Sandbox，游戏编程类)——技能基类（沙盒）：给子类一盒固定积木，子类只许拿盒里的
 * 意图：把"与系统打交道的全部复杂操作"封装成一组 protected（受保护：子类可用、外界不可见）
 *      方法，子类只通过这组操作组合出自己的行为——既让子类写起来简单，
 *      又划死了子类能碰的范围（沙盒边界：基类圈定的一块安全玩耍区）。
 * 角色：沙盒基类（Sandbox Base Class）——模式的核心角色，操作集的提供者与系统边界的守护者。
 * 类结构：提供三个 protected 操作（积木）：moveForward() 移动、playSound() 播放音效、
 *         spawnParticles() 生成粒子；声明 abstract activate()（子类必须实现的技能入口）；
 *         内部用 private energy（私有能量预算）演示"系统状态被子类摸不到"——子类只能
 *         通过沙盒操作间接消耗它；被 SkyLaunch/FlameDash 继承、被 SubclassSandboxDemo 演示。
 * 设计思路：继承在这里不是为复用某个方法，而是为"圈定活动范围"——基类既给工具
 *         （操作集），又当围墙（私有状态 + 只开放三个口子）。子类只能在墙内搭积木，
 *         搭歪了也翻不出墙；系统其余部分（粒子引擎、音效设备）被基类挡在身后。
 * 适用场景（真实框架对照）：游戏引擎的 Actor 基类（Unity 的 MonoBehaviour 提供
 *         transform/Rigidbody 等操作，脚本只许通过这些口子驱动角色）、
 *         JUnit 的 TestCase 基类（子类只写 testXxx 方法，断言/生命周期由基类操作集提供）、
 *         Spring 的 AbstractController（模板方法+一组可供子类调用的辅助操作）。
 * 通俗理解：乐高图纸——基类发给每个子类同一盒固定积木（操作集），子类只能拿盒里的
 *         积木搭自己的作品（组合出技能）；盒子外面还有一屋子别的零件（系统其余部分），
 *         图纸上写明：只许用盒里的。
 */
public abstract class SuperPower {

    /** 私有能量预算：模拟"系统内部状态"——private 让子类想摸也摸不到，只能靠沙盒操作间接消耗 */
    private int energy = 3;

    /**
     * 沙盒操作之一（积木1）：向前冲刺——子类可随意调用，但实现与系统细节全部封装在基类里
     */
    protected void moveForward() {
        System.out.println("    [沙盒操作] 向前冲刺一段距离");
    }

    /**
     * 沙盒操作之二（积木2）：播放技能音效——子类调用即可，音效设备等系统细节子类一概不知
     */
    protected void playSound() {
        System.out.println("    [沙盒操作] 播放技能音效（呼啸声）");
    }

    /**
     * 沙盒操作之三（积木3）：迸发粒子特效——每用一次消耗 1 点私有能量，用完即止
     * 为什么能量要 private：演示沙盒边界——子类只能"用积木"，不能"改规则"；
     *         能量预算藏在基类私有区，子类想绕过预算直接刷粒子，连门都找不到。
     */
    protected void spawnParticles() {
        if (energy <= 0) {
            // 沙盒边界的保护生效：超预算的请求被基类拦截，子类改不了这条规则
            System.out.println("    [沙盒操作] 粒子生成被拒（能量预算耗尽——基类的私有规则在保护系统）");
            return;
        }
        energy--;
        System.out.println("    [沙盒操作] 迸发粒子特效（消耗 1 点能量，剩余 " + energy + " 点）");
    }

    /**
     * 查看剩余能量（供演示输出用；protected：只有子类和同包可见，外界仍摸不到）
     *
     * @return 剩余能量点数
     */
    protected int getEnergy() {
        return energy;
    }

    /**
     * 技能入口（子类必须实现）：每个子类在这里用沙盒积木搭出自己的技能流程
     */
    public abstract void activate();
}
