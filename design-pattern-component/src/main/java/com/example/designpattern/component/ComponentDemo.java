package com.example.designpattern.component;

/**
 * 【组件模式】(Component,架构类)——演示客户端:用不同组件组合出不同能力的实体,并与继承塔对比
 * 角色:客户端(Client)——组装实体与组件,发起统一更新循环
 * 类结构:创建三个实体(小兵/侦察机/武装直升机),分别装配移动/飞行/射击组件的不同组合,
 *         调用统一 update 循环观察能力差异;再演示运行时拆卸/装配组件(动态增减);
 *         最后用继承塔变体(InheritanceUnit/ShooterUnit/FlyerShooterUnit)对比类爆炸问题。
 * 设计思路:验收组件模式的三个核心特性——(1) 统一更新循环驱动不同组件组合,实体表现出
 *         不同能力;(2) 能力可运行时动态增减;(3) 对比继承塔:组件 3 个类拼 7 种组合,
 *         继承 7 种组合要 7 个类(类爆炸)。
 * 适用场景:教学演示;真实对照 Unity ECS(实体-组件-系统)。
 * 通俗理解:乐高拼人——同一个主体(实体),换不同组件(能跑/能飞/能开火)就有不同能力;
 *         演示就是"用同一批积木拼出三个不同本事的小人,再现场拆装积木换能力"。
 */
public class ComponentDemo {

    /**
     * 程序入口:演示组件组合、动态增减与继承塔对比
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 组件模式(Component)演示 ==========");

        // 1. 组装一个只会跑的实体(小兵):只挂移动组件
        //    演示特征:实体是空壳,装配一个组件就获得一种能力——能力与实体解耦
        System.out.println("--- 第 1 步:组装一个只会跑的实体(小兵) ---");
        Entity soldier = new Entity("小兵");
        soldier.addComponent("移动", new MoveComponent(2));
        soldier.update();
        soldier.update();
        System.out.println();

        // 2. 组装会跑会飞的实体(侦察机):两个组件一次装配,无需写任何新类
        //    演示特征:能力组合 = 组件表里加条目,实体类一行未改
        System.out.println("--- 第 2 步:组装会跑会飞的实体(侦察机)——两个组件一次装配,无需新类 ---");
        Entity scout = new Entity("侦察机");
        scout.addComponent("移动", new MoveComponent(3));
        scout.addComponent("飞行", new FlyComponent(5));
        scout.update();
        scout.update();
        System.out.println();

        // 3. 组装会跑会飞会开火的实体(武装直升机):三种能力自由组合
        //    演示特征:同一统一 update 循环,驱动不同组件组合,实体表现出不同能力
        System.out.println("--- 第 3 步:组装会跑会飞会开火的实体(武装直升机)——三种能力自由组合 ---");
        Entity gunship = new Entity("武装直升机");
        gunship.addComponent("移动", new MoveComponent(4));
        gunship.addComponent("飞行", new FlyComponent(6));
        gunship.addComponent("射击", new ShootComponent(3, 25));
        gunship.update();
        gunship.update();
        gunship.update();
        System.out.println();

        // 4. 运行时拆卸射击组件:实体立刻失去开火能力
        //    演示特征:能力可动态增减——这是继承塔(编译期写死)完全做不到的
        System.out.println("--- 第 4 步:运行时拆卸射击组件(继承塔做不到的动态增减) ---");
        gunship.removeComponent("射击");
        gunship.update();
        System.out.println();

        // 5. 给小兵临时装上飞行组件:实体类一行未改,小兵突然会飞
        //    演示特征:动态装配新能力,复用既有组件类——新增能力组合的边际成本为零
        System.out.println("--- 第 5 步:给小兵临时装上飞行组件,实体类一行未改 ---");
        soldier.addComponent("飞行", new FlyComponent(1));
        soldier.update();
        System.out.println();

        // 6. 变体二(继承塔):同样的能力组合要靠层层继承写新类
        //    演示特征:继承塔 3 层继承只覆盖 3 种组合;组件 3 个类可拼出全部 7 种组合(2^3-1)——类爆炸问题
        System.out.println("--- 第 6 步:变体二(继承塔)——同样的能力组合要靠层层继承写新类 ---");
        ShooterUnit shooterUnit = new ShooterUnit();
        shooterUnit.move();
        shooterUnit.shoot();
        FlyerShooterUnit flyerShooterUnit = new FlyerShooterUnit();
        flyerShooterUnit.move();
        flyerShooterUnit.shoot();
        flyerShooterUnit.fly();
        System.out.println("  对比: 3 种能力,组件只需 3 个类即可拼出 7 种组合(2^3 - 1)");
        System.out.println("  继承则要为每种组合写一个类(移动/移动+射击/移动+射击+飞行/移动+飞行...),");
        System.out.println("  能力越多类越多(类爆炸),且'运行时给某个单位加减能力'继承完全做不到");
        System.out.println();

        // 7. 总结与真实框架对照
        //    演示特征:模式价值一句话——用组合替代继承塔,实体能力可动态增减
        System.out.println("--- 第 7 步:总结与真实框架对照 ---");
        System.out.println("  组件模式 = 用组合替代继承塔,实体能力可动态增减");
        System.out.println("  Unity: GameObject 是空物体,能力全靠挂 MonoBehaviour 组件脚本");
        System.out.println("  ECS:   实体(纯 id)-组件(纯数据)-系统(纯逻辑)架构与本模式同源");

        System.out.println("==================================================");
    }
}
