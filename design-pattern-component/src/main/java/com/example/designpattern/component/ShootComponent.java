package com.example.designpattern.component;

/**
 * 【组件模式】(Component,架构类)——射击组件:让实体能开火,自带弹药与伤害数据
 * 角色:具体组件(ConcreteComponent)之一
 * 类结构:实现 Component;持自身专属数据 ammo(剩余弹药)、damage(每发伤害);
 *         update() 里有弹药就开火(弹药减一),没弹药打印提示。
 * 设计思路:射击能力与它的弹药库存被完整封装在本组件内——弹药用完只影响本组件,
 *         实体的其他能力照常运转;运行时摘掉本组件,实体立刻失去开火能力(动态增减)。
 * 适用场景:Unity 里武器系统的脚本组件;ECS 中 GunComponent(弹药+伤害)同类。
 * 通俗理解:射击组件就是乐高小人的"炮管"积木——炮管自带弹药箱(弹药数)和口径(伤害),
 *         插上就能开火,打完弹药炮管就哑火,拔掉炮管就不能开火。
 */
public class ShootComponent implements Component {

    /** 剩余弹药(组件自己的数据) */
    private int ammo;

    /** 每发子弹的伤害 */
    private final int damage;

    /**
     * 创建射击组件
     * @param ammo 初始弹药数
     * @param damage 每发伤害
     */
    public ShootComponent(int ammo, int damage) {
        this.ammo = ammo;
        this.damage = damage;
    }

    /**
     * 更新射击:有弹药就开火一次(弹药减一),没弹药打印提示
     * @param entity 宿主实体(本组件暂时只用它打印名字)
     */
    @Override
    public void update(Entity entity) {
        if (ammo > 0) {
            ammo--;
            System.out.println("    [射击] 实体[" + entity.getName() + "] 开火!剩余弹药 " + ammo + ",伤害 " + damage);
        } else {
            System.out.println("    [射击] 实体[" + entity.getName() + "] 弹药耗尽,无法开火");
        }
    }
}
