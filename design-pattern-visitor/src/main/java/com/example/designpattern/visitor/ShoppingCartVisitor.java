package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）——具体访问者：购物车计价
 * <p>
 * 角色：具体访问者（ConcreteVisitor），访问者模式四大角色之一。
 * 类结构：实现访问者接口 Visitor（接口＝约定类必须提供哪些方法的合同），维护累计
 *         总价字段；由演示类 VisitorDemo 创建，元素（BookElement/FruitElement）在
 *         accept() 中回调 visit()，按元素类型分别计价并累加。
 * 设计思路：计价操作集中在访问者中，元素类只提供数据；若以后新增"统计重量"等操作，
 *         只需新增访问者，本类与元素类都不改（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：需要对购物车统一计价、汇总的收银结算操作。
 * 计价规则：图书按"单价×数量"，水果按"单价×重量"，并累加总价。
 * 通俗理解：ShoppingCartVisitor 就像"正常价收银员"——商品（元素）把价格数据报给他，
 *         他按"图书＝单价×本数、水果＝单价×斤数"的规矩算账并累加总价；换成打折
 *         收银员（DiscountVisitor），商品还是同样的商品，只是算账的规矩不同。
 */
public class ShoppingCartVisitor implements Visitor {

    /** 累计总价 */
    private double total;

    /**
     * 访问图书：按"单价 × 数量"计价并累加总价
     * @param book 被访问的图书元素
     */
    @Override
    public void visit(BookElement book) {
        // 图书计价：单价 × 数量——计价公式与数据取值都来自元素，操作逻辑留在访问者
        double cost = book.getPrice() * book.getQuantity();
        total += cost;
        System.out.println("  图书《" + book.getName() + "》 单价 " + book.getPrice()
                + " 元 × " + book.getQuantity() + " 本 = " + cost + " 元");
    }

    /**
     * 访问水果：按"单价 × 重量"计价并累加总价
     * @param fruit 被访问的水果元素
     */
    @Override
    public void visit(FruitElement fruit) {
        // 水果计价：单价 × 重量——重载分派保证水果走本方法而非图书方法
        double cost = fruit.getPrice() * fruit.getWeight();
        total += cost;
        System.out.println("  水果" + fruit.getName() + " 单价 " + fruit.getPrice()
                + " 元/斤 × " + fruit.getWeight() + " 斤 = " + cost + " 元");
    }

    /**
     * 获取累计总价
     * @return 购物车累计总价（元）
     */
    public double getTotal() {
        return total;
    }
}
