package com.example.designpattern.embeddedvalue;

/**
 * 【嵌入值模式】（Embedded Value，PoEAA 架构模式；白话：领域里是一个对象（如收货地址），
 * 数据库里却平铺成同一张表的几个字段，没有独立的地址表）——地址：被嵌入实体的值对象
 * <p>
 * 职责：表达"收货地址"这个领域概念（省/市/街道），在领域层它是一个完整的对象；
 * 到存储层时由映射器把它"展开"成 user 表上的几列。
 * <p>
 * 角色：值对象（Value Object，简称 VO；没有自己独立身份、靠内部值相等的对象）——嵌入值模式中"被嵌入"的一方。
 * <p>
 * 类结构：三个 final 字段 province/city/street + getter；不可变（创建后不能再改）；
 * 重写 equals/hashCode 按"值"比较（值对象的标准契约）；
 * 本模块中由 User 组合持有，由 UserMapper 负责把它平铺/折起。
 * <p>
 * 设计思路：不可变（immutable）让值对象可以放心共享与复用；按值相等是值对象与实体
 * （靠 id 标识身份）最本质的区别——两个地址只要省市区全相同，就是同一个地址。
 * <p>
 * 适用场景：金额货币、坐标、日期区间、地址等"由几个小字段组成、没有独立身份"的概念；
 * 对照 JDK 的 String/Integer（不可变 + 按值相等）。
 * <p>
 * 通俗理解：把"收货地址"看成一个整体概念——寄快递时你说"寄到这个地址"（一个对象），
 * 但快递单上却要分三格写省、市、街道（平铺字段），本类就是那个"整体概念"。
 */
public final class Address {

    /** 省（不可变字段：final + 无 setter，构造后不可修改） */
    private final String province;

    /** 市 */
    private final String city;

    /** 街道 */
    private final String street;

    /**
     * 构造地址值对象
     * @param province 省
     * @param city 市
     * @param street 街道
     */
    public Address(String province, String city, String street) {
        this.province = province;
        this.city = city;
        this.street = street;
    }

    /**
     * 获取省份
     * @return 省份
     */
    public String getProvince() {
        return province;
    }

    /**
     * 获取城市
     * @return 城市
     */
    public String getCity() {
        return city;
    }

    /**
     * 获取街道
     * @return 街道
     */
    public String getStreet() {
        return street;
    }

    /**
     * 按值比较相等：省、市、街道全部相同即视为同一地址
     * 为什么按值：值对象没有独立身份（id），"相等"的定义就是内容相等，
     * 这与实体"编号相同才相等"形成对比。
     *
     * @param obj 待比较对象
     * @return true=内容完全相同的地址
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Address)) {
            return false;
        }
        Address other = (Address) obj;
        return province.equals(other.province)
                && city.equals(other.city)
                && street.equals(other.street);
    }

    /**
     * 与 equals 配套：按值生成散列码（Java 通用契约：相等对象必须返回相同散列码）
     * @return 散列码
     */
    @Override
    public int hashCode() {
        return 31 * (31 * province.hashCode() + city.hashCode()) + street.hashCode();
    }

    @Override
    public String toString() {
        return "Address{省=" + province + ", 市=" + city + ", 街道=" + street + "}";
    }
}
