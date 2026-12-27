package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体工厂：Linux 组件族
 * 角色：具体工厂（ConcreteFactory）
 *
 * 类结构：实现抽象工厂接口 WidgetFactory（接口＝约定类必须提供哪些方法的合同），
 * 负责生产"Linux 产品族"——createButton() 返回 LinuxButton、createTextField()
 * 返回 LinuxTextField，二者风格配套；由演示类 AbstractFactoryDemo 的 main 实例化
 * 并持有，客户端只以 WidgetFactory 接口类型使用它。
 *
 * 设计思路：作为第三个具体工厂，本类与 MacWidgetFactory/WindowsWidgetFactory 平行
 * 存在，把"Linux 按钮必须配 Linux 文本框"的配套约束固化在工厂内部；新增本类时，
 * 既有的抽象工厂接口、既有工厂与产品、乃至客户端的调用方式全部零改动——只需新增
 * 这一组类，就整体新增了一套产品族，这是抽象工厂模式"加一套产品族只需加一组类"
 * 的核心价值（开闭原则：对扩展开放、对修改关闭）。
 *
 * 适用场景：应用需要整套 Linux 风格 UI 组件时实例化本工厂；它与 Mac/Windows 工厂
 * 互为"平行工厂"，客户端切换整套产品族时只需替换工厂实例，其余代码零改动。
 *
 * 通俗理解：LinuxWidgetFactory 就像"汉堡王餐厅"——你只要说"来份套餐"，端上来的
 * 汉堡和薯条一定都是汉堡王口味、自动配套；它与"麦当劳"（MacWidgetFactory）、
 * "肯德基"（WindowsWidgetFactory）平行存在，想换口味换一家店（换一个工厂实例）
 * 即可，点餐方式（客户端代码）完全不变；新开一家店也不影响任何老店。
 */
public class LinuxWidgetFactory implements WidgetFactory {

    /**
     * 创建 Linux 风格按钮。
     * 返回类型声明为抽象产品 Button，客户端拿到的只是抽象接口，具体产品类型被屏蔽。
     *
     * @return Linux 风格按钮实例（LinuxButton）
     */
    @Override
    public Button createButton() {
        // 固定返回 LinuxButton：把"同族配套"的约束固化在工厂内部，
        // 客户端绝无可能从本工厂拿到其他风格的按钮
        return new LinuxButton();
    }

    /**
     * 创建 Linux 风格文本框。
     * 与 createButton() 配套，保证按钮与文本框同属 Linux 产品族、风格一致。
     *
     * @return Linux 风格文本框实例（LinuxTextField）
     */
    @Override
    public TextField createTextField() {
        // 固定返回 LinuxTextField：与 createButton() 产出的 LinuxButton 同族，
        // 从源头杜绝跨族混搭
        return new LinuxTextField();
    }
}
