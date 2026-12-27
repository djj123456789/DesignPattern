package com.example.designpattern.decorator;

/**
 * 【装饰器模式】（Decorator，结构型）——具体装饰器：燕麦
 * 意图：动态地给对象添加额外的职责，就增加功能来说，装饰器模式比继承更加灵活。
 * 角色：具体装饰器（ConcreteDecorator）——在转发被装饰对象职责的基础上追加自己的职责，
 *      客户端无需知道"加燕麦"是继承实现还是装饰实现，调用方式完全一致。
 * 类结构：继承抽象装饰器 CoffeeDecorator，在转发被装饰对象 cost / description
 *         结果的基础上追加"燕麦"的职责。
 * 设计思路：本类演示装饰器模式"新配料零侵入"的扩展性——菜单新增一种配料，
 *         只需新写一个装饰器类，具体组件 SimpleCoffee、抽象装饰器 CoffeeDecorator、
 *         已有装饰器 MilkDecorator / SugarDecorator 全部零改动；
 *         新装饰器天然与旧装饰器同链叠加（套在哪一层外面都行），这就是
 *         "继承做不到的运行期自由组合"。
 * 适用场景：单一配料的职责追加；系统需要频繁新增配料/选项且不想改动旧代码时。
 * 通俗理解：奶茶店新推出的一种加料"燕麦"——不用重新装修奶茶店、不用改任何旧配方，
 *         只需要新做一款燕麦杯托（新装饰器），套在任意一杯奶茶外面就能卖；
 *         和珍珠、椰果的杯托套在一起也毫无障碍，想加几层加几层。
 */
public class OatDecorator extends CoffeeDecorator {

    /**
     * 构造燕麦装饰器
     *
     * @param decoratedCoffee 被装饰的咖啡对象
     */
    public OatDecorator(Coffee decoratedCoffee) {
        super(decoratedCoffee);
    }

    /**
     * 加燕麦 +4 元：在被装饰对象价格之上追加燕麦的增量
     *
     * @return 叠加燕麦后的总价
     */
    @Override
    public double cost() {
        return super.cost() + 4.0;
    }

    /**
     * 描述追加燕麦
     *
     * @return 被装饰对象描述之后追加" + 燕麦"
     */
    @Override
    public String description() {
        return super.description() + " + 燕麦";
    }
}
