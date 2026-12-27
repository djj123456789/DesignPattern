package com.example.designpattern.decorator;

/**
 * 【装饰器模式】（Decorator，结构型）——具体装饰器：牛奶
 * 意图：动态地给对象添加额外的职责，就增加功能来说，装饰器模式比继承更加灵活。
 * 角色：具体装饰器（ConcreteDecorator）——在转发被装饰对象职责的基础上追加自己的职责，
 *      客户端无需知道"加奶"是继承实现还是装饰实现，调用方式完全一致。
 * 类结构：继承抽象装饰器 CoffeeDecorator，在转发被装饰对象 cost / description
 *         结果的基础上追加"牛奶"的职责。
 * 设计思路：具体装饰器只写自己的增量（+3 元、+ 牛奶），
 *         与糖等其他装饰器互不感知，可任意叠加、任意调换顺序。
 * 适用场景：单一配料的职责追加。
 * <p>
 * 通俗理解：加珍珠这一种料——套在任意一杯奶茶外面，
 *         收钱时先问里层"多少钱"，再加自己的料钱（+3 元）；
 *         报单时先拿里层的描述，再补一句" + 珍珠"。
 *         加料后还是那杯奶茶（接口不变），所以想加就加、互不打扰。
 */
public class MilkDecorator extends CoffeeDecorator {

    /**
     * 构造牛奶装饰器
     * @param decoratedCoffee 被装饰的咖啡对象
     */
    public MilkDecorator(Coffee decoratedCoffee) {
        super(decoratedCoffee);
    }

    /**
     * 加奶 +3 元：在被装饰对象价格之上追加牛奶的增量
     * @return 叠加牛奶后的总价
     */
    @Override
    public double cost() {
        return super.cost() + 3.0;
    }

    /**
     * 描述追加牛奶
     * @return 被装饰对象描述之后追加" + 牛奶"
     */
    @Override
    public String description() {
        return super.description() + " + 牛奶";
    }
}
