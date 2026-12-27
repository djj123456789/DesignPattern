package com.example.designpattern.typeobject;

/**
 * 【类型对象模式】(Type Object,架构类)——变体二(继承式)巨龙类:每种怪物写一个类,数值写死在代码里
 * 角色:反例子类之二
 * 类结构:继承 MonsterBase,在构造器里写死巨龙的数值;与 SlimeMonster 平级——
 *         每种怪物一个子类,怪物种类越多子类越多(与组件模式演示的类爆炸同理)。
 * 设计思路:反例演示:对比之下,类型对象模式里"巨龙"只是图鉴表里的一条数据
 *         register(new MonsterType("巨龙", 500, 80, 12)),新增、调数值都不动代码。
 * 适用场景:仅教学对比。
 * 通俗理解:巨龙子类就是"巨龙专属模具"——与史莱姆模具并行排开,来一种新怪开一套新模;
 *         类型对象模式则是"通用模具 + 一张配比表",配比表里多写一行就是新怪物。
 */
public class DragonMonster extends MonsterBase {

    /**
     * 创建一只巨龙(数值写死在子类里:生命 500 / 攻击 80 / 速度 12)
     * @param name 个体名
     */
    public DragonMonster(String name) {
        super(name, 500, 80, 12);
    }
}
