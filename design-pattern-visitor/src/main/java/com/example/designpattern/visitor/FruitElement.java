package com.example.designpattern.visitor;

/**
 * 【访问者模式】（Visitor，行为型）——具体元素：水果，保存自身数据并把自己交给访问者处理
 * <p>
 * 意图：表示一个作用于某对象结构中的各元素的操作，使你可以在不改变各元素类的前提下
 *      定义作用于这些元素的新操作。
 * 角色：具体元素（ConcreteElement），访问者模式四大角色之一。
 * 类结构：实现 Element 接口，持有水果名/单价/重量的业务数据并提供 getter 供访问者读取；
 *         在 accept() 中回调 visitor.visit(this) 完成第二次分派，
 *         把对自身的处理逻辑完全交给访问者。
 * 设计思路：数据（元素）与操作（访问者）分离，元素只暴露数据访问接口；
 *         计价、打折等操作全部由访问者实现，新增操作不需要修改本类。
 * 适用场景：购物车中的水果商品、语法树节点等需要被多种操作反复处理的元素。
 */
public class FruitElement implements Element {

    /** 水果名 */
    private final String name;

    /** 单价（元/斤） */
    private final double price;

    /** 重量（斤） */
    private final double weight;

    /**
     * 构造水果元素
     * @param name 水果名
     * @param price 单价（元/斤）
     * @param weight 重量（斤）
     */
    public FruitElement(String name, double price, double weight) {
        this.name = name;
        this.price = price;
        this.weight = weight;
    }

    /**
     * 获取水果名
     * @return 水果名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取单价
     * @return 单价（元/斤）
     */
    public double getPrice() {
        return price;
    }

    /**
     * 获取重量
     * @return 重量（斤）
     */
    public double getWeight() {
        return weight;
    }

    /**
     * 接受访问者：回调 visitor.visit(this) 完成第二次分派
     * @param visitor 访问者对象
     */
    @Override
    public void accept(Visitor visitor) {
        // 第二次分派：把"自己"交给访问者处理，由 visit 的重载定位到水果逻辑
        visitor.visit(this);
    }
}
