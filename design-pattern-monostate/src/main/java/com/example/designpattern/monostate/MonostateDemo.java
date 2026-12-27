package com.example.designpattern.monostate;

/**
 * 【单态模式】(Monostate，创建型变体)——演示客户端：先看普通计数器"各用各的"（变体一基准），
 * 再看单态计数器"多实例共享一份状态"（变体二），最后与单例模式逐条对比。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Counter（接口）与 NormalCounter（变体一
 *         普通计数器）、MonostateCounter（变体二单态计数器）等模式角色组装起来跑一遍。
 * 类结构：MonostateDemo 扮演编排者：变体一用普通计数器 NormalCounter，
 *         变体二用单态计数器 MonostateCounter——两者实现同一个 Counter 接口，
 *         客户端代码完全一样（透明性的直观证明），行为却完全不同。
 * 设计思路：分五步演示——(1) 普通计数器：两个实例各自独立（对照基准）；
 *         (2) 单态计数器：new 两个实例，先打印 hashCode 证明"实例确实不同"；
 *         (3) a 加 1、b 看到变化——状态共享；(4) b 再加、a 也看到——双向共享；
 *         (5) 与单例模式对比：一个实例 vs 多实例共享状态、客户端视角的透明性差异。
 * 适用场景：教学演示，直观对比"常规实例状态""单态共享状态""单例唯一实例"三种方案。
 * 运行方式：java com.example.designpattern.monostate.MonostateDemo
 * 通俗理解：看三块公告栏——普通计数器是"每块板各贴各的纸"（变体一）；
 *         单态计数器是"多块板贴同一张纸，在哪块板上写都写在同一张纸上"（变体二）；
 *         单例则是"全公司只允许挂一块板"（对比项）。
 */
public class MonostateDemo {

    /**
     * 程序入口：演示单态模式——多个实例共享同一份静态状态，并与单例对比
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 单态模式（Monostate）演示 ==========");
        System.out.println("玩法：多块公告板贴同一张纸——new 多个实例，共享同一份状态\n");

        // 1. 变体一：普通计数器——两个实例各自独立（对照基准）
        //    演示特征：常规实例状态——每 new 一个对象就多一份状态，互不影响
        System.out.println("【第一步】变体一：普通计数器（各实例各有一份状态，对照基准）");
        Counter normalA = new NormalCounter();
        Counter normalB = new NormalCounter();
        normalA.increment();
        System.out.println("  实例a 加 1 后：a = " + normalA.getCount() + "，b = " + normalB.getCount());
        System.out.println("  >> 点评：各用各的——a 加 1，b 纹丝不动（这是绝大多数类的常规行为）\n");

        // 2. 变体二：单态计数器——new 两个实例，先证明"实例确实不同"
        //    演示特征：单态允许有多个实例——hashCode 不同、引用不同，它们不是同一个对象
        //    （注意与单例的区别：单例模式下这里应该是同一个对象）
        System.out.println("【第二步】变体二：单态计数器——new 两个实例，先看实例身份");
        Counter monostateA = new MonostateCounter();
        Counter monostateB = new MonostateCounter();
        System.out.println("  实例a 与实例b 是同一个对象吗？" + (monostateA == monostateB)
                + "（hashCode: " + System.identityHashCode(monostateA) + " / "
                + System.identityHashCode(monostateB) + "）");
        System.out.println("  >> 点评：两个实例真实存在、互不相同——单态不是单例（不限制实例数量）\n");

        // 3. 单态核心：a 加 1，b 看到也变了
        //    演示特征：状态共享——所有实例读写的是同一份静态字段（属于类，不属于对象），
        //    a 加 1 后 b 读到的也是新值："多块公告板，贴的都是同一张纸"
        System.out.println("【第三步】单态核心：实例a 加 1，实例b 看到变化");
        monostateA.increment();
        System.out.println("  a.increment() 后：a.getCount() = " + monostateA.getCount()
                + "，b.getCount() = " + monostateB.getCount());
        System.out.println("  >> 点评：a 加 1，b 也看到 1——两个实例共享同一份静态状态\n");

        // 4. 双向共享：b 再加，a 也看到
        //    演示特征：共享是双向的、状态只有一份——从哪个实例进去，看到的都是同一张纸
        System.out.println("【第四步】双向共享：实例b 再加 1，实例a 也看到变化");
        monostateB.increment();
        System.out.println("  b.increment() 后：a.getCount() = " + monostateA.getCount()
                + "，b.getCount() = " + monostateB.getCount());
        System.out.println("  >> 点评：无论从 a 还是 b 进入，读写的都是同一份状态\n");

        // 5. 与单例模式对比
        //    演示特征：单态 vs 单例——目标相同（全局一份状态），手段相反
        System.out.println("【第五步】单态 vs 单例（对照设计模式 singleton 模块）");
        System.out.println("  - 单例（Singleton）：限制实例数量=1——所有引用指向同一个对象，hashCode 相同");
        System.out.println("  - 单态（Monostate）：限制实例状态=1份——多个实例 hashCode 不同，但共享同一份静态状态");
        System.out.println("  - 客户端视角：单态对客户端透明（客户端照常 new，以为各用各的，察觉不到共享）；");
        System.out.println("    单例客户端必须知道契约（只能 getInstance()，不能 new）");
        System.out.println("  - 单态优点：客户端代码不变即可把\"各用各的\"升级成\"全局共享\"，且多态/继承照常可用");
        System.out.println("  - 单态缺点：静态共享状态多线程下需自行同步；实例可 new 出多个也容易让调用方误解");
        System.out.println("  - 真实对照：各框架的全局配置对象（实例随意建、读写同一份配置）；");
        System.out.println("    JDK 的 java.util.TimeZone 默认时区（setDefault 后所有调用看到同一默认时区）");

        System.out.println("\n==================================================");
        System.out.println("总结：单态=多个实例 + 一份静态状态；单例=一个实例；两者殊途同归，透明性是单态的招牌");
    }
}
