package com.example.designpattern.templatemethod;

/**
 * 【模板方法模式】（Template Method，行为型；模板方法＝父类把流程骨架写死、把可变步骤留空的固定套路）——抽象模板类：做菜，固定烹饪流程骨架并延迟差异步骤
 * <p>
 * 意图：定义一个操作中的算法骨架，将一些步骤延迟到子类实现，
 *      使子类可以不改变算法结构而重新定义某些步骤。
 * 角色：抽象模板类（AbstractClass），模板方法模式两大角色之一。
 * 类结构：被具体子类 TomatoEggCooking/BeefNoodleCooking 继承（继承＝子类自动获得父类的属性和方法）；
 *         cook() 是 final 模板方法（final 方法＝不允许子类改写的方法），按固定顺序调用 prepare→cookFood→addSeasoning→serve；
 *         cookFood 为抽象方法（只声明不实现、强制子类自己填写的方法）强制子类实现，prepare/serve 提供默认实现，addSeasoning 是钩子方法（父类给的可选覆盖点，不实现也不报错）。
 * 设计思路：把算法的"骨架"上收到父类并声明为 final 防止被改写，
 *         把"变化点"下沉为抽象方法/钩子方法留给子类，
 *         解决多子类中流程代码重复、流程顺序被随意改动的痛点，实现复用骨架、延迟实现。
 * 适用场景：做菜、冲饮品、报表导出、框架初始化流程等"流程固定、步骤可变"的场景。
 * Spring 对照：JdbcTemplate 固定"获取连接→执行 SQL→行映射"流程，只把每行的
 *             映射回调（RowMapper）留给调用方实现；
 *             AbstractApplicationContext.refresh() 同样是模板方法，
 *             固定容器刷新流程骨架，由子类通过钩子方法扩展。
 * <p>
 * 【通俗理解】泡茶与冲咖啡：烧水→冲泡→倒杯流程完全一样，只有中间放什么不同——
 * 把共同流程写成固定模板，变化的步骤留给子类自己填。本类 AbstractCooking 就是那张
 * 写好的“菜谱流程表”：备菜→烹饪→调味→上菜四个步骤的顺序被钉死（cook 方法还加了
 * final 锁，防止子类打乱流程），其中“烹饪”（cookFood）和“调味”（addSeasoning）两栏
 * 留空，具体做什么菜、放什么调料由子类自己填；“备菜”“上菜”这类所有菜都一样的步骤，
 * 流程表里直接写好默认做法，子类照着表做就能出菜、无需重复编写。
 */
public abstract class AbstractCooking {

    /**
     * 模板方法：固定烹饪流程（final 防止子类改变骨架）
     * 备菜 → 烹饪 → 调味（钩子）→ 上菜
     */
    public final void cook() { // final：防止子类改写、打乱固定流程骨架（步骤顺序由父类钉死）
        prepare();       // 第一步：备菜（默认实现，子类可覆写）
        cookFood();      // 第二步：烹饪（抽象方法，子类必须实现差异步骤）
        addSeasoning();  // 第三步：调味（钩子方法，默认空实现）
        serve();         // 第四步：上菜（默认实现）
    }

    /**
     * 第一步：备菜（默认实现，子类可按需覆写；公共步骤复用父类代码避免重复）
     */
    protected void prepare() {
        System.out.println("  备菜：清洗、切好食材");
    }

    /**
     * 第二步：烹饪（抽象方法：每种菜做法不同，必须由子类实现——延迟到子类的差异步骤）
     */
    protected abstract void cookFood();

    /**
     * 第三步：调味（钩子方法：默认不放任何调料，子类按需覆写）
     * 钩子方法让子类可选地参与模板流程，而不破坏算法骨架
     */
    protected void addSeasoning() {
    }

    /**
     * 第四步：上菜（默认实现，所有菜品共用的收尾步骤）
     */
    protected void serve() {
        System.out.println("  上菜：装盘端上餐桌\n");
    }
}
