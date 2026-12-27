package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）——具体访问者：全场打折（新增操作，元素类一行未改）
 * <p>
 * 角色：具体访问者（ConcreteVisitor），访问者模式四大角色之一。
 * 类结构：实现访问者接口 Visitor（接口＝约定类必须提供哪些方法的合同），持有折扣
 *         率；由演示类 VisitorDemo 创建，元素（BookElement/FruitElement）在
 *         accept() 中回调 visit() 分别打折计价。
 * 设计思路：在不动任何元素类的前提下叠加"打折"新操作——这正是访问者模式的核心价值：
 *         对稳定结构增加新操作、符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：促销打折、满减、会员价等对同一批元素叠加新业务规则的场景。
 * 通俗理解：DiscountVisitor 就像"打折收银员"——和正常价收银员
 *         （ShoppingCartVisitor）面对完全相同的商品，只是算账时多乘一个折扣；商家
 *         要搞促销，不用改造任何商品（元素），换个收银员（访问者）上岗即可。
 */
public class DiscountVisitor implements Visitor {

    /** 折扣率：如 0.9 表示九折 */
    private final double discount;

    /**
     * 构造打折访问者
     * @param discount 折扣率（如 0.9 表示九折）
     */
    public DiscountVisitor(double discount) {
        this.discount = discount;
    }

    /**
     * 访问图书：按"单价 × 数量 × 折扣"计算折后价
     * @param book 被访问的图书元素
     */
    @Override
    public void visit(BookElement book) {
        // 图书打折：单价 × 数量 × 折扣——元素数据不变，仅访问者规则不同
        double cost = book.getPrice() * book.getQuantity() * discount;
        System.out.println("  图书《" + book.getName() + "》 打" + (int) (discount * 10)
                + "折后 = " + cost + " 元");
    }

    /**
     * 访问水果：按"单价 × 重量 × 折扣"计算折后价
     * @param fruit 被访问的水果元素
     */
    @Override
    public void visit(FruitElement fruit) {
        // 水果打折：单价 × 重量 × 折扣——元素数据不变，仅访问者规则不同
        double cost = fruit.getPrice() * fruit.getWeight() * discount;
        System.out.println("  水果" + fruit.getName() + " 打" + (int) (discount * 10)
                + "折后 = " + cost + " 元");
    }
}
