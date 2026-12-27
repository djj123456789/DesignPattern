package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——具体产品：Linux 风格按钮
 * 角色：具体产品（ConcreteProduct）
 *
 * 类结构：实现抽象产品接口 Button（接口＝约定类必须提供哪些方法的合同），属于
 * "Linux 产品族"；由同包具体工厂 LinuxWidgetFactory 的 createButton() 创建
 * （不是由客户端直接 new），与 LinuxTextField 配套构成 Linux 风格组件族，
 * 最终由演示类 AbstractFactoryDemo 以抽象接口 Button 的类型使用。
 *
 * 设计思路：作为第三个产品族的具体产品，本类与 MacButton/WindowsButton 实现同一
 * 接口、风格却各不相同；新增本类时，既有的抽象接口（Button）、既有产品类与工厂类
 * 全部零改动——正好验证抽象工厂"加一套产品族只需加一组类"的扩展能力（开闭原则：
 * 对扩展开放、对修改关闭），客户端始终面向抽象接口编程、感知不到任何变化。
 *
 * 适用场景：需要整套 Linux 风格 UI、或需要验证"新增一个产品族不影响既有代码"时，
 * 由 LinuxWidgetFactory 创建本类实例。
 *
 * 通俗理解：LinuxButton 就像"汉堡王套餐里的汉堡"——和麦当劳（MacButton）、肯德基
 * （WindowsButton）的汉堡一样都叫汉堡、都实现同一个 Button 接口，只是口味（风格）
 * 不同；它一定和同店的薯条（LinuxTextField）出自同一家"店"（LinuxWidgetFactory）、
 * 天然配套，绝不会掺进别家风格。
 */
public class LinuxButton implements Button {

    /**
     * 返回 Linux 风格按钮的外观描述。
     * 与 MacButton/WindowsButton 的返回值形成三方风格对比，用于直观验证
     * "不同工厂产出不同风格"。
     *
     * @return Linux 按钮外观描述（方正、深色调）
     */
    @Override
    public String describe() {
        return "Linux 按钮（方正、深色调）";
    }

    /**
     * 模拟点击行为：打印"点击了 + Linux 风格外观描述"。
     * 内部复用 describe()，使输出自带风格信息，演示"具体产品自带所属产品族的标识"。
     */
    @Override
    public void click() {
        System.out.println("点击了" + describe());
    }
}
