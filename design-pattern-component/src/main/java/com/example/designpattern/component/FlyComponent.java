package com.example.designpattern.component;

/**
 * 【组件模式】(Component,架构类)——飞行组件:让实体能飞,自带高度与爬升率数据
 * 角色:具体组件(ConcreteComponent)之一
 * 类结构:实现 Component;持自身专属数据 altitude(当前高度)、climbRate(每帧爬升米数);
 *         update() 里按爬升率提升高度并打印。
 * 设计思路:飞行能力连同它的数据(高度)被完整封装在本组件内;实体只要挂上它就会飞,
 *         与是否挂了移动组件、射击组件完全无关——能力的独立性是"自由组合"的前提。
 * 适用场景:Unity 里控制飞行轨迹的脚本组件;ECS 中 FlyComponent(高度+爬升率)同类。
 * 通俗理解:飞行组件就是乐高小人的"翅膀"积木——翅膀自带翼展(爬升率)和当前飞行高度,
 *         插上翅膀的小人立刻能飞,哪怕它还有腿(移动组件)也不冲突。
 */
public class FlyComponent implements Component {

    /** 当前飞行高度(米,组件自己的数据) */
    private int altitude;

    /** 每帧爬升米数(爬升率) */
    private final int climbRate;

    /**
     * 创建飞行组件
     * @param climbRate 每帧爬升米数
     */
    public FlyComponent(int climbRate) {
        this.altitude = 0;
        this.climbRate = climbRate;
    }

    /**
     * 更新飞行:按爬升率提升高度
     * @param entity 宿主实体(本组件暂时只用它打印名字)
     */
    @Override
    public void update(Entity entity) {
        altitude += climbRate;
        System.out.println("    [飞行] 实体[" + entity.getName() + "] 爬升:高度 " + altitude + " 米");
    }
}
