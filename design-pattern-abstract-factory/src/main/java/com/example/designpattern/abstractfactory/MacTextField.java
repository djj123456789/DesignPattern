package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体产品：Mac 风格文本框
 * 角色：具体产品（ConcreteProduct）
 *
 * 类结构：实现抽象产品接口 TextField（接口＝约定类必须提供哪些方法的合同），属于
 * "Mac 产品族"；由同包具体工厂 MacWidgetFactory 的 createTextField() 创建（不是由
 * 客户端直接 new），与 MacButton 配套构成 Mac 风格组件族，最终由演示类
 * AbstractFactoryDemo 以抽象接口 TextField 的类型使用。
 *
 * 设计思路：Mac 平台文本框的视觉风格（无边框、圆角）被封装在本类内部，客户端只
 * 知道 TextField 接口；它必须与 MacButton 同族配套，二者由同一个 MacWidgetFactory
 * 统一产出，从根源上避免出现"Mac 文本框配 Windows 按钮"的跨族混搭。
 *
 * 适用场景：需要整套 Mac 风格 UI、或需要验证"同一工厂产出的按钮与文本框风格一致"时，
 * 由 MacWidgetFactory 创建本类实例。
 *
 * 通俗理解：MacTextField 就像"麦当劳套餐里的薯条"——它一定和同店的汉堡（MacButton）
 * 出自同一家"店"（MacWidgetFactory）、口味天然配套；你在"麦当劳"点套餐，端上来的
 * 永远是麦当劳的薯条，绝不会出现"麦当劳薯条配肯德基汉堡"的混搭。
 */
public class MacTextField implements TextField {

    /**
     * 返回 Mac 风格文本框的外观描述。
     * 与 WindowsTextField 的返回值形成风格对比，用于直观验证"不同工厂产出不同风格"。
     *
     * @return Mac 文本框外观描述（无边框、圆角）
     */
    @Override
    public String describe() {
        return "Mac 文本框（无边框、圆角）";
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
