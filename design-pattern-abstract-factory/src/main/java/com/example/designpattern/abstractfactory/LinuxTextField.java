package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体产品：Linux 风格文本框
 * 角色：具体产品（ConcreteProduct）
 *
 * 类结构：实现抽象产品接口 TextField（接口＝约定类必须提供哪些方法的合同），属于
 * "Linux 产品族"；由同包具体工厂 LinuxWidgetFactory 的 createTextField() 创建
 * （不是由客户端直接 new），与 LinuxButton 配套构成 Linux 风格组件族，最终由
 * 演示类 AbstractFactoryDemo 以抽象接口 TextField 的类型使用。
 *
 * 设计思路：Linux 平台文本框的视觉风格（方正、深色底）被封装在本类内部；它与
 * LinuxButton 同族配套，由同一个 LinuxWidgetFactory 统一产出，从根源上避免出现
 * "Linux 文本框配 Windows 按钮"的跨族混搭。作为第三个产品族的成员，本类只靠
 * 新增一个文件就完成了扩展，既有的接口、产品与工厂全部零改动（开闭原则）。
 *
 * 适用场景：需要整套 Linux 风格 UI、或需要验证"同一工厂产出的按钮与文本框风格一致"时，
 * 由 LinuxWidgetFactory 创建本类实例。
 *
 * 通俗理解：LinuxTextField 就像"汉堡王套餐里的薯条"——它一定和同店的汉堡
 * （LinuxButton）出自同一家"店"（LinuxWidgetFactory）、口味天然配套；你在
 * "汉堡王"点套餐，端上来的永远是汉堡王的薯条，绝不会混进麦当劳或肯德基风格。
 */
public class LinuxTextField implements TextField {

    /**
     * 返回 Linux 风格文本框的外观描述。
     * 与 MacTextField/WindowsTextField 的返回值形成三方风格对比，用于直观验证
     * "不同工厂产出不同风格"。
     *
     * @return Linux 文本框外观描述（方正、深色底）
     */
    @Override
    public String describe() {
        return "Linux 文本框（方正、深色底）";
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
