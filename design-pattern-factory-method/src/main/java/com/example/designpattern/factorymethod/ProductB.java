package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——具体产品：自行车（Bicycle）。
 * 意图：实现抽象产品接口，提供"自行车"这一具体产品的名称与价格。
 * 角色：具体产品（ConcreteProduct）
 * 类结构：本类实现抽象产品 Product 接口，在模式中扮演"具体产品 ConcreteProductB"
 * 角色。它与 ProductA 地位平行、实现同一接口，由具体工厂 ProductBFactory
 * （同包独立类）的工厂方法 createProduct() 创建，再被
 * ProductFactory.deliver() 以抽象类型 Product 调用。
 * 设计思路：自行车与汽车共享同一抽象契约、却各带各的名称与价格，工厂与调用方只
 * 依赖 Product 接口即可统一处理；作为第二个具体产品，它与 ProductA 一起证明抽象
 * 产品接口的可扩展性——新增产品类不影响既有产品与工厂代码。
 * 适用场景：系统需要"自行车"这一具体产品、并希望它参与工厂方法模式的统一创建与
 * 交付时使用；实际开发中同一抽象产品下的任意新增品类都可照此实现。
 * 通俗理解：ProductB 就像菜单上的"鱼肉汉堡"——和鸡肉汉堡（ProductA）用同一张菜单
 * （Product 接口），只是名字与价格不同；它由加盟店 B（ProductBFactory）制作，顾客
 * 点单时只说"来份汉堡"（面向接口），上桌的是什么口味由加盟店说了算。
 */
public class ProductB implements Product {

    /**
     * 返回自行车的产品名称。
     * 这是抽象产品契约在"自行车"这个具体产品上的落地实现。
     *
     * @return 自行车名称"自行车 Bicycle"
     */
    @Override
    public String name() {
        // 直接返回产品名称字面量——与汽车共享同一抽象契约，各自给出自己的名字
        return "自行车 Bicycle";
    }

    /**
     * 返回自行车的售价。
     * 工厂的 deliver() 交付流程会统一打印该价格，调用方无需关心价格从哪里来。
     *
     * @return 自行车售价，单位：元
     */
    @Override
    public double price() {
        // 以固定售价直接返回——远低于汽车价格，体现不同具体产品对同一契约的差异化实现
        return 3000.0;    // 售价 3000 元
    }
}
