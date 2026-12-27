package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——抽象产品：文本框
 * 角色：抽象产品（AbstractProduct）
 * 意图：为"文本框"产品族声明外观描述与输入两个行为契约，不关心具体平台如何实现。
 *
 * 类结构：TextField 是"文本框"产品族的抽象产品接口（AbstractProductB），与抽象产品
 * Button 同属一套 UI 产品族；它由抽象工厂 WidgetFactory 的 createTextField() 统一创建，
 * 由具体产品类（MacTextField/WindowsTextField）实现，由具体工厂（MacWidgetFactory/
 * WindowsWidgetFactory）负责实例化，最终由演示类 AbstractFactoryDemo 以抽象接口类型使用。
 *
 * 设计思路：文本框与按钮配套构成一个"产品族"，只有保证二者出自同一工厂、风格才一致
 * （Mac 无边框圆角文本框配 Mac 玻璃质感按钮）。把文本框抽象为接口后，创建职责交给
 * 抽象工厂统一管理，调用方不直接依赖具体文本框类，从而杜绝"Mac 按钮 + Windows 文本框"
 * 这类跨族混搭；切换整套产品族只需更换一个工厂实例，客户端代码零改动。
 *
 * 适用场景：跨平台 UI 组件库、主题/皮肤系统等需要"成套创建相关产品、并保证同族产品
 * 风格一致"的场合；当调用方希望与具体产品类解耦、面向抽象接口编程时，使用该抽象产品角色。
 *
 * 通俗理解：TextField 接口就像套餐里的"薯条"——与汉堡（Button）固定搭配成一份套餐
 * （产品族），哪家店端上来的薯条就配哪家店的汉堡，绝不混搭；顾客点餐时只说"薯条"
 * （接口），不用管它是哪家做的。
 */
public interface TextField {

    /**
     * 返回输入框的外观描述。
     * 由各具体产品（MacTextField/WindowsTextField）实现，用以区分不同产品族的视觉风格，
     * 同时被 input() 复用，让演示输出带出具体风格信息，直观验证"同一工厂产出同族风格"。
     *
     * @return 输入框外观的文本描述（如"Mac 文本框（无边框、圆角）"）
     */
    String describe();

    /**
     * 模拟输入内容：打印"外观描述 + 中输入：text"。
     * 抽象产品只声明行为契约，具体交互（打印什么文字）由各具体产品类实现，
     * 调用方无需关心文本框属于哪个平台，即可通过统一入口模拟输入。
     *
     * @param text 模拟输入的文本内容
     */
    void input(String text);
}
