package com.example.designpattern.threadspecificstorage;

/**
 * 【线程特有存储模式】(Thread-Specific Storage，并发模式)——用户（User）：线程私有柜里存放的数据类
 * 职责：作为"当前线程的用户信息"载体，被线程存进自己的私有储物柜，再被业务代码取出来使用。
 * 角色：存储的数据（Data）——纯数据类，不含任何逻辑，只负责"装"用户的姓名与年龄。
 * 类结构：两个只读字段 name（姓名）、age（年龄），构造时一次性赋值（不可变，杜绝并发改写）；
 *      提供 getter 与 toString() 便于打印。
 * 设计思路：放进储物柜的数据做成不可变（白话：造好之后不许改）最省心——
 *      线程自己存、自己取、自己用，顺手交给业务代码也不怕被偷偷改坏，天然线程安全。
 * 适用场景：任何线程私有上下文数据：登录用户、请求参数、会话信息等。
 * 通俗理解：储物柜里的工服——每人存自己的衣服（构造），穿的时候（getter）拿出来，
 *      柜子里那套衣服谁也不会去改尺寸（不可变）。
 */
public class User {

    /** 姓名：构造时赋值，之后只读（final） */
    private final String name;

    /** 年龄：构造时赋值，之后只读（final） */
    private final int age;

    /**
     * 构造一个用户对象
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
