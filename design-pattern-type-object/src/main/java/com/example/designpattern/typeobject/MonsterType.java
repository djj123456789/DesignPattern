package com.example.designpattern.typeobject;

/**
 * 【类型对象模式】(Type Object,架构类)——怪物类型:一张"图鉴条目",用纯数据描述一类怪物的特征
 * 角色:类型对象(Type Object)——把"类型"做成数据而非代码
 * 类结构:只含名称/生命值/攻击力/速度等数据字段与读写方法,不含任何行为逻辑;
 *         被 MonsterTypeRegistry(图鉴表)集中管理,被 Monster(怪物实例)组合引用。
 * 设计思路:如果每种怪物写一个类(继承式),新增类型必须写代码、重新编译、重新发版;
 *         类型对象把"类型"降级成一份数据——图鉴表里多登记一条记录就等于多了一种新怪物,
 *         策划(非程序员)改数值表就能调平衡,这就是数据驱动设计(把易变的内容放进数据而非代码)。
 * 适用场景:数据库配置驱动的业务(一张配置表 = 一种类型);JDK 的 Class 对象本身就是类型对象——
 *         String.class 用元数据描述"字符串"这一类对象的所有共性,每个字符串实例都引用它。
 * 通俗理解:怪物图鉴——图鉴上一个条目(类型对象)描述一种怪物长什么样、多强;
 *         野外的每只怪物(实例)只是"按图鉴条目造出来的个体"。
 */
public class MonsterType {

    /** 类型名 */
    private String name;

    /** 生命值上限 */
    private int maxHp;

    /** 攻击力 */
    private int attack;

    /** 速度 */
    private int speed;

    /**
     * 创建一条图鉴条目
     * @param name 类型名
     * @param maxHp 生命值上限
     * @param attack 攻击力
     * @param speed 速度
     */
    public MonsterType(String name, int maxHp, int attack, int speed) {
        this.name = name;
        this.maxHp = maxHp;
        this.attack = attack;
        this.speed = speed;
    }

    /**
     * 获取类型名
     * @return 类型名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取生命值上限
     * @return 生命值上限
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * 获取攻击力
     * @return 攻击力
     */
    public int getAttack() {
        return attack;
    }

    /**
     * 获取速度
     * @return 速度
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * 修改攻击力(热更新数值:策划调平衡只改数据,不用改代码、不用重新编译)
     * @param attack 新的攻击力
     */
    public void setAttack(int attack) {
        this.attack = attack;
    }

    /**
     * 图鉴条目的文字描述(展示用)
     * @return 形如"史莱姆[生命 50, 攻击 10, 速度 3]"的描述
     */
    @Override
    public String toString() {
        return name + "[生命 " + maxHp + ", 攻击 " + attack + ", 速度 " + speed + "]";
    }
}
