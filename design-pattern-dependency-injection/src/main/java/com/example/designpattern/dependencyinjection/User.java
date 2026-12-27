package com.example.designpattern.dependencyinjection;

/**
 * 【依赖注入】（Dependency Injection，架构类）——业务实体：用户（普通数据对象，不参与注入逻辑）
 * 角色：业务数据对象，依赖注入模式的"配角"（被注入的业务对象处理的数据）。
 * 类结构：只有名称、年龄两个字段与对应的读取方法，没有任何依赖需要注入；
 *         在 DependencyInjectionDemo 中被构造后交给 UserService.register() 演示业务流转。
 * 设计思路：实体保持"纯数据"职责——依赖注入只关心"对象与对象之间的装配"，
 *         不关心业务数据本身；本类用于区分"被注入的业务对象"与"承载业务数据的实体"。
 * 适用场景：任何用户/订单/商品等纯数据实体。
 * 通俗理解：就像一份"用户登记表"——上面只写姓名和年龄，
 *         登记表不关心谁来办理、谁盖章，它只是一张装着数据的纸。
 */
public class User {

    /** 用户名称 */
    private final String name;

    /** 用户年龄 */
    private final int age;

    /**
     * 构造用户实体
     * @param name 用户名称
     * @param age  用户年龄
     */
    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    /**
     * 读取用户名称
     * @return 用户名称
     */
    public String getName() {
        return name;
    }

    /**
     * 读取用户年龄
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 输出实体内容
     * @return 形如 张三(25 岁) 的字符串
     */
    @Override
    public String toString() {
        return name + "(" + age + " 岁)";
    }
}
