package com.example.designpattern.applicationservice;

/**
 * 【应用服务】(Application Service,J2EE/DDD 模式)——订单:用例编排过程中流转的数据对象。
 * <p>
 * 类结构:该订单扮演"数据对象/模型 Model"角色,由应用服务创建、装填并返回给客户端;
 *         自身只存数据(订单号、商品、数量、单价、状态),不含业务规则。
 * <p>
 * 设计思路:应用服务负责"流程编排"(先做什么后做什么),订单只负责"装数据",
 *         两者的职责严格分开——订单不知道库存怎么扣、钱怎么收,应用服务不知道满减怎么算。
 * <p>
 * 适用场景:用例执行结果需要返回给调用方时,用数据对象承载结果;
 *         对照实际框架中的实体类、Spring 项目里的业务 Entity。
 * <p>
 * 通俗理解:一张订单小票——上面写着买了什么、多少钱、什么状态,
 *         但小票本身不会算账,算账的是收银台(领域服务)和值班经理(应用服务)。
 */
public class Order {

    /** 订单号 */
    private final String orderNo;

    /** 商品名称 */
    private final String itemName;

    /** 购买数量 */
    private final int quantity;

    /** 商品单价(元) */
    private final double unitPrice;

    /** 下单客户 */
    private final String customer;

    /** 订单状态:唯一可变字段,由应用服务在编排过程中流转(待支付/已支付/已取消) */
    private String status;

    /**
     * 构造订单:一次给定订单号、商品、数量、单价与客户。
     * @param orderNo 订单号,如 "SO-1"
     * @param itemName 商品名称
     * @param quantity 购买数量(必须为正,由应用服务在编排第 1 步校验)
     * @param unitPrice 商品单价(元)
     * @param customer 下单客户
     */
    public Order(String orderNo, String itemName, int quantity, double unitPrice, String customer) {
        this.orderNo = orderNo;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.customer = customer;
        this.status = "待支付";
    }

    /**
     * 获取订单号。
     * @return 订单号
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 获取商品名称。
     * @return 商品名称
     */
    public String getItemName() {
        return itemName;
    }

    /**
     * 获取购买数量。
     * @return 购买数量
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * 获取商品单价。
     * @return 单价(元)
     */
    public double getUnitPrice() {
        return unitPrice;
    }

    /**
     * 获取下单客户。
     * @return 客户名
     */
    public String getCustomer() {
        return customer;
    }

    /**
     * 获取订单状态。
     * @return 状态文字,如 "已支付"
     */
    public String getStatus() {
        return status;
    }

    /**
     * 修改订单状态:只有应用服务在编排流程中调用。
     * @param status 新状态,如 "已支付"/"已取消"
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 重写 toString:便于演示打印订单快照。
     * @return 形如 Order[SO-1, 机械键盘x2, 1198.0元, 张三, 已支付] 的字符串
     */
    @Override
    public String toString() {
        return "Order[" + orderNo + ", " + itemName + "x" + quantity + ", " + (quantity * unitPrice) + "元, " + customer + ", " + status + "]";
    }
}
