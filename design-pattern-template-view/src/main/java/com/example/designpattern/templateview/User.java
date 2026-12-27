package com.example.designpattern.templateview;

/**
 * 【模板视图】(Template View,J2EE 模式)——用户:模板渲染时注入的数据模型。
 * <p>
 * 类结构:该用户扮演"数据模型 Model"角色,由客户端创建后转成占位符键值对,
 *         交给模板视图(TemplateView / SafeTemplateView)渲染,模板与数据模型互不相识(只认键名)。
 * <p>
 * 设计思路:模型只装数据(姓名、金额),不关心模板长什么样;
 *         模板只认占位符键名(${name}/${amount}),不关心数据从哪来,
 *         两者通过"键名约定"对接,谁变了都不影响对方。
 * <p>
 * 适用场景:邮件、报表、页面等"同一模板套多份数据"的场景;
 *         对照实际框架中 Thymeleaf/FreeMarker 的模型对象、Spring MVC 的 Model。
 * <p>
 * 通俗理解:一叠待填的通知单——模板是印好空格的单子,用户数据是填写内容,
 *         同样的单子(模板)填不同的人(数据),就是不同的通知。
 */
public class User {

    /** 用户姓名 */
    private final String name;

    /** 账户金额(元):演示中作为模板 ${amount} 占位符的数据来源 */
    private final double amount;

    /**
     * 构造用户:一次给定姓名与金额。
     * @param name 用户姓名
     * @param amount 账户金额(元)
     */
    public User(String name, double amount) {
        this.name = name;
        this.amount = amount;
    }

    /**
     * 获取用户姓名。
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取账户金额。
     * @return 金额(元)
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 重写 toString:便于演示打印数据模型。
     * @return 形如 User[姓名=张三, 金额=1000.0 元] 的字符串
     */
    @Override
    public String toString() {
        return "User[姓名=" + name + ", 金额=" + amount + " 元]";
    }
}
