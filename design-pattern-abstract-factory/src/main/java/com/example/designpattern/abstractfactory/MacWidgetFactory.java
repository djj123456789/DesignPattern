package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体工厂：Mac 组件族
 * 角色：具体工厂（ConcreteFactory）
 *
 * 类结构：实现抽象工厂接口 WidgetFactory（接口＝约定类必须提供哪些方法的合同），
 * 负责生产"Mac 产品族"——createButton() 返回 MacButton、createTextField() 返回
 * MacTextField，二者风格配套；由演示类 AbstractFactoryDemo 的 main 实例化并持有，
 * 客户端只以 WidgetFactory 接口类型使用它。
 *
 * 设计思路：把"Mac 按钮必须配 Mac 文本框"这一配套约束固化在工厂内部——客户端只要
 * 从本工厂取组件，就永远得到风格一致的 Mac 全套 UI，不可能混入 Windows 风格；
 * 它与 WindowsWidgetFactory 互为"平行工厂"，客户端切换整套产品族时只需替换工厂实例，
 * 其余代码零改动。
 *
 * 适用场景：应用需要整套 Mac 风格 UI 组件时实例化本工厂；需要切换为 Windows 风格时，
 * 仅把工厂实例替换为 WindowsWidgetFactory 即可，客户端代码保持不变。
 *
 * 通俗理解：MacWidgetFactory 就像"麦当劳餐厅"——你只要说"来份套餐"，端上来的汉堡和
 * 薯条一定都是麦当劳口味、自动配套；想换成肯德基口味，只需换一家店（把工厂实例换成
 * WindowsWidgetFactory），你的点餐方式（客户端代码）一个字都不用改。
 */
public class MacWidgetFactory implements WidgetFactory {

    /**
     * 创建 Mac 风格按钮。
     * 返回类型声明为抽象产品 Button，客户端拿到的只是抽象接口，具体产品类型被屏蔽。
     *
     * @return Mac 风格按钮实例（MacButton）
     */
    @Override
    public Button createButton() {
        // 固定返回 MacButton：把"同族配套"的约束固化在工厂内部，
        // 客户端绝无可能从本工厂拿到其他风格的按钮
        return new MacButton();
    }

    /**
     * 创建 Mac 风格文本框。
     * 与 createButton() 配套，保证按钮与文本框同属 Mac 产品族、风格一致。
     *
     * @return Mac 风格文本框实例（MacTextField）
     */
    @Override
    public TextField createTextField() {
        // 固定返回 MacTextField：与 createButton() 产出的 MacButton 同族，
        // 从源头杜绝跨族混搭
        return new MacTextField();
    }
}
