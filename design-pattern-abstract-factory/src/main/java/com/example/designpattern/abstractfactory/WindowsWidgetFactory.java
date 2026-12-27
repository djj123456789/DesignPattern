package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体工厂：Windows 组件族
 * 角色：具体工厂（ConcreteFactory）
 *
 * 类结构：实现抽象工厂接口 WidgetFactory（接口＝约定类必须提供哪些方法的合同），
 * 负责生产"Windows 产品族"——createButton() 返回 WindowsButton、createTextField()
 * 返回 WindowsTextField，二者风格配套；由演示类 AbstractFactoryDemo 的 main 实例化
 * 并持有，客户端只以 WidgetFactory 接口类型使用它。
 *
 * 设计思路：与 MacWidgetFactory 对称存在，把"Windows 按钮必须配 Windows 文本框"的
 * 配套约束固化在工厂内部；客户端只面向抽象工厂接口编程，Mac 与 Windows 两套产品族
 * 可以整体互换，而客户端代码完全不用改——这是抽象工厂模式最核心的价值。
 *
 * 适用场景：应用需要整套 Windows 风格 UI 组件时实例化本工厂；需要切换为 Mac 风格时，
 * 仅把工厂实例替换为 MacWidgetFactory 即可，客户端代码保持不变。
 *
 * 通俗理解：WindowsWidgetFactory 就像"肯德基餐厅"——你只要说"来份套餐"，端上来的
 * 汉堡和薯条一定都是肯德基口味、自动配套；它与"麦当劳"（MacWidgetFactory）平行存在，
 * 换一家店（换一个工厂实例）就能整套切换风格，点餐方式（客户端代码）完全不变。
 */
public class WindowsWidgetFactory implements WidgetFactory {

    /**
     * 创建 Windows 风格按钮。
     * 返回类型声明为抽象产品 Button，客户端拿到的只是抽象接口，具体产品类型被屏蔽。
     *
     * @return Windows 风格按钮实例（WindowsButton）
     */
    @Override
    public Button createButton() {
        // 固定返回 WindowsButton：把"同族配套"的约束固化在工厂内部，
        // 客户端绝无可能从本工厂拿到其他风格的按钮
        return new WindowsButton();
    }

    /**
     * 创建 Windows 风格文本框。
     * 与 createButton() 配套，保证按钮与文本框同属 Windows 产品族、风格一致。
     *
     * @return Windows 风格文本框实例（WindowsTextField）
     */
    @Override
    public TextField createTextField() {
        // 固定返回 WindowsTextField：与 createButton() 产出的 WindowsButton 同族，
        // 从源头杜绝跨族混搭
        return new WindowsTextField();
    }
}
