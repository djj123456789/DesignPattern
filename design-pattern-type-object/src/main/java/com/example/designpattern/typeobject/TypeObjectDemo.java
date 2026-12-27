package com.example.designpattern.typeobject;

/**
 * 【类型对象模式】(Type Object,架构类)——演示客户端:按图鉴造怪、运行时新增类型与热更新数值,并与继承式对比
 * 角色:客户端(Client)——操作图鉴表、创建怪物实例并发动战斗
 * 类结构:使用 MonsterTypeRegistry(图鉴表)与 Monster(实例);演示共享类型对象、
 *         运行时 register 新类型、setAttack 热更新;最后用继承式变体
 *         (MonsterBase/SlimeMonster/DragonMonster)对比"类型 = 代码"的代价。
 * 设计思路:验收类型对象模式的三个核心特性——(1) 按类型批量创建怪物,类型数据只存一份;
 *         (2) 新增类型只需 register 一条数据,不用写新类;(3) 改图鉴数值,该类型所有实例立即生效。
 * 适用场景:教学演示;真实对照数据库配置驱动与 JDK 的 Class 对象(Class 本身就是类型对象)。
 * 通俗理解:怪物图鉴演示——不每种怪物写一个类,而是图鉴表里配数据,一个怪物类按图鉴数据实例化;
 *         加新怪=图鉴贴一页,改数值=涂改图鉴,全世界的该种怪物立刻跟着变。
 */
public class TypeObjectDemo {

    /**
     * 程序入口:演示图鉴造怪、运行时新增类型、热更新数值与继承式对比
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 类型对象模式(Type Object)演示 ==========");

        // 1. 查看预置图鉴:三种怪物只是三条数据,不是三个类
        //    演示特征:"类型"被做成了数据(图鉴条目),而非代码(类)
        System.out.println("--- 第 1 步:查看预置的怪物图鉴(类型是数据,不是代码) ---");
        MonsterTypeRegistry registry = new MonsterTypeRegistry();
        for (MonsterType type : registry.listAll()) {
            System.out.println("  图鉴条目: " + type);
        }
        System.out.println();

        // 2. 按图鉴批量创建怪物实例:同类共享同一个类型对象
        //    演示特征:一个 Monster 类 + 不同图鉴条目 = 不同怪物;类型数据只存一份(类似享元)
        System.out.println("--- 第 2 步:按图鉴条目批量创建怪物实例 ---");
        Monster slimeA = new Monster("史莱姆A", registry.findByName("史莱姆"));
        Monster slimeB = new Monster("史莱姆B", registry.findByName("史莱姆"));
        Monster dragon = new Monster("巨龙BOSS", registry.findByName("巨龙"));
        System.out.println("  " + slimeA.profile());
        System.out.println("  " + slimeB.profile());
        System.out.println("  " + dragon.profile());
        System.out.println("  同类怪物共享同一类型对象? " + (slimeA.getType() == slimeB.getType()) + " (类型数据只存一份)");
        System.out.println();

        // 3. 战斗演示:伤害值全部取自类型对象
        //    演示特征:攻击力是"类型级"数据,个体不自带——行为由数据驱动
        System.out.println("--- 第 3 步:战斗演示(伤害值全部取自类型对象) ---");
        slimeA.attack(slimeB);
        dragon.attack(slimeA);
        System.out.println();

        // 4. 运行时新增类型(幽灵):只登记一条数据,不用写 GhostMonster 类
        //    演示特征:新增类型无需改代码——类型对象模式的核心价值
        System.out.println("--- 第 4 步:运行时新增类型(幽灵)——只登记一条数据,不用写新类 ---");
        registry.register(new MonsterType("幽灵", 80, 25, 6));
        Monster ghost = new Monster("幽灵甲", registry.findByName("幽灵"));
        System.out.println("  " + ghost.profile());
        ghost.attack(slimeB);
        System.out.println();

        // 5. 热更新数值:改图鉴一条数据,该类型所有实例立即生效
        //    演示特征:所有史莱姆共享同一个类型对象,改数据即改全局——策划调平衡不用改代码
        System.out.println("--- 第 5 步:热更新数值——改图鉴一条数据,该类型所有实例立即生效 ---");
        registry.findByName("史莱姆").setAttack(25);
        slimeB.attack(dragon);
        System.out.println("  原因:所有史莱姆实例共享同一个类型对象,类型是数据,改数据即改全局");
        System.out.println();

        // 6. 变体二(继承式):每种怪物一个类,数值写死在代码里
        //    演示特征:对比继承式"类型 = 代码"的代价——新增类型要写类、调数值要改代码重编译
        System.out.println("--- 第 6 步:变体二(继承式)——每种怪物一个类,数值写死在代码里 ---");
        SlimeMonster inheritSlime = new SlimeMonster("史莱姆X");
        DragonMonster inheritDragon = new DragonMonster("巨龙Y");
        System.out.println("  " + inheritSlime.profile());
        System.out.println("  " + inheritDragon.profile());
        System.out.println("  想再新增'骷髅王'? 继承式要写 SkeletonKingMonster 类并重新编译;");
        System.out.println("  类型对象式只需 registry.register(new MonsterType(...)) 一行");
        System.out.println("  想削弱所有史莱姆? 继承式改代码重编译,类型对象式改一条图鉴数据");
        System.out.println();

        // 7. 总结与真实框架对照
        //    演示特征:模式价值一句话——把"类型"做成数据而非代码,新增类型无需改代码
        System.out.println("--- 第 7 步:总结与真实框架对照 ---");
        System.out.println("  类型对象 = 把'类型'做成数据而非代码,新增类型无需改代码");
        System.out.println("  数据库配置驱动: 一张配置表 = 一种类型,策划改数值不用碰代码");
        System.out.println("  JDK 的 Class 对象本身就是类型对象: String.class 用元数据描述'字符串'这类对象的共性");

        System.out.println("==================================================");
    }
}
