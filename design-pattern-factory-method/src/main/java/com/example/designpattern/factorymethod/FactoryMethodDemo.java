package com.example.designpattern.factorymethod;

/**
 * 【工厂方法模式】（Factory Method，创建型）——客户端演示类：用两个具体工厂演示"创建与使用分离"。
 * 意图：汽车/自行车工厂各自交付产品，展示客户端如何只依赖抽象接口完成整个流程。
 * 新增产品只需新增一个工厂子类，无需修改既有代码（开闭原则：对扩展开放、对修改关闭）。
 * 运行方式：java com.example.designpattern.factorymethod.FactoryMethodDemo
 * 类结构：本类是模式的"客户端 Client"入口；具体工厂等角色由同包独立类承担——
 * ProductAFactory / ProductBFactory（角色：具体工厂 ConcreteCreator，均继承抽象工厂
 * ProductFactory），分别创建具体产品 ProductA / ProductB；main 中通过抽象工厂类型变量
 * 调用 deliver()，形成"客户端 → 抽象工厂 → 具体工厂 → 具体产品"的调用链。
 * 设计思路：把具体工厂拆成与客户端同包的独立类，贴近真实项目"一个类一个文件"的
 * 组织方式、职责清晰；而主流程中变量统一声明为 ProductFactory 抽象类型，恰好证明
 * 客户端对具体工厂、具体产品零感知——替换或新增工厂时 main 流程的写法不用改。
 * 适用场景：作为工厂方法模式的教学演示入口；实际项目中客户端同样应以抽象工厂类型
 * 持有工厂引用，只在装配阶段（如配置、依赖注入）才触碰具体工厂类。
 * 通俗理解：工厂方法模式 = "连锁店加盟"——总部（ProductFactory）规定统一的
 * "制作 + 交付"流程，各家加盟店（具体工厂）只决定卖什么产品：ProductAFactory 拍板
 * 卖汽车，ProductBFactory 拍板卖自行车；客户的下单与收货流程（deliver）完全一致，
 * 而新开一家加盟店不影响任何老店。
 */
public class FactoryMethodDemo {

    /**
     * 演示入口：按"汽车工厂 → 自行车工厂"的顺序各交付一次产品。
     * 全程只用抽象工厂 ProductFactory 与抽象产品 Product 类型编程，
     * 以此验证工厂方法模式的核心特征：调用方不感知具体产品类。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 工厂方法模式（FactoryMethod）演示 ==========");

        // 1. 汽车工厂：交付汽车
        // 演示特征一：变量声明为抽象工厂类型 ProductFactory，客户端只依赖抽象接口，
        // 不感知具体工厂 ProductAFactory 与具体产品 ProductA
        ProductFactory carFactory = new ProductAFactory();
        carFactory.deliver();

        // 2. 自行车工厂：交付自行车
        // 演示特征二：换一个具体工厂赋给同类型的抽象工厂变量，交付流程完全复用，
        // 说明模板方法 deliver() 让"创建 + 交付"逻辑只写一份、所有工厂共享
        ProductFactory bicycleFactory = new ProductBFactory();
        bicycleFactory.deliver();

        // 3. 新增产品（如卡车）只需新增 TruckFactory 子类，既有工厂与产品代码零改动
        // 演示特征三：工厂方法模式遵循开闭原则——扩展新产品对既有类零侵入
        System.out.println("新增产品只需新增工厂子类，不用修改既有代码——对扩展开放，对修改关闭。");

        // 4. 实际新增第三个工厂：卡车工厂——只新增 ProductC 与 TruckFactory 两个新类
        // 演示特征四：把第 3 步的结论落地验证——再扩一种产品（卡车），既有工厂与产品代码零改动，
        // 交付流程（模板方法 deliver）一行不改，直接复用
        ProductFactory truckFactory = new TruckFactory();
        truckFactory.deliver();

        System.out.println("==================================================");
    }
}
