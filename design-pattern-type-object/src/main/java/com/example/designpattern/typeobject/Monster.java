package com.example.designpattern.typeobject;

/**
 * 【类型对象模式】(Type Object,架构类)——怪物实例:组合一个类型对象,自身只存"个体差异"数据
 * 角色:类型使用者(Instance)——按类型对象造出来的个体
 * 类结构:持个体名(如"史莱姆A")与 MonsterType 引用,外加个体自己的当前血量;
 *         攻击力/速度/血量上限等全部行为数据都取自类型对象,自己不重复存一份。
 * 设计思路:实例与类型分离——同类怪物共享一个类型对象(类型数据只存一份,类似享元),
 *         个体只记录"我是哪一型的 + 我自己的血量";改图鉴条目(类型对象)的数值,
 *         该类型所有实例立即生效,这就是"热更新数值不用改代码"。
 * 适用场景:游戏怪物实例、按配置生成的业务对象;JDK 中每个对象都是"某个 Class(类型对象)的实例",
 *         行为定义在 Class 里,对象只持有自己的字段值。
 * 通俗理解:怪物实例 = 图鉴条目(类型)+ 出生证(个体名)+ 当前血量——"史莱姆A 是按史莱姆条目造的",
 *         它的本事(攻/速/血上限)都查图鉴,不自己随身抄一份。
 */
public class Monster {

    /** 个体名(同类怪物区分彼此用,如"史莱姆A"/"史莱姆B") */
    private final String instanceName;

    /** 类型对象引用:攻击力/速度/血量上限等行为数据全部取自它 */
    private final MonsterType type;

    /** 当前血量(个体差异数据,同类怪物各有各的) */
    private int currentHp;

    /**
     * 按图鉴条目造一只怪物
     * @param instanceName 个体名
     * @param type 图鉴条目(类型对象)
     */
    public Monster(String instanceName, MonsterType type) {
        this.instanceName = instanceName;
        this.type = type;
        this.currentHp = type.getMaxHp();   // 出生即满血:血量上限取自类型对象,个体不存
    }

    /**
     * 获取个体名
     * @return 个体名
     */
    public String getInstanceName() {
        return instanceName;
    }

    /**
     * 获取类型对象
     * @return 图鉴条目引用(同类怪物共享同一个对象)
     */
    public MonsterType getType() {
        return type;
    }

    /**
     * 获取当前血量
     * @return 当前血量
     */
    public int getCurrentHp() {
        return currentHp;
    }

    /**
     * 攻击另一只怪物:伤害值取自自身类型对象的攻击力(类型数据驱动的行为)
     * @param target 被攻击的怪物
     */
    public void attack(Monster target) {
        int damage = type.getAttack();   // 关键点:攻击力是"类型级"数据,个体不自带
        target.takeDamage(damage);
        System.out.println("  " + instanceName + "(" + type.getName() + ") 攻击 " + target.instanceName
                + "(" + target.type.getName() + "),造成 " + damage + " 点伤害,目标剩余血量 " + target.currentHp);
    }

    /**
     * 承受伤害(血量扣到 0 为止)
     * @param damage 伤害值
     */
    public void takeDamage(int damage) {
        currentHp -= damage;
        if (currentHp < 0) {
            currentHp = 0;
        }
    }

    /**
     * 个体档案文字描述(展示用:数据 = 类型对象 + 个体差异)
     * @return 形如"史莱姆A[类型 史莱姆, 血量 50/50, 攻击 10, 速度 3]"的描述
     */
    public String profile() {
        return instanceName + "[类型 " + type.getName() + ", 血量 " + currentHp + "/" + type.getMaxHp()
                + ", 攻击 " + type.getAttack() + ", 速度 " + type.getSpeed() + "]";
    }
}
