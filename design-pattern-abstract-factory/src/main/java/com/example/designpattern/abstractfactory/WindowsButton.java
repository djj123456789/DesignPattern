package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体产品：Windows 风格按钮
 * 角色：具体产品（ConcreteProduct）
 *
 * 类结构：实现抽象产品接口 Button（接口＝约定类必须提供哪些方法的合同），属于
 * "Windows 产品族"；由同包具体工厂 WindowsWidgetFactory 的 createButton() 创建
 * （不是由客户端直接 new），与 WindowsTextField 配套构成 Windows 风格组件族，
 * 最终由演示类 AbstractFactoryDemo 以抽象接口 Button 的类型使用。
 *
 * 设计思路：Windows 平台按钮的视觉风格（直角、扁平风）被封装在本类内部，与
 * MacButton 实现同一接口、风格却完全不同——这正是抽象工厂的价值所在：客户端面向
 * 抽象接口编程，具体风格由"哪个工厂创建了它"决定，而不是由客户端硬编码决定。
 *
 * 适用场景：需要整套 Windows 风格 UI、或需要验证"切换工厂实例即可整体切换产品族"时，
 * 由 WindowsWidgetFactory 创建本类实例。
 *
 * 通俗理解：WindowsButton 就像"肯德基套餐里的汉堡"——和麦当劳的汉堡（MacButton）
 * 一样都叫"汉堡"、都实现同一个 Button 接口，但口味（风格）完全不同；只要它是从
 * WindowsWidgetFactory 这家"肯德基"点出来的，就一定是肯德基口味，绝不掺麦当劳风格。
 */
public class WindowsButton implements Button {

    /**
     * 返回 Windows 风格按钮的外观描述。
     * 与 MacButton 的返回值形成风格对比，用于直观验证"不同工厂产出不同风格"。
     *
     * @return Windows 按钮外观描述（直角、扁平风）
     */
    @Override
    public String describe() {
        return "Windows 按钮（直角、扁平风）";
    }

    /**
     * 模拟点击行为：打印"点击了 + Windows 风格外观描述"。
     * 内部复用 describe()，使输出自带风格信息，演示"具体产品自带所属产品族的标识"。
     */
    @Override
    public void click() {
        System.out.println("点击了" + describe());
    }
}
