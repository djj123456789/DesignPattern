package com.example.designpattern.decorator;

/**
 * 【装饰器模式】(Decorator，结构型)——模式演示类：咖啡店点单——原味咖啡 10 元，加奶 +3 元、加糖 +2 元，
 * 运行时任意叠加配料并支持重复装饰，已有类一行不改。
 * 角色：客户端（Client）——模式的使用者，只面向 Coffee 接口点单，不关心配料实现细节。
 * 类结构：本演示类作为程序入口兼客户端角色，创建具体组件 SimpleCoffee 后，
 *         依次用 MilkDecorator / SugarDecorator / OatDecorator / TakeawayDecorator 包裹，
 *         再统一以接口方法打印订单；
 *         与 Coffee 接口、SimpleCoffee 组件、CoffeeDecorator 抽象装饰器协作完成演示。
 * 设计思路：继承在编译期就把行为固定（加奶咖啡、加糖咖啡……组合爆炸）；
 *         装饰器则在运行期动态组合（奶+糖、双份糖……），想加什么配料就套一层装饰器，
 *         已有类一行不改——解决"新配料出现就得改旧类或新建大量子类"的痛点。
 * 适用场景：需要在运行期灵活组合、重复叠加商品配料/包装/样式等职责时。
 * 演示场景：饮品店配料灵活组合计价。
 * <p>
 * 通俗理解：奶茶店点单实录——先点一杯原味奶茶，
 *         然后加珍珠、加椰果、再加一份椰果：每加一样料就套一层包装，
 *         加完后它还是那杯奶茶（接口不变），只是内容和价钱变了；
 *         想喝"椰果加珍珠"的，换个加料顺序立刻就有，不用新开一家店。
 * 运行方式：java com.example.designpattern.decorator.DecoratorDemo
 */
public class DecoratorDemo {

    /**
     * 程序入口：演示装饰器运行期动态叠加、重复装饰与任意组合
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 装饰器模式（Decorator）演示 ==========");

        // 1. 基础单品：原味咖啡 10 元
        //    演示特性：具体组件只实现最基本的能力，对配料装饰一无所知
        Coffee coffee = new SimpleCoffee();
        printOrder(coffee);

        // 2. 加一份奶：在原味咖啡外套一层 MilkDecorator
        //    演示特性：装饰器与组件实现同一接口，装饰前后变量类型、调用方式都不变
        coffee = new MilkDecorator(coffee);
        printOrder(coffee);

        // 3. 再加一份糖：在"奶咖"外套一层 SugarDecorator
        //    演示特性：不同装饰器可以连续叠加，形成"奶+糖"的装饰链
        coffee = new SugarDecorator(coffee);
        printOrder(coffee);

        // 4. 再加一份糖：SugarDecorator 可重复装饰，双层糖也毫无压力
        //    演示特性：同一个装饰器可以重复装饰（双份糖），继承无法做到
        coffee = new SugarDecorator(coffee);
        printOrder(coffee);

        // 5. 同样一杯原味咖啡，另一条装饰链：先糖后奶，顺序不同描述不同
        //    演示特性：装饰链可以任意调换顺序，且无需新增任何类
        Coffee another = new MilkDecorator(new SugarDecorator(new SimpleCoffee()));
        printOrder(another);

        // 6. 新增一种配料：燕麦 OatDecorator，只需新写一个装饰器类，已有组件/装饰器零改动
        //    演示特性：装饰器模式对扩展开放——新配料以新装饰器加入，套进既有装饰链照常叠加
        coffee = new OatDecorator(coffee);
        printOrder(coffee);

        // 7. 再来一层打包 TakeawayDecorator：配料类与服务类职责可同链叠加
        //    演示特性：多装饰器任意叠加——燕麦（配料）、打包（服务）与既有奶/糖装饰器无缝套接，
        //    此时链上已有四层装饰，而 SimpleCoffee 与旧装饰器代码一行未改
        coffee = new TakeawayDecorator(coffee);
        printOrder(coffee);

        System.out.println("==================================================");
    }

    /**
     * 打印订单详情：描述与总价
     * @param coffee 任意一层的咖啡对象（基础咖啡或被装饰后的咖啡），统一按接口调用
     */
    private static void printOrder(Coffee coffee) {
        System.out.printf("  订单：%s，总价 %.2f 元%n", coffee.description(), coffee.cost());
    }
}
