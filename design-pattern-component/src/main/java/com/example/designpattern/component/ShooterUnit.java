package com.example.designpattern.component;

/**
 * 【组件模式】(Component,架构类)——变体二(继承塔)第二层:会移动 + 会射击的单位
 * 角色:反例子类之一
 * 类结构:继承 InheritanceUnit 叠加射击能力——想拥有"移动+射击"组合就必须新写这个类;
 *         同理"移动+飞行"又要再写一个类——每种能力组合一个类,组合越多类越多(类爆炸)。
 * 设计思路:反例演示:继承塔里新增组合 = 新增类 = 改代码、重新编译、重新发版;
 *         对比组件模式:3 个组件类能拼出全部 7 种组合,加第 4 种能力只加 1 个组件类;
 *         且继承塔里的能力是"写死"的,无法运行时给某个单位摘掉射击能力。
 * 适用场景:仅教学对比。
 * 通俗理解:这就是套餐制——"移动+射击套餐"单独一个类,想要"移动+飞行套餐"?
 *         对不起,那要再开一家店(再写一个类)。
 */
public class ShooterUnit extends InheritanceUnit {

    /** 剩余弹药(散落在子类里) */
    private int ammo = 3;

    /**
     * 射击能力:有弹药就开火一次
     */
    public void shoot() {
        if (ammo > 0) {
            ammo--;
            System.out.println("  [继承式] 单位开火!剩余弹药 " + ammo);
        } else {
            System.out.println("  [继承式] 弹药耗尽,无法开火");
        }
    }
}
