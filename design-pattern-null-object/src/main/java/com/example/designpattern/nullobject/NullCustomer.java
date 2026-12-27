package com.example.designpattern.nullobject;

/**
 * 【空对象模式】（Null Object，行为型）——空客户：代替 null 的"查无此人"对象
 * <p>
 * 意图：用一个"行为合法"的空对象来代替 null，让调用方永远不用判空。
 * 角色：空对象（Null Object），空对象模式的两大角色之一——模式的核心。
 * 类结构：继承抽象父类 AbstractCustomer；isNull() 固定返回 true；
 *         getName() 返回中性称呼"访客（匿名）"而不是抛异常——这正是它和 null 的本质区别：
 *         对 null 调用方法会抛 NullPointerException（空指针异常，程序访问了不存在的对象
 *         而崩溃的运行时错误），对空对象调用方法则一切正常、返回默认值。
 * 设计思路：把"查无此人"这种合法业务状态，从"返回 null"变成"返回一个行为合法的对象"，
 *         使所有调用点（调用方法的代码位置）免写判空逻辑，代码更简洁、更不易出错。
 * 适用场景：查询无结果、未登录的匿名访客、缺省配置等"合法的不存在"场景。
 * <p>
 * 【通俗理解】本类就是登记本上"无预约访客"那一行：它诚实地回答"我是空对象"，
 * 但问它姓名时也能答出"访客（匿名）"，绝不会像一张空白登记页那样让前台无从下手。
 * 有了它，前台永远不必担心"这一行是空的"——空，也是一种被认真接待的状态。
 */
public class NullCustomer extends AbstractCustomer {

    /**
     * 构造空客户：查无此人时的替身对象（代替 null 的默认实现）
     */
    public NullCustomer() {
        // 空对象不需要姓名，保持父类的 name 为 null 即可
    }

    /**
     * 空客户永远回答"是空对象"
     * @return 固定返回 true
     */
    @Override
    public boolean isNull() {
        return true;
    }

    /**
     * 返回中性称呼而不是真实姓名（对空对象取名的安全默认值）
     * @return 固定返回"访客（匿名）"
     */
    @Override
    public String getName() {
        return "访客（匿名）";
    }
}
