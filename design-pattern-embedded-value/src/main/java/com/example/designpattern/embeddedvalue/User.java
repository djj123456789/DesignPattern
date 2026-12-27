package com.example.designpattern.embeddedvalue;

/**
 * 【嵌入值模式】（Embedded Value，PoEAA 架构模式）——用户：组合嵌入值对象的实体
 * <p>
 * 职责：领域层的"用户"实体（实体：有独立身份（编号）的对象），除自身标量字段（单个值的字段）外，
 * 直接组合一个 Address 对象作为收货地址——领域视角里地址就是用户的一部分。
 * <p>
 * 角色：实体（Entity）——嵌入值模式中"嵌入方"。
 * <p>
 * 类结构：字段 id/name（自身标量字段）+ address（嵌入值对象）；提供 getter；
 * 本模块中由 UserMapper 把它映射成/还原自数据库的一行。
 * <p>
 * 设计思路：领域层用"组合"表达归属关系（用户拥有一个地址对象），完全不考虑存储细节；
 * 存储层怎么平铺是映射器的事——这就是领域模型与存储模型解耦（解除绑定，互不依赖）。
 * <p>
 * 适用场景：订单里的收货地址、金额与币种、坐标等"逻辑上属于父对象"的值；
 * 对照 Hibernate 的 @Embeddable（把 Address 标注为可嵌入类型后，User 表自动多出几列）。
 * <p>
 * 通俗理解：用户档案里"收货地址"是一栏（一个对象），但落到表格上，
 * 省、市、街道各占一格——本类只负责档案那一栏，表格怎么画不归它管。
 */
public class User {

    /** 用户编号（主键：唯一标识一条记录的字段，实体的身份） */
    private final int id;

    /** 用户名 */
    private final String name;

    /** 收货地址：嵌入值对象（领域视角是一个整体对象） */
    private final Address address;

    /**
     * 构造用户实体
     * @param id 用户编号
     * @param name 用户名
     * @param address 收货地址（嵌入值对象）
     */
    public User(int id, String name, Address address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    /**
     * 获取用户编号
     * @return 编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取用户名
     * @return 用户名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取收货地址（嵌入值对象）
     * @return 地址对象
     */
    public Address getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return "User{编号=" + id + ", 姓名=" + name + ", 地址=" + address + "}";
    }
}
