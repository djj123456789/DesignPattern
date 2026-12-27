package com.example.designpattern.templatemethod;

/**
 * 【模板方法模式】（Template Method，行为型；模板方法＝父类把流程骨架写死、把可变步骤留空的固定套路）——具体子类：牛肉面，实现差异步骤并覆写钩子方法扩展
 * <p>
 * 意图：定义一个操作中的算法骨架，将一些步骤延迟到子类实现，
 *      使子类可以不改变算法结构而重新定义某些步骤。
 * 角色：具体子类（ConcreteClass），模板方法模式两大角色之一。
 * 类结构：继承（继承＝子类自动获得父类的属性和方法）AbstractCooking，由演示类 TemplateMethodDemo 通过父类引用调用 cook()；
 *         覆写抽象方法（只声明不实现、强制子类自己填写的方法）cookFood()（差异步骤）和钩子方法（父类给的可选覆盖点，不实现也不报错）addSeasoning()（按需扩展），
 *         备菜/上菜复用父类默认实现。
 * 设计思路：与番茄炒蛋对比，展示钩子方法的威力——不改变 cook() 骨架，
 *         可选地插入自己的步骤，实现"框架固定、扩展灵活"。
 * 适用场景：与父类流程一致但需要在流程中额外插入自定义步骤的菜品制作。
 * 说明：只实现差异步骤 cookFood，并覆写调味钩子 addSeasoning 按需扩展。
 * <p>
 * 【通俗理解】泡茶与冲咖啡：烧水→冲泡→倒杯流程完全一样，只有中间放什么不同——
 * 把共同流程写成固定模板，变化的步骤留给子类自己填。本类 BeefNoodleCooking 就是
 * “牛肉面”这道具体的菜：在菜谱流程表（父类 cook 模板）的“烹饪”一栏填上牛肉炖汤、
 * 下面条煮熟（覆写抽象方法 cookFood）；与番茄炒蛋不同，它连“调味”一栏也填了
 * （覆写钩子方法 addSeasoning，加辣椒油、撒香菜）——同一张流程表，哪些栏填、
 * 哪些栏留空，全由菜品自己决定。
 */
public class BeefNoodleCooking extends AbstractCooking {

    /**
     * 覆写抽象差异步骤：牛肉面的烹饪做法
     */
    @Override
    protected void cookFood() {
        // 只实现差异步骤：牛肉面的做法——骨架与公共步骤全部由父类提供
        System.out.println("  烹饪：牛肉炖汤，下面条煮熟");
    }

    /**
     * 覆写钩子方法：牛肉面按需扩展调味步骤（番茄炒蛋不覆写，则使用父类空实现）
     */
    @Override
    protected void addSeasoning() {
        // 覆写钩子方法：牛肉面加辣油与香菜——子类可选地参与模板流程
        System.out.println("  调味：加辣椒油、撒香菜");
    }
}
