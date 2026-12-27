package com.example.designpattern.roleobject;

/**
 * 【角色对象模式】（Role Object，架构类）——变体对比反例：上帝类（把所有领域方法堆进一个类的大杂烩）
 * 意图：本类专门用来对比——不用角色对象模式时，所有领域行为（借书、还书、投资、赎回……）全堆在客户类里。
 * 角色：对比反例（Monolithic Customer，俗称上帝类/God Object）——角色对象模式要消灭的“类爆炸”反面教材。
 * 类结构：一个类里同时塞进借书/投资等互不相干的行为；由 RoleObjectDemo 场景一创建演示。
 * 设计思路：业务一扩展（客户还要健身、还要听课），这个类就得不断加方法、不断被修改（违反开闭原则：
 *         对扩展开放、对修改关闭）；所有场景的代码互相纠缠，改借书逻辑可能误伤投资逻辑；测试、复用都困难。
 *         角色对象模式的做法：借书行为放 BorrowerRole、投资行为放 InvestorRole，新增场景只加新角色类，核心不动。
 * 适用场景：教学对比——演示“一个类堆砌所有领域方法”的坏味道（坏味道：代码看着能跑、但结构糟糕、难维护的信号）。
 * 通俗理解：一个人把所有家当都堆在客厅里（一个类装所有方法）——找东西费劲，加东西更费劲；
 *         角色对象模式则像分房间收纳（每种行为一个角色类），各归其位。
 */
public class MonolithicCustomer {

    /** 客户姓名 */
    private final String name;

    /**
     * 创建上帝类客户
     * @param name 客户姓名
     */
    public MonolithicCustomer(String name) {
        this.name = name;
    }

    /**
     * 借书（图书馆场景的行为，却堆在客户类里）
     * @param bookName 书名
     */
    public void borrowBook(String bookName) {
        System.out.println("  [上帝类客户] " + name + " 借阅《" + bookName + "》");
    }

    /**
     * 投资（证券场景的行为，也堆在同一个类里）
     * @param amount 金额（元）
     */
    public void invest(double amount) {
        System.out.println("  [上帝类客户] " + name + " 投资 " + amount + " 元");
    }

    // 痛点说明：以后客户还要“健身”“听课”“买保险”……这个类将不断膨胀，所有场景的方法越堆越多，
    //         任何场景的改动都要动这个类——这正是角色对象模式要解决的“类爆炸”问题
}
