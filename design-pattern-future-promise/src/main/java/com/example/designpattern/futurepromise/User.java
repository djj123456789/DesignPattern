package com.example.designpattern.futurepromise;

/**
 * 【承诺模式】(Future Promise，并发模式)——用户（User）：任务返回的结果数据类
 * 职责：作为异步任务的"计算结果"载体，把任务线程算出来的数据安全递交给调用方线程。
 * 角色：结果数据（Result Data）——纯数据类，不含任何逻辑，只在两个线程间当"快递包裹"。
 * 类结构：两个只读字段 name（姓名）、age（年龄），构造时一次性赋值（不可变，杜绝并发改写）；
 *      提供 getter 与 toString() 便于打印。
 * 设计思路：跨线程传递的对象做成不可变（白话：造好之后不许改）最省心——
 *      谁拿到都只能读不能改，天然线程安全，不用加锁。
 * 适用场景：任何跨线程返回的结果对象：查询结果、DTO（数据传输对象）、API 响应。
 * 通俗理解：外卖袋里的餐品——厨师做好装袋（构造），你取餐后打开（getter）就能吃；
 *      袋子（结果对象）上没留任何能让人二次加工的口子（不可变）。
 */
public class User {

    /** 姓名：构造时赋值，之后只读（final） */
    private final String name;

    /** 年龄：构造时赋值，之后只读（final） */
    private final int age;

    /**
     * 构造一个用户结果对象
     *
     * @param name 用户姓名
     * @param age  用户年龄
     */
    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    /**
     * 获取姓名
     *
     * @return 用户姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取年龄
     *
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 转成可读字符串：演示打印用
     *
     * @return 形如 张三（28岁） 的字符串
     */
    @Override
    public String toString() {
        return name + "（" + age + "岁）";
    }
}
