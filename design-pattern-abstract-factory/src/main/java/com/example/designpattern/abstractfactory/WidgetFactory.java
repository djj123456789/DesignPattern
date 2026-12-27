package com.example.designpattern.abstractfactory;

/**
 * 【抽象工厂模式】（Abstract Factory，创建型）——抽象工厂：声明创建一套 UI 产品族的接口
 * 意图：声明创建一族产品的接口（按钮 + 文本框），不关心具体产品类。
 * 角色：抽象工厂（AbstractFactory）
 *
 * 类结构：WidgetFactory 是本模式的核心——抽象工厂接口（AbstractFactory），声明
 * createButton() 与 createTextField() 两个工厂方法，分别生产抽象产品 Button 与 TextField；
 * 具体工厂类（MacWidgetFactory/WindowsWidgetFactory）实现本接口，决定"生产哪一套产品族"；
 * 调用方 AbstractFactoryDemo 只持有 WidgetFactory 引用，即可获得风格配套的整套组件。
 *
 * 设计思路：按钮和文本框必须"成对出现、风格一致"才能组成协调的 UI，若分别单独创建，
 * 极易出现 Mac 按钮配 Windows 文本框的混搭错误。把"创建一族产品"的职责收敛到抽象工厂
 * 接口上，由具体工厂保证同族产品配套产出，调用方只面向抽象工厂编程，切换整套产品族
 * （如从 Mac 风格整体切到 Windows 风格）只需更换一个工厂实例，客户端代码零改动。
 * 区别于工厂方法：工厂方法只负责创建"一个产品"，抽象工厂负责创建"一族相关产品"。
 *
 * 适用场景：系统需要创建多个相互关联、必须成套使用的产品（如 UI 组件族；数据库访问层
 * 家族：连接 + 命令 + 结果集），且产品族的组合方式可能随平台/主题整体切换时，
 * 使用该抽象工厂角色。
 *
 * 通俗理解：WidgetFactory 接口就像餐厅的"套餐菜单"——点一份套餐（一个工厂），
 * 汉堡（Button）和薯条（TextField）自动配套上桌；想换口味就换一家店（换一个工厂
 * 实例），点套餐的说法（客户端代码）一个字都不用改。
 */
public interface WidgetFactory {

    /**
     * 创建按钮（工厂方法）。
     * 声明"生产按钮"这一创建职责，返回类型为抽象产品 Button；由各具体工厂实现并返回
     * 本族风格的按钮实例（Mac 工厂返回 MacButton，Windows 工厂返回 WindowsButton）。
     *
     * @return 本产品族的按钮实例（具体类型由实现该接口的具体工厂决定）
     */
    Button createButton();

    /**
     * 创建文本框（工厂方法）。
     * 与 createButton() 配套，共同保证"按钮 + 文本框"出自同一产品族、风格一致；
     * 由各具体工厂实现并返回本族风格的文本框实例。
     *
     * @return 本产品族的文本框实例（具体类型由实现该接口的具体工厂决定）
     */
    TextField createTextField();
}
