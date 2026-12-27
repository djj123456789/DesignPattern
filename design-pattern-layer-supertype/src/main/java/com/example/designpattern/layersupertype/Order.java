package com.example.designpattern.layersupertype;

/**
 * 【层超类型模式】（Layer Supertype，PoEAA 架构模式）——订单实体：继承层超类型，只写自己特有的字段
 * <p>
 * 职责：表达"订单"这个实体，与 User 同处"实体"层、同继承 BaseEntity——除订单号与金额两个
 * 自有字段外，编号、equals、hashCode、toString 前缀全部复用超类型。
 * <p>
 * 角色：具体实体（Concrete Entity）——层超类型的子类之一，与 User 同层；
 * 本模块中它存在的意义是与 User 对比：两个完全不同的实体，公共部分长得一模一样（都来自超类型）。
 * <p>
 * 类结构：继承 BaseEntity，新增 orderNo/amount 两个字段 + getter + 重写 toString（先调 super 前缀再拼自有字段）；
 * 本模块中由 LayerSupertypeDemo 创建并演示"两个不同实体共用同一编号序列与行为契约"。
 * <p>
 * 设计思路：Order 与 User 的业务差异再大，公共部分（编号、相等性、打印前缀）都是同一份代码——
 * 新增第 3、第 4 个实体时同样只写特有字段，公共逻辑永远只维护超类型一处。
 * <p>
 * 适用场景：所有继承统一实体基类的业务实体。
 * <p>
 * 通俗理解：公司里另一个部门的员工——工牌模板（基类）和工号序列（自增编号）与别的部门完全一样，
 * 只是照片、姓名、部门（自有字段）不同。
 */
public class Order extends BaseEntity {

    /** 订单号（Order 特有字段） */
    private final String orderNo;

    /** 金额（Order 特有字段） */
    private final double amount;

    /**
     * 构造订单：编号由父类 BaseEntity 自动分配，这里只关心自己的字段
     * @param orderNo 订单号
     * @param amount 金额（元）
     */
    public Order(String orderNo, double amount) {
        this.orderNo = orderNo;
        this.amount = amount;
    }

    /**
     * 获取订单号
     * @return 订单号
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 获取金额
     * @return 金额（元）
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 复用超类型的公共前缀（"Order{编号=..."），续写自己特有的字段
     * @return 完整打印形态，如 "Order{编号=3, 订单号=SO-20260823-001, 金额=199.5}"
     */
    @Override
    public String toString() {
        return super.toString() + ", 订单号=" + orderNo + ", 金额=" + amount + "}";
    }
}
