package com.example.designpattern.typeobject;

/**
 * 【类型对象模式】(Type Object,架构类)——变体二(继承式)基类:怪物抽象基类,数值由子类写死
 * 角色:反例基类(Base Monster)——继承式"类型 = 代码"的根
 * 类结构:定义怪物共有的名字/生命/攻击/速度与攻击行为;SlimeMonster/DragonMonster
 *         继承它并在构造器里写死各自数值。
 * 设计思路:反例演示继承式"类型 = 代码"的代价:每加一种怪物写一个子类、重新编译、
 *         重新发版;怪物种类 × 变种组合一多,类就爆炸;且调整数值(如削弱史莱姆攻击力)
 *         必须改代码重编译——而类型对象只需改图鉴表里的一条数据,运行期就能热更新。
 * 适用场景:仅教学对比;怪物种类固定且极少变化时,继承式也勉强可用。
 * 通俗理解:继承式就是把每种怪物都单独"开模定制"——每来一种新怪就重开一套模具(写一个类),
 *         数值(材料配比)焊死在模具里,想微调必须重新开模。
 */
public abstract class MonsterBase {

    /** 怪物名(个体名,构造时给定) */
    private final String name;

    /** 生命值上限(数值写死在子类里) */
    private final int maxHp;

    /** 攻击力(数值写死在子类里) */
    private final int attack;

    /** 速度(数值写死在子类里) */
    private final int speed;

    /** 当前血量 */
    private int currentHp;

    /**
     * 构造怪物(数值由子类在构造器里写死传入)
     * @param name 个体名
     * @param maxHp 生命值上限
     * @param attack 攻击力
     * @param speed 速度
     */
    public MonsterBase(String name, int maxHp, int attack, int speed) {
        this.name = name;
        this.maxHp = maxHp;
        this.attack = attack;
        this.speed = speed;
        this.currentHp = maxHp;
    }

    /**
     * 攻击另一只怪物(数值全部来自本类写死的字段)
     * @param target 被攻击的怪物
     */
    public void attack(MonsterBase target) {
        target.currentHp -= attack;
        System.out.println("  [继承式] " + name + " 攻击 " + target.name + ",造成 " + attack
                + " 伤害,目标剩余 " + target.currentHp);
    }

    /**
     * 档案文字描述(展示用)
     * @return 形如"史莱姆X[生命 50, 攻击 10, 速度 3]"的描述
     */
    public String profile() {
        return name + "[生命 " + maxHp + ", 攻击 " + attack + ", 速度 " + speed + "]";
    }
}
