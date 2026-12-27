package com.example.designpattern.decorator;

/**
 * 【装饰器模式】（Decorator，结构型）——具体组件：原味咖啡
 * 意图：动态地给对象添加额外的职责，就增加功能来说，装饰器模式比继承更加灵活。
 * 角色：具体组件（ConcreteComponent）——被装饰的原始对象，只实现自身最基本的能力，
 *      对牛奶、糖等配料装饰功能一无所知。
 * 类结构：实现抽象组件 Coffee，是最内层的被装饰对象，
 *         运行期可被任意多个 CoffeeDecorator 层层包裹（牛奶 → 糖 → ……）。
 * 设计思路：具体组件保持纯粹——只定义基础价格与描述，配料全部外置到装饰器，
 *         组件代码永不因新增配料而修改。
 * 适用场景：最基础的商品/服务，需要在其上叠加各种可选项时。
 * <p>
 * 通俗理解：最里层的那杯原味奶茶——本体只懂自己的价格和名字，
 *         珍珠、椰果这些加料的事一概不管，全部交给外面的杯托（装饰器）负责，
 *         所以它永远干干净净、从不被修改。
 */
public class SimpleCoffee implements Coffee {

    /**
     * 基础价格：10 元
     * @return 原味咖啡的基础价格
     */
    @Override
    public double cost() {
        return 10.0;
    }

    /**
     * 基础描述
     * @return "原味咖啡"基础描述，后续由装饰器逐层追加
     */
    @Override
    public String description() {
        return "原味咖啡";
    }
}
