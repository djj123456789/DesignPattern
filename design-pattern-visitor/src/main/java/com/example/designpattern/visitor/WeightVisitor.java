package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）——具体访问者：称重统计（新增操作，元素类一行未改）
 * <p>
 * 角色：具体访问者（ConcreteVisitor），访问者模式四大角色之一。
 * 类结构：实现访问者接口 Visitor（接口＝约定类必须提供哪些方法的合同），维护累计
 *         总重量字段；由演示类 VisitorDemo 创建，元素（BookElement/FruitElement）在
 *         accept() 中回调 visit()，按元素类型分别统计重量并累加。
 * 设计思路：在不动任何元素类的前提下叠加"称重"第三个新操作——这正是访问者模式的
 *         核心价值：对稳定结构增加新操作、符合开闭原则（对扩展开放、对修改关闭）；
 *         称重规则完全由本访问者定义，元素类甚至不需要知道"重量"这个概念。
 * 适用场景：物流计重、运费估算等对同一批元素叠加新统计规则的场景。
 * 称重规则：图书元素本身没有重量字段，由本访问者按"每本 0.6 斤"折算；水果按
 *         元素自带的重量直接累加。
 * 通俗理解：WeightVisitor 就像"过磅员"——和收银员（ShoppingCartVisitor）面对完全
 *         相同的商品，只是他不管价格、只按自己的折算规矩称重量；货架上（元素）该
 *         是什么商品还是什么商品，一点不用改，多来一个过磅员（访问者）即可。
 */
public class WeightVisitor implements Visitor {

    /** 累计总重量（斤） */
    private double totalWeight;

    /**
     * 访问图书：按"每本 0.6 斤"折算重量并累加
     * @param book 被访问的图书元素
     */
    @Override
    public void visit(BookElement book) {
        // 图书元素没有重量字段，折算规则由访问者定义——元素类无需为"称重"做任何改动
        double weight = book.getQuantity() * 0.6;
        totalWeight += weight;
        System.out.println("  图书《" + book.getName() + "》 " + book.getQuantity()
                + " 本 × 0.6 斤/本 = " + weight + " 斤");
    }

    /**
     * 访问水果：按元素自带的重量直接累加
     * @param fruit 被访问的水果元素
     */
    @Override
    public void visit(FruitElement fruit) {
        // 水果自带重量字段，直接取值累加——不同元素类型走不同重载，统计逻辑互不干扰
        totalWeight += fruit.getWeight();
        System.out.println("  水果" + fruit.getName() + " " + fruit.getWeight() + " 斤");
    }

    /**
     * 获取累计总重量
     * @return 购物车累计总重量（斤）
     */
    public double getTotalWeight() {
        return totalWeight;
    }
}
