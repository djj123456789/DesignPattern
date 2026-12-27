package com.example.designpattern.fluentinterface;

/**
 * 【流式接口模式】（Fluent Interface，架构/API 风格常用模式）——订单实体：订单构造器的产出物
 * <p>
 * 职责：承载一份订单的完整信息，作为 OrderBuilder 链式配置完成后 build 出来的结果。
 * <p>
 * 角色：产物（Product）——构造过程的最终产出角色。
 * <p>
 * 类结构：包含商品、数量、收货地址、备注四个字段；
 * 字段全部声明为 final（构造后不可变），只提供读方法，
 * 由 OrderBuilder 在 build 时一次性组装完成。
 * <p>
 * 设计思路：把"订单"设计成构造后不可变的对象（字段只提供读方法），
 * 因为它是构造过程的终点而非中间状态；
 * 不可变对象在多处传递、多人共用时更安全，不会被人中途改坏。
 * <p>
 * 适用场景：构造过程复杂、完成后即定型的配置/单据类对象；
 * 对应构建者模式（Builder）中由 build 产出的不可变对象。
 * <p>
 * 通俗理解：点完餐后拿到的那张小票——上面印着点了什么、送到哪，
 * 小票一旦打出就定格了（不可变），不会再被改写。
 */
public class Order {

    /** 商品名称 */
    private final String item;

    /** 购买数量 */
    private final int quantity;

    /** 收货地址 */
    private final String address;

    /** 订单备注 */
    private final String remark;

    /**
     * 全参构造：一次装配出完整订单，所有字段构造后不可变
     * @param item 商品名称
     * @param quantity 购买数量
     * @param address 收货地址
     * @param remark 订单备注
     */
    public Order(String item, int quantity, String address, String remark) {
        this.item = item;
        this.quantity = quantity;
        this.address = address;
        this.remark = remark;
    }

    /**
     * 获取商品名称。
     * @return 商品名称
     */
    public String getItem() {
        return item;
    }

    /**
     * 获取购买数量。
     * @return 购买数量
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * 获取收货地址。
     * @return 收货地址
     */
    public String getAddress() {
        return address;
    }

    /**
     * 获取订单备注。
     * @return 订单备注
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 重写 toString：便于演示程序直接打印订单对象时输出可读内容。
     * @return 形如 Order[item=T 恤, quantity=2, address=上海市浦东新区, remark=加急] 的字符串
     */
    @Override
    public String toString() {
        return "Order[item=" + item + ", quantity=" + quantity
                + ", address=" + address + ", remark=" + remark + "]";
    }
}
