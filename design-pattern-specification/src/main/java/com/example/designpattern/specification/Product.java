package com.example.designpattern.specification;

/**
 * 【规格模式】（Specification，行为型）——商品：被筛选的候选对象（领域实体）
 * <p>
 * 意图：把业务筛选规则封装成可组合的对象，对候选对象统一问"你符不符合"。
 * 角色：候选对象（Candidate），规格模式三大角色之一——被规格检验的对象。
 * 类结构：不可变实体（领域建模中承载业务数据的对象），保存商品三要素：
 *         名称 name、分类 category、价格 price，提供只读 getter（取值方法）与 toString；
 *         不包含任何筛选逻辑——筛选规则全部由规格对象承担，职责单一。
 * 设计思路：数据与规则分离：商品只管"我是谁"（数据），规则只管"谁符合"（规格），
 *         新增筛选条件时商品类零改动，规则类随意增删组合。
 * 适用场景：电商商品、订单、用户等任何被筛选/校验的领域对象。
 * <p>
 * 【通俗理解】本类就是货架上的商品：上面贴着名称、分类、价签三个标签，
 * 商品自己从来不做任何"我符不符合条件"的判断——它只负责如实展示标签，
 * 符不符合由安检员拿着规则说明书（规格）来问。
 */
public class Product {

    /** 商品名称 */
    private final String name;

    /** 商品分类 */
    private final String category;

    /** 商品价格（元） */
    private final double price;

    /**
     * 构造一个商品
     * @param name     商品名称
     * @param category 商品分类
     * @param price    商品价格（元）
     */
    public Product(String name, String category, double price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    /**
     * 获取商品名称
     * @return 商品名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取商品分类
     * @return 商品分类
     */
    public String getCategory() {
        return category;
    }

    /**
     * 获取商品价格
     * @return 商品价格（元）
     */
    public double getPrice() {
        return price;
    }

    /**
     * 商品信息摘要：便于筛选结果打印
     * @return "名称（分类：xx，价格：xx 元）" 格式的摘要字符串
     */
    @Override
    public String toString() {
        return name + "（分类：" + category + "，价格：" + price + " 元）";
    }
}
