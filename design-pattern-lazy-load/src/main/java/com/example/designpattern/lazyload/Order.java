package com.example.designpattern.lazyload;

/**
 * 【懒加载模式】(Lazy Load,PoEAA 架构类)——订单:懒加载要"延迟加载"的那份真实数据
 * 角色:数据对象(Data Object)——本模式中"被延迟加载"的数据单元。
 * 类结构:订单包含 id(编号)、content(内容)、amount(金额)三个只读字段;
 *         被 OrderRepository 以列表形式存放(模拟数据库表 t_order 中的行),
 *         被 LazyOrderList/SupplierLazyOrderList 延迟加载并缓存,最终由 Customer.getOrders() 交给调用方。
 * 设计思路:订单是"重"数据(相对客户基本信息而言,查一次要访问数据库、还可能几十条);
 *         把订单建模为独立数据对象,客户聚合(白话:把关系紧密的一组对象捆在一起的整体)持有它时
 *         不立刻加载,而是用懒加载列表代理(白话:替身,先占着位置、等真要用了才去取真身)推迟到首次访问。
 * 适用场景:真实框架中对应数据库表的一行——Hibernate 实体、MyBatis 查询结果映射成的 POJO(简单 Java 对象)。
 * 通俗理解:点外卖到店取——菜(订单数据)不是一进店就全做好摆上桌,
 *         你开口要哪道(首次访问 getOrders)才现做(真正查询数据库)。
 */
public class Order {

    /** 订单编号:模拟数据库主键 */
    private final int id;

    /** 订单内容:订单的核心业务数据 */
    private final String content;

    /** 订单金额(元) */
    private final double amount;

    /**
     * 构造订单:数据对象只需一次填好全部字段
     * @param id 订单编号
     * @param content 订单内容
     * @param amount 订单金额(元)
     */
    public Order(int id, String content, double amount) {
        this.id = id;
        this.content = content;
        this.amount = amount;
    }

    /**
     * 获取订单编号
     * @return 订单编号
     */
    public int getId() {
        return id;
    }

    /**
     * 获取订单内容
     * @return 订单内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 获取订单金额
     * @return 订单金额(元)
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 重写 toString:便于演示时直接打印订单对象
     * @return 形如 Order[id=101, content=宫保鸡丁, amount=32.0元] 的字符串
     */
    @Override
    public String toString() {
        return "Order[id=" + id + ", content=" + content + ", amount=" + amount + "元]";
    }
}
