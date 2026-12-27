package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——具体工厂：生产汽车（ProductA）。
 * 角色：具体工厂（ConcreteCreator）
 * 类结构：继承抽象工厂 ProductFactory，只实现工厂方法 createProduct() 决定
 * "生产汽车"，创建出的 ProductA 以抽象产品 Product 类型返回；交付流程全部复用
 * 父类模板方法 deliver()，由演示类 FactoryMethodDemo 的 main 通过抽象工厂类型
 * 变量 carFactory 调用。
 * 设计思路：把"生产哪种产品"这一唯一变化点集中在工厂方法里，让父类的模板方法
 * 保持稳定；客户端只关心"能拿到一个 Product"，它具体是汽车还是别的产品，
 * 完全由本工厂说了算。
 * 适用场景：任何需要"汽车"这一具体产品的场景（如本示例的汽车交付流程）；
 * 实际项目中对应某种产品的专属生产线/车间。
 * 通俗理解：ProductAFactory 就像连锁快餐的"加盟店 A"——总部（抽象工厂
 * ProductFactory）规定了统一的"制作 + 交付"流程（模板方法 deliver），加盟店只负责
 * 拍板"我这卖鸡肉汉堡（ProductA）"；想开一家卖鱼肉汉堡的店，只需新开一家加盟店 B
 * （ProductBFactory），总部的流程和客户一个都不用改。
 */
public class ProductAFactory extends ProductFactory {

    /**
     * 工厂方法实现：创建汽车产品。
     * 只有这里知道要 new 的是 ProductA——产品实例化细节被牢牢限制在具体工厂内部。
     *
     * @return 新创建的汽车产品对象（以抽象产品类型返回）
     */
    @Override
    public Product createProduct() {
        return new ProductA();
    }
}
