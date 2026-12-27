package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——抽象工厂：声明创建产品的工厂方法，并固定"创建+交付"流程。
 * 意图：声明工厂方法 createProduct()，并通过非抽象模板方法 deliver() 固定"创建+交付"流程。
 * 角色：抽象工厂（Creator）
 * 类结构：本抽象类在模式中扮演"抽象工厂 Creator"角色，是整条调用链的中枢：具体工厂
 * ProductAFactory / ProductBFactory（同包独立类）继承本类并实现
 * createProduct() 决定"生产哪种产品"；客户端 FactoryMethodDemo 只面向本抽象类编程、
 * 调用 deliver() 完成交付，从不关心具体工厂与具体产品是谁。
 * 设计思路：把"创建哪个具体产品"的决策延迟到子类实现，把"创建之后做什么"（统一交付
 * 流程）固化在抽象类的模板方法中——子类可以自由决定产品类型，所有工厂又共享同一套
 * 交付行为，解决了每个工厂各自为政、交付代码四处复制粘贴的痛点。
 * 适用场景：业务中存在固定的创建后处理流程（如质检、交付、入库），而具体创建的对象
 * 类型多种多样时，就抽象出这样的工厂基类；新增产品类型只需新增工厂子类。
 * 通俗理解：ProductFactory 就像连锁快餐的"总部"——总部把"制作 + 上菜"（创建 + 交付）
 * 的流程定成统一规范（模板方法 deliver），各家加盟店（ProductAFactory 等）只需拍板
 * "我这卖什么汉堡"（实现 createProduct）；总部不知道也不关心每家店卖什么，流程照常运转。
 */
public abstract class ProductFactory {

    /**
     * 工厂方法：具体生产哪种产品由子类决定。
     * 这是本模式的核心——调用方不直接 new 产品，而是通过该方法间接获得产品，
     * 从而把产品实例化逻辑从调用方下沉到具体工厂。
     *
     * @return 创建出的抽象产品实例（运行时实际是某个具体产品对象）
     */
    public abstract Product createProduct();

    /**
     * 模板方法：固定"创建 + 交付"流程，子类只需实现 createProduct() 即可复用。
     * 这里只通过抽象产品接口的 name()/price() 获取信息，说明抽象工厂不依赖任何
     * 具体产品类——将来新增产品类型，本方法一行都不用改。
     */
    public void deliver() {
        // 第一步：调用工厂方法创建产品——"创建哪种"由子类决定，本方法只负责创建之后的固定流程
        Product product = createProduct();
        // 第二步：统一交付——通过抽象产品接口读取名称与价格，避免与具体产品类耦合
        System.out.println("交付产品：" + product.name() + "，售价 " + product.price() + " 元");
    }
}
