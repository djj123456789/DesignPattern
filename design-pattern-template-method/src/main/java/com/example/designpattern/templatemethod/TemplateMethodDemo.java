package com.example.designpattern.templatemethod;

/**
 * 【模板方法模式】（模板方法＝父类把流程骨架写死、把可变步骤留空的固定套路）演示：番茄炒蛋与牛肉面共用"备菜→烹饪→调味→上菜"固定流程，
 * 子类只实现差异步骤（cookFood），并通过钩子方法（父类给的可选覆盖点，不实现也不报错）addSeasoning 按需扩展。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 AbstractCooking（抽象模板父类）与
 *         TomatoEggCooking/BeefNoodleCooking/SoupCooking（具体子类）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景：番茄炒蛋/牛肉面共用"备菜→烹饪→上菜"流程——两个子类走同一 cook()
 *          模板方法，输出流程顺序完全一致，仅差异步骤与钩子行为不同。
 * 类结构：本类为演示入口，用父类引用 AbstractCooking 指向两个具体子类并调用 cook()，
 *         体现“面向抽象编程 + 运行时多态（同一个父类引用，运行时自动表现出不同子类的行为）选择子类实现”。
 * 设计思路：把验证要点拆成"单道菜走模板流程→钩子方法对比→新增第三道菜→父类引用统一调度"逐步演示，
 *         每道菜打印固定流程输出并配行注释，让学习者对照输出理解"父类钉死流程骨架、子类只填差异步骤"。
 * 适用场景：学习模板方法模式时直接运行本类 main 方法，对照输出与注释理解固定流程骨架的复用、
 *         差异步骤的延迟实现与钩子方法的按需扩展。
 * 运行方式：java com.example.designpattern.templatemethod.TemplateMethodDemo
 * <p>
 * 【通俗理解】泡茶与冲咖啡：烧水→冲泡→倒杯流程完全一样，只有中间放什么不同——
 * 把共同流程写成固定模板，变化的步骤留给子类自己填。本类 TemplateMethodDemo 就像
 * 厨房里的“演示场”：拿着同一张菜谱流程表（AbstractCooking 的 cook 模板），先后做出
 * 西红柿炒蛋和牛肉面两道完全不同的菜——流程顺序一模一样，只有中间填入的食材和
 * 调料不同，直观展示模板方法模式“骨架复用、细节不同”的效果。
 */
public class TemplateMethodDemo {

    /**
     * 程序入口：演示模板方法模式——固定流程骨架复用、子类只填差异步骤
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 模板方法模式（TemplateMethod）演示 ==========");

        // 1. 做番茄炒蛋：走 cook() 固定流程，只覆写了 cookFood——演示"复用骨架、延迟实现差异步骤"
        System.out.println("--- 做番茄炒蛋 ---");
        AbstractCooking tomatoEgg = new TomatoEggCooking();
        tomatoEgg.cook();

        // 2. 做牛肉面：同一套流程，步骤实现不同，并覆写了调味钩子——演示"钩子方法让子类可选地参与流程"
        System.out.println("--- 做牛肉面 ---");
        AbstractCooking beefNoodle = new BeefNoodleCooking();
        beefNoodle.cook();

        // 3. 新增演示：煲汤（SoupCooking）——第三个具体子类
        // 演示特征：骨架复用、内容不同——第三道菜零成本接入：新增一个子类填上
        //         自己的步骤即可，父类模板 cook() 与既有菜品类一行不改
        System.out.println("--- 做煲汤 ---");
        AbstractCooking soup = new SoupCooking();
        soup.cook();

        // 4. 新增演示：同一个父类引用统一调度三个子类，连做三道菜
        // 演示特征：cook() 骨架始终是 备菜→烹饪→调味→上菜，四步顺序被父类钉死，
        //         但每道菜的内容完全不同——运行时多态选择子类实现，"流程固定、
        //         内容可变"一览无余
        System.out.println("--- 同一张流程表，三道菜连做（父类引用统一调度） ---");
        AbstractCooking[] dishes = {tomatoEgg, beefNoodle, soup};
        for (AbstractCooking dish : dishes) {
            dish.cook();
        }

        System.out.println("==================================================");
    }
}
