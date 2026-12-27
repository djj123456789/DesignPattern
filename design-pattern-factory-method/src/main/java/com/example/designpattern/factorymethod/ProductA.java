package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——具体产品：汽车（Car）。
 * 意图：实现抽象产品接口，提供"汽车"这一具体产品的名称与价格。
 * 角色：具体产品（ConcreteProduct）
 * 类结构：本类实现抽象产品 Product 接口，在模式中扮演"具体产品 ConcreteProductA"
 * 角色。它不是被客户端直接 new 出来的，而是由具体工厂 ProductAFactory
 * （同包独立类）的工厂方法 createProduct() 创建，再经
 * ProductFactory.deliver() 以抽象类型 Product 调用 name()/price()——调用方全程
 * 只面对抽象接口。
 * 设计思路：产品的实例化逻辑与交付流程完全下沉到工厂一侧，本类只负责回答"汽车
 * 叫什么、卖多少钱"这类自身业务；工厂与调用方都不关心汽车的具体实现细节，
 * 从而把"创建"与"使用"解耦。
 * 适用场景：当系统需要一个具体的"汽车"产品、且希望它被工厂方法统一创建与交付时，
 * 就编写这样的具体产品类；将来新增"卡车"等其他产品，只需仿照本类再实现 Product 即可。
 * 通俗理解：ProductA 就像菜单上的"鸡肉汉堡"——它只负责如实回答"我叫什么、卖多少钱"，
 * 谁来做它、怎么端上桌，全是加盟店 A（ProductAFactory）的事；顾客按菜单点它就行，
 * 不用进后厨。
 */
public class ProductA implements Product {

    /**
     * 返回汽车的产品名称。
     * 这是抽象产品契约在"汽车"这个具体产品上的落地实现。
     *
     * @return 汽车名称"汽车 Car"
     */
    @Override
    public String name() {
        // 直接返回产品名称字面量——名称是产品的固有属性，无需额外计算逻辑
        return "汽车 Car";
    }

    /**
     * 返回汽车的售价。
     * 工厂的 deliver() 交付流程会统一打印该价格，调用方无需直接 new 汽车对象来获取。
     *
     * @return 汽车售价，单位：元
     */
    @Override
    public double price() {
        // 以固定售价直接返回，不做额外计算——具体产品只需如实回答"自己卖多少钱"
        return 200000.0;    // 售价 20 万元
    }
}
