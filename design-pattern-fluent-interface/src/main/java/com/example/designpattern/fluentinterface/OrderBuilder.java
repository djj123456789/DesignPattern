package com.example.designpattern.fluentinterface;

/**
 * 【流式接口模式】（Fluent Interface，架构/API 风格常用模式）——订单构造器：链式配置一份订单
 * <p>
 * 职责：把"创建订单"这件参数多、步骤多的事，包装成"一步一步点出来"的流畅链式 API。
 * <p>
 * 角色：构造器（Fluent Builder）——本模式在"订单构造"场景下的角色。
 * <p>
 * 类结构：内部暂存商品、数量、地址、备注四个配置项；
 * item / quantity / address / remark 四个配置方法都返回 this（链式调用），
 * 由 build 把配置项组装成不可变的 Order 对象，作为链式调用的终点。
 * <p>
 * 设计思路：与 SqlQuery 同款技巧——"配置方法返回 this"；
 * 用一条链式语句替代"new 出对象再逐个 set"的多行样板代码，
 * 读起来像自然语言："新订单：买 T 恤 2 件，送到上海，备注加急"。
 * <p>
 * 适用场景：构造参数多、调用方希望一眼看懂配置内容的创建场景；
 * 对应构建者模式的流式写法、Lombok @Builder 生成的 builder 类等。
 * <p>
 * 通俗理解：奶茶店的"加料式点单"——你说"珍珠奶茶"（item），
 * 店员接着问"大杯小杯"（quantity 类比杯型），你答"大杯"，
 * 店员又问"加不加冰"（address/remark 类比其它选项）……
 * 一问一答走完，最后给你一杯成品（build）。
 */
public class OrderBuilder {

    /** 暂存的商品名称 */
    private String item;

    /** 暂存的购买数量 */
    private int quantity;

    /** 暂存的收货地址 */
    private String address;

    /** 暂存的订单备注 */
    private String remark;

    /**
     * 配置商品名称：返回 this 以支持链式调用
     * @param item 商品名称
     * @return 当前构造器自身（this），供继续链式调用
     */
    public OrderBuilder item(String item) {
        this.item = item;
        return this;
    }

    /**
     * 配置购买数量：返回 this 以支持链式调用
     * @param quantity 购买数量
     * @return 当前构造器自身（this），供继续链式调用
     */
    public OrderBuilder quantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    /**
     * 配置收货地址：返回 this 以支持链式调用
     * @param address 收货地址
     * @return 当前构造器自身（this），供继续链式调用
     */
    public OrderBuilder address(String address) {
        this.address = address;
        return this;
    }

    /**
     * 配置订单备注：返回 this 以支持链式调用
     * @param remark 订单备注
     * @return 当前构造器自身（this），供继续链式调用
     */
    public OrderBuilder remark(String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 构建订单：把链式配置的中间状态组装成不可变对象（流式调用的终点）
     * @return 组装完成的订单对象
     */
    public Order build() {
        return new Order(item, quantity, address, remark);
    }
}
