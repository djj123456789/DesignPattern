package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体产品：Mac 风格按钮
 * 角色：具体产品（ConcreteProduct）
 *
 * 类结构：实现抽象产品接口 Button（接口＝约定类必须提供哪些方法的合同），属于
 * "Mac 产品族"；由同包具体工厂 MacWidgetFactory 的 createButton() 创建（不是由
 * 客户端直接 new），与 MacTextField 配套构成 Mac 风格组件族，最终由演示类
 * AbstractFactoryDemo 以抽象接口 Button 的类型使用。
 *
 * 设计思路：Mac 平台按钮的视觉风格（圆角、玻璃质感）被封装在本类内部，客户端只
 * 知道 Button 接口、感知不到具体风格差异；将来新增其他平台风格（如 Linux）时，只需
 * 新增一个实现类和对应工厂，既有的抽象接口与客户端代码完全不用改（开闭原则，
 * 即对扩展开放、对修改关闭）。
 *
 * 适用场景：需要整套 Mac 风格 UI、或需要验证"同一工厂产出的按钮与文本框风格一致"时，
 * 由 MacWidgetFactory 创建本类实例。
 *
 * 通俗理解：MacButton 就像"麦当劳套餐里的汉堡"——你不需要知道它是怎么做出来的，只要
 * 它是从 MacWidgetFactory 这家"麦当劳"点出来的，就一定是麦当劳口味，而且一定和同店
 * 的薯条（MacTextField）配套成一套，绝不会混进"肯德基"（WindowsWidgetFactory）的薯条。
 */
public class MacButton implements Button {

    /**
     * 返回 Mac 风格按钮的外观描述。
     * 与 WindowsButton 的返回值形成风格对比，用于直观验证"不同工厂产出不同风格"。
     *
     * @return Mac 按钮外观描述（圆角、玻璃质感）
     */
    @Override
    public String describe() {
        return "Mac 按钮（圆角、玻璃质感）";
    }

    /**
     * 模拟点击行为：打印"点击了 + Mac 风格外观描述"。
     * 内部复用 describe()，使输出自带风格信息，演示"具体产品自带所属产品族的标识"。
     */
    @Override
    public void click() {
        System.out.println("点击了" + describe());
    }
}
