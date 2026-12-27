package com.example.designpattern.datamapper;

/**
 * 【数据映射器】（Data Mapper，架构类）——业务实体：纯 POJO，只有数据字段，不含任何存储逻辑
 * 角色：领域对象（Domain Object），数据映射器模式三主角之一（实体/映射器/存储）。
 * 类结构：只有 id/name/age 三个字段、构造器与读写方法；
 *         刻意不出现任何 SQL、Map、数据库代码——证明实体对存储一无所知。
 * 设计思路：数据映射器模式的第一原则是"实体与存储彻底解耦"——
 *         实体只关心业务数据本身，怎么存、存哪列、什么类型全部交给映射器翻译；
 *         这样换数据库、换表结构时，实体类一行都不用改。
 * 适用场景：MyBatis 的实体类（POJO，Plain Old Java Object，普通老式 Java 对象：
 *         只装字段与读写方法的简单类）即此形态；
 *         领域驱动设计（DDD，以业务领域为核心的软件设计方法）中的实体也是纯业务对象。
 * 通俗理解：就像"旅客本人"——旅客只关心自己是谁、多大年纪；
 *         买票时把姓名年龄写成车票上的格子（存储行）是售票员（映射器）的事，
 *         旅客不需要懂售票系统。
 */
public class User {

    /** 用户 id（主键） */
    private int id;

    /** 用户名称 */
    private String name;

    /** 用户年龄 */
    private int age;

    /**
     * 构造用户实体
     * @param id   用户 id
     * @param name 用户名称
     * @param age  用户年龄
     */
    public User(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * 读取用户 id
     * @return 用户 id
     */
    public int getId() {
        return id;
    }

    /**
     * 设置用户 id
     * @param id 新的用户 id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * 读取用户名称
     * @return 用户名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置用户名称
     * @param name 新的用户名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取用户年龄
     * @return 用户年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 设置用户年龄
     * @param age 新的用户年龄
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * 输出实体内容
     * @return 形如 User{id=1, name=张三, age=25} 的字符串
     */
    @Override
    public String toString() {
        return "User{id=" + id + ", name=" + name + ", age=" + age + "}";
    }
}
