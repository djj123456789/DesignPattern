package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——演示类（客户端）：Mac 与 Windows 两套 UI 组件族配套创建
 * 角色：客户端（Client）
 * 从同一工厂取出的组件风格必然一致，防止跨族混用。
 * 运行方式：java com.example.designpattern.abstractfactory.AbstractFactoryDemo
 *
 * 类结构：AbstractFactoryDemo 是模式的客户端；具体产品与具体工厂等角色由同包独立类
 * 承担——具体产品 4 个（MacButton/MacTextField/WindowsButton/WindowsTextField）、
 * 具体工厂 2 个（MacWidgetFactory/WindowsWidgetFactory），各自独立成文件、职责清晰；
 * main 方法只面向抽象接口（WidgetFactory/Button/TextField）编程，通过具体工厂创建
 * 产品，全程不感知具体类。
 *
 * 设计思路：把具体产品和具体工厂拆成与客户端同包的独立类，贴近真实项目"一个类一个
 * 文件"的组织方式，便于查找与扩展；main 依次演示"Mac 族配套创建""Windows 族配套创建"
 * "族内一致性"三个要点，验证抽象工厂的核心价值：同一工厂产出的产品风格必然一致，
 * 切换整套产品族只需换一个工厂实例。
 *
 * 适用场景：作为抽象工厂模式的入门教学示例；当真实项目需要按平台/主题/数据库方言
 * 整体切换一整套相关对象时，可参照本示例的接口划分方式抽取抽象工厂。
 *
 * 通俗理解：抽象工厂模式 = "点外卖只需说店名，整套套餐口味由商家统一保证"——
 * 你说"来一份 Mac 套餐"，MacWidgetFactory 就把圆角按钮、无边框文本框整套配套端上来，
 * 永远不会有 Windows 风格混进来；想换口味，换个店名（工厂实例）即可，下单方式
 * （客户端代码）完全不用改。
 */
public class AbstractFactoryDemo {

    /**
     * 演示入口：依次演示 Mac 族、Windows 族的配套创建，以及族内一致性。
     * 全程只面向抽象接口（WidgetFactory/Button/TextField）编程，验证抽象工厂模式
     * "一套接口、多套产品族、整体切换只需换工厂"的核心价值。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        // 打印演示标题：告知读者下面输出的是"抽象工厂模式"的整体演示流程
        System.out.println("========== 抽象工厂模式（AbstractFactory）演示 ==========");

        // 1. Mac 组件族：按钮与文本框风格配套
        // 为什么：客户端只面向抽象工厂接口 WidgetFactory 编程，不感知具体工厂类型——
        // 将来切换整套产品族时，只需替换下面这一行右侧的具体工厂实例，其余代码一行不改
        WidgetFactory macFactory = new MacWidgetFactory();
        Button macButton = macFactory.createButton();
        TextField macTextField = macFactory.createTextField();
        macButton.click();
        macTextField.input("hello");

        // 2. Windows 组件族：按钮与文本框风格配套
        // 为什么：完全相同的客户端代码（createButton + createTextField），仅更换工厂实例，
        // 就整套切换为 Windows 风格——验证"切换整套产品族只需换一个工厂"
        WidgetFactory windowsFactory = new WindowsWidgetFactory();
        Button winButton = windowsFactory.createButton();
        TextField winTextField = windowsFactory.createTextField();
        winButton.click();
        winTextField.input("hello");

        // 3. 族内一致性：Mac 工厂永远产出 Mac 风格组件，不会混入 Windows 风格
        // 为什么：MacWidgetFactory 的两个工厂方法内部固定返回同族产品，"配套"约束固化在工厂内部，
        // 客户端不可能从 Mac 工厂拿到 Windows 风格组件——这正是抽象工厂相对"逐个 new 具体产品"
        // 的核心优势：从根源上防止跨族混用
        System.out.println("Mac 工厂永远产出 Mac 风格组件，Windows 工厂同理——防止跨族混用。");

        // 4. 新增第三套产品族 Linux：按钮与文本框风格配套
        // 为什么：新增整套产品族时，既有的抽象接口（WidgetFactory/Button/TextField）、
        // 既有产品类与工厂类、乃至上面第 1/2 步的客户端调用方式全部零改动——只需新增
        // LinuxButton/LinuxTextField/LinuxWidgetFactory 一组类即可，验证抽象工厂
        // "加一套产品族只需加一组类"的扩展能力（开闭原则：对扩展开放、对修改关闭）
        WidgetFactory linuxFactory = new LinuxWidgetFactory();
        Button linuxButton = linuxFactory.createButton();
        TextField linuxTextField = linuxFactory.createTextField();
        linuxButton.click();
        linuxTextField.input("hello");
        System.out.println("新增 Linux 产品族：只需新增一组类，既有工厂、产品与客户端代码零改动。");

        // 打印结束分隔线：与开头标题呼应，标识演示流程结束
        System.out.println("==================================================");
    }
}
