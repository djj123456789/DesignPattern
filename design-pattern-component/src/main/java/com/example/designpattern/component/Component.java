package com.example.designpattern.component;

/**
 * 【组件模式】(Component,架构类)——组件接口:实体能力的最小单元,声明统一的能力契约
 * 角色:组件(Component)抽象——所有能力组件的公共接口(约定类必须提供哪些方法的合同)
 * 类结构:被 MoveComponent/FlyComponent/ShootComponent 三个具体组件实现;由 Entity 的
 *         组件表持有,实体每帧遍历组件表逐个调用 update(entity) 驱动所有能力。
 * 设计思路:把"能力"从"实体"里拆出来,每个能力独立成组件类、各自持有各自的数据;
 *         实体只是一张组件表,能力组合 = 往表里加减条目——组合优于继承塔,能力可动态增减。
 * 适用场景:Unity 的 MonoBehaviour 组件(每个脚本组件有 Update 回调),ECS(实体-组件-系统)架构。
 * 通俗理解:组件接口就是乐高积木的"通用插孔"规格——所有积木(组件)都必须能插进同一种
 *         插孔(实现 update 方法),这样才能自由拼到同一个主体(实体)上。
 */
public interface Component {

    /**
     * 更新本组件:执行一帧能力行为(实体每帧对每个组件调用一次)
     * @param entity 宿主实体(组件可借此读取实体上其他组件的数据,如飞行组件读取移动组件的速度)
     */
    void update(Entity entity);
}
