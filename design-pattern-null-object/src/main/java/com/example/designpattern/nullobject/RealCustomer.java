package com.example.designpattern.nullobject;

/**
 * 【空对象模式】（Null Object，行为型）——真实客户：代表系统中真实存在的客户
 * <p>
 * 意图：用一个"行为合法"的空对象来代替 null，让调用方永远不用判空。
 * 角色：具体类（Concrete Class），空对象模式两大角色之一——真实对象。
 * 类结构：继承抽象父类 AbstractCustomer，持有真实姓名；
 *         isNull() 固定返回 false，getName() 返回真实姓名。
 * 设计思路：真实对象与空对象实现同一套接口（约定类必须提供哪些方法的合同），
 *         调用方无需区分两者，这正是多态的价值所在。
 * 适用场景：凡是有对应真实数据、需要被查询命中的实体（本演示中的注册客户）。
 * <p>
 * 【通俗理解】本类就是登记本上"有预约的真实访客"那一行：问它"你是不是空对象"，
 * 它老实回答"不是"；问它姓名，它报出真名。它和空客户 NullCustomer 长得一样
 * （继承同一个父类），所以前台对它们用完全相同的接待流程，不必区别对待。
 */
public class RealCustomer extends AbstractCustomer {

    /**
     * 构造一个真实客户
     * @param name 客户真实姓名
     */
    public RealCustomer(String name) {
        this.name = name;
    }

    /**
     * 真实客户永远不是空对象
     * @return 固定返回 false
     */
    @Override
    public boolean isNull() {
        return false;
    }

    /**
     * 返回真实姓名
     * @return 客户的真实姓名
     */
    @Override
    public String getName() {
        return name;
    }
}
