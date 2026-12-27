package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——抽象产品：按钮
 * 意图：提供一个创建一系列相关或相互依赖对象的接口，而无需指定它们的具体类。
 * 角色：抽象产品（AbstractProduct）
 *
 * 类结构：Button 是"按钮"产品族的抽象产品接口（AbstractProductA），与抽象产品
 * TextField 同属一套 UI 产品族；它由抽象工厂 WidgetFactory 的 createButton() 统一创建，
 * 由具体产品类（MacButton/WindowsButton）实现，由具体工厂（MacWidgetFactory/
 * WindowsWidgetFactory）负责实例化，最终由演示类 AbstractFactoryDemo 以抽象接口类型使用。
 *
 * 设计思路：按钮的外观与交互风格随操作系统而异（Mac 圆角玻璃质感、Windows 直角扁平风），
 * 若调用方直接 new 具体按钮类，就会与某个平台硬绑定，还可能把 Mac 按钮与 Windows 文本框
 * 混搭在一起。因此将按钮抽象为接口、交给抽象工厂按"族"统一创建：同一工厂产出的按钮与
 * 文本框风格必然一致，调用方只面向 Button 接口编程，切换整套产品族只需换一个工厂实例。
 * 区别于工厂方法：工厂方法只创建"一个产品"，抽象工厂创建的则是"一族相关产品"。
 *
 * 适用场景：跨平台 UI 组件库、主题/皮肤系统等需要"成套创建相关产品、并保证同族产品
 * 风格一致"的场合；当调用方希望与具体产品类解耦、面向抽象接口编程时，使用该抽象产品角色。
 *
 * 通俗理解：Button 接口就像套餐里固定的"汉堡"档位——不管进麦当劳还是肯德基点套餐，
 * 端上来的都叫汉堡、都能被描述口味（describe）和吃掉（click）；具体是什么口味的汉堡，
 * 由你进了哪家店（哪个工厂）决定，点餐话术（接口）完全一样。
 */
public interface Button {

    /**
     * 返回按钮的外观描述。
     * 由各具体产品（MacButton/WindowsButton）实现，用以区分不同产品族的视觉风格，
     * 同时被 click() 复用，让演示输出带出具体风格信息，直观验证"同一工厂产出同族风格"。
     *
     * @return 按钮外观的文本描述（如"Mac 按钮（圆角、玻璃质感）"）
     */
    String describe();

    /**
     * 模拟点击行为：打印"点击了 + 外观描述"。
     * 抽象产品只声明行为契约，具体交互（打印什么文字）由各具体产品类实现，
     * 调用方无需关心按钮属于哪个平台，即可通过统一入口触发点击操作。
     */
    void click();
}
