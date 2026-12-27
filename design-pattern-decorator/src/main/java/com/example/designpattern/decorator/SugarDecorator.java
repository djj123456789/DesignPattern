package com.example.designpattern.decorator;

/**
 * 【装饰器模式】（Decorator，结构型）——具体装饰器：糖
 * 意图：动态地给对象添加额外的职责，就增加功能来说，装饰器模式比继承更加灵活。
 * 角色：具体装饰器（ConcreteDecorator）——同一装饰器可重复嵌套（双份糖），
 *      体现运行期灵活组合，这是继承无法做到的（无法继承同一个类两次）。
 * 类结构：继承抽象装饰器 CoffeeDecorator，在转发被装饰对象 cost / description
 *         结果的基础上追加"糖"的职责。
 * 设计思路：具体装饰器只写自己的增量（+2 元、+ 糖），重复装饰天然支持——
 *         同一杯咖啡可以套两层 SugarDecorator 实现"双份糖"。
 * 适用场景：单一配料的职责追加，且该配料允许加多份时。
 * <p>
 * 通俗理解：加椰果这一种料——和珍珠一样套在奶茶外面，
 *         钱加 +2 元、描述补" + 椰果"；
 *         而且椰果爱加几份加几份（同一个装饰器可以重复套），
 *         就像"加料后还是那杯奶茶，料可以无限加"，这是继承做不到的。
 */
public class SugarDecorator extends CoffeeDecorator {

    /**
     * 构造糖装饰器
     * @param decoratedCoffee 被装饰的咖啡对象
     */
    public SugarDecorator(Coffee decoratedCoffee) {
        super(decoratedCoffee);
    }

    /**
     * 加糖 +2 元：在被装饰对象价格之上追加糖的增量
     * @return 叠加糖后的总价
     */
    @Override
    public double cost() {
        return super.cost() + 2.0;
    }

    /**
     * 描述追加糖
     * @return 被装饰对象描述之后追加" + 糖"
     */
    @Override
    public String description() {
        return super.description() + " + 糖";
    }
}
