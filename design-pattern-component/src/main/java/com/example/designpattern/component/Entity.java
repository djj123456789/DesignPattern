package com.example.designpattern.component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【组件模式】(Component,架构类)——游戏实体:只持一张组件表,自身没有任何能力行为
 * 角色:实体(Entity)——能力的容器与组装者
 * 类结构:持 Map<String,Component> 组件表(LinkedHashMap:按插入顺序迭代的哈希表,保证组件
 *         更新顺序 = 装配顺序,演示输出稳定);提供 addComponent/removeComponent/getComponent
 *         装配接口与 update() 统一驱动;被 ComponentDemo 组装出不同能力的实体。
 * 设计思路:实体自身零行为,全部能力来自组件表——"用组合替代继承塔,实体能力可动态增减";
 *         运行时增删组件即增减能力,无需改实体类、无需重编译。
 * 适用场景:Unity 的 GameObject(空物体,能力全靠挂 MonoBehaviour 组件)与 ECS 的
 *         Entity(纯 id + 组件集合)都是此思想。
 * 通俗理解:实体就是乐高小人那个"光身子"——本身什么都不会,能力全看往身上插了哪些积木组件;
 *         插上双腿积木会跑,插上翅膀积木会飞,拔掉炮管积木就不能开火。
 */
public class Entity {

    /** 实体名称(展示用) */
    private final String name;

    /** 组件表:LinkedHashMap 保证组件更新顺序 = 装配顺序,演示输出稳定 */
    private final Map<String, Component> components = new LinkedHashMap<String, Component>();

    /**
     * 创建实体(光身子,没有任何能力,能力全靠后续装配组件)
     * @param name 实体名称
     */
    public Entity(String name) {
        this.name = name;
    }

    /**
     * 获取实体名称
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 装配一个组件:给实体增加一种能力
     * @param componentName 组件名(同一实体内唯一)
     * @param component 组件实例
     */
    public void addComponent(String componentName, Component component) {
        components.put(componentName, component);
    }

    /**
     * 拆卸一个组件:运行时移除一种能力(继承做不到的"动态增减")
     * @param componentName 要移除的组件名
     */
    public void removeComponent(String componentName) {
        components.remove(componentName);
    }

    /**
     * 按名字取组件(组件间协作时使用,如飞行组件想读取移动组件的速度)
     * @param componentName 组件名
     * @return 组件实例;没装配过则返回 null
     */
    public Component getComponent(String componentName) {
        return components.get(componentName);
    }

    /**
     * 统一更新:每帧把"更新"请求逐个转发给组件表里的每个组件
     * 为什么实体做转发:实体自己没有任何能力,它只把统一的节拍(每帧一更)通知给所有挂载的组件;
     * 这就像 Unity 引擎每帧回调 GameObject 上所有脚本组件的 Update()。
     */
    public void update() {
        System.out.println("  [实体 " + name + "] 本帧更新开始,共 " + components.size() + " 个组件:");
        for (Component component : components.values()) {
            component.update(this);
        }
    }
}
