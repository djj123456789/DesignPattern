package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体产品：Windows 风格文本框
 * 角色：具体产品（ConcreteProduct）
 *
 * 类结构：实现抽象产品接口 TextField（接口＝约定类必须提供哪些方法的合同），属于
 * "Windows 产品族"；由同包具体工厂 WindowsWidgetFactory 的 createTextField() 创建
 * （不是由客户端直接 new），与 WindowsButton 配套构成 Windows 风格组件族，最终由
 * 演示类 AbstractFactoryDemo 以抽象接口 TextField 的类型使用。
 *
 * 设计思路：Windows 平台文本框的视觉风格（直角、白色底）被封装在本类内部；它与
 * WindowsButton 同族配套，由同一个 WindowsWidgetFactory 统一产出，从根源上避免出现
 * "Windows 文本框配 Mac 按钮"的跨族混搭。
 *
 * 适用场景：需要整套 Windows 风格 UI、或需要验证"同一工厂产出的按钮与文本框风格一致"时，
 * 由 WindowsWidgetFactory 创建本类实例。
 *
 * 通俗理解：WindowsTextField 就像"肯德基套餐里的薯条"——它一定和同店的汉堡
 * （WindowsButton）出自同一家"店"（WindowsWidgetFactory）、口味天然配套；你在
 * "肯德基"点套餐，端上来的永远是肯德基的薯条，绝不会混进麦当劳风格。
 */
public class WindowsTextField implements TextField {

    /**
     * 返回 Windows 风格文本框的外观描述。
     * 与 MacTextField 的返回值形成风格对比，用于直观验证"不同工厂产出不同风格"。
     *
     * @return Windows 文本框外观描述（直角、白色底）
     */
    @Override
    public String describe() {
        return "Windows 文本框（直角、白色底）";
    }

    /**
     * 模拟输入内容：打印"外观描述 + 中输入：text"。
     * 内部复用 describe()，使输出自带风格信息，演示"具体产品自带所属产品族的标识"。
     *
     * @param text 模拟输入的文本内容
     */
    @Override
    public void input(String text) {
        System.out.println(describe() + "中输入：" + text);
    }
}
