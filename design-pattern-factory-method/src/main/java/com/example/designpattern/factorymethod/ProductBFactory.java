package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——具体工厂：生产自行车（ProductB）。
 * 角色：具体工厂（ConcreteCreator）
 * 类结构：与 ProductAFactory 平行，继承同一抽象工厂 ProductFactory，仅工厂方法
 * 返回的产品不同（ProductB）；同样复用父类 deliver() 交付流程，由演示类
 * FactoryMethodDemo 的 main 通过抽象工厂类型变量 bicycleFactory 调用。
 * 设计思路：两个具体工厂代码结构完全一致、只是产品不同，说明工厂方法模式的扩展
 * 成本极低——增加一种产品，只需增加一个这样的小工厂类，父类与客户端零改动。
 * 适用场景：任何需要"自行车"这一具体产品的场景（如本示例的自行车交付流程）；
 * 与 ProductAFactory 并列，共同展示同一抽象工厂的多种子类实现。
 * 通俗理解：ProductBFactory 就像连锁快餐的"加盟店 B"——与加盟店 A 使用完全相同的
 * 总部流程（模板方法 deliver），只是拍板的产品换成鱼肉汉堡（ProductB）；这正说明
 * 工厂方法模式的扩展成本极低：加一种产品，开一家新"加盟店"就够了，老店和客户
 * 都毫无感知。
 */
public class ProductBFactory extends ProductFactory {

    /**
     * 工厂方法实现：创建自行车产品。
     * 实例化逻辑被限制在本工厂方法内，父类与客户端都不知道具体 new 的是谁。
     *
     * @return 新创建的自行车产品对象（以抽象产品类型返回）
     */
    @Override
    public Product createProduct() {
        return new ProductB();
    }
}
