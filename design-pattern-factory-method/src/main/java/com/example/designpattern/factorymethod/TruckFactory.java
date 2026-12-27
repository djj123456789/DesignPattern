package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——具体工厂：生产卡车（ProductC）。
 * 角色：具体工厂（ConcreteCreator）
 * 类结构：与 ProductAFactory/ProductBFactory 平行，继承同一抽象工厂 ProductFactory，
 * 仅工厂方法返回的产品不同（ProductC）；同样复用父类 deliver() 交付流程，由演示类
 * FactoryMethodDemo 的 main 通过抽象工厂类型变量 truckFactory 调用。
 * 设计思路：作为第三个具体工厂，本类新增时父类 ProductFactory、既有工厂与既有产品
 * 全部零改动——再次证明工厂方法模式的扩展成本极低：增加一种产品，只需增加一个这样
 * 的小工厂类（开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：任何需要"卡车"这一具体产品的场景（如本示例的卡车交付流程）；
 * 与 ProductAFactory/ProductBFactory 并列，共同展示同一抽象工厂的多种子类实现。
 * 通俗理解：TruckFactory 就像连锁快餐的"加盟店 C"——与加盟店 A/B 使用完全相同的
 * 总部流程（模板方法 deliver），只是拍板的产品换成卡车；这正说明工厂方法模式的
 * 扩展成本极低：加一种产品，开一家新"加盟店"就够了，老店和客户都毫无感知。
 */
public class TruckFactory extends ProductFactory {

    /**
     * 工厂方法实现：创建卡车产品。
     * 实例化逻辑被限制在本工厂方法内，父类与客户端都不知道具体 new 的是谁。
     *
     * @return 新创建的卡车产品对象（以抽象产品类型返回）
     */
    @Override
    public Product createProduct() {
        return new ProductC();
    }
}
