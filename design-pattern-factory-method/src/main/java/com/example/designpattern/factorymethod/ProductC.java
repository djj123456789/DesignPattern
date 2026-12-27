package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——具体产品：卡车（Truck）。
 * 意图：实现抽象产品接口，提供"卡车"这一具体产品的名称与价格。
 * 角色：具体产品（ConcreteProduct）
 * 类结构：本类实现抽象产品 Product 接口，在模式中扮演"具体产品 ConcreteProductC"
 * 角色。它不是被客户端直接 new 出来的，而是由具体工厂 TruckFactory
 * （同包独立类）的工厂方法 createProduct() 创建，再经
 * ProductFactory.deliver() 以抽象类型 Product 调用 name()/price()——调用方全程
 * 只面对抽象接口。
 * 设计思路：作为第三个具体产品，本类与 ProductA/ProductB 共享同一抽象契约，只是
 * 名称与价格不同；新增本类时既有的抽象产品、抽象工厂、具体工厂全部零改动，恰好
 * 验证工厂方法模式"再扩一种产品，既有代码零改动"的开闭原则（对扩展开放、对修改
 * 关闭）。
 * 适用场景：当系统需要一个具体的"卡车"产品、且希望它被工厂方法统一创建与交付时，
 * 就编写这样的具体产品类；将来再新增其他产品，只需仿照本类再实现 Product 即可。
 * 通俗理解：ProductC 就像菜单上新加的"牛肉汉堡"——老菜单（Product 接口）一个字不用改，
 * 新开一家加盟店（TruckFactory）就能上架，验证了"加新品不改老规矩"（开闭原则）；
 * 它自己依旧只负责报名字和价格。
 */
public class ProductC implements Product {

    /**
     * 返回卡车的产品名称。
     * 这是抽象产品契约在"卡车"这个具体产品上的落地实现。
     *
     * @return 卡车名称"卡车 Truck"
     */
    @Override
    public String name() {
        // 直接返回产品名称字面量——与汽车、自行车共享同一抽象契约，各自给出自己的名字
        return "卡车 Truck";
    }

    /**
     * 返回卡车的售价。
     * 工厂的 deliver() 交付流程会统一打印该价格，调用方无需关心价格从哪里来。
     *
     * @return 卡车售价，单位：元
     */
    @Override
    public double price() {
        // 以固定售价直接返回——比汽车更贵，体现不同具体产品对同一契约的差异化实现
        return 500000.0;    // 售价 50 万元
    }
}
