package com.example.designpattern.decorator;

/**
 * 【装饰器模式】（Decorator，结构型）——具体装饰器：打包袋
 * 意图：动态地给对象添加额外的职责，就增加功能来说，装饰器模式比继承更加灵活。
 * 角色：具体装饰器（ConcreteDecorator）——追加"打包带走"这一非配料类职责，
 *      证明装饰器不只能加"同种性质"的职责（配料），还能加"服务类"职责（打包）。
 * 类结构：继承抽象装饰器 CoffeeDecorator，在转发被装饰对象 cost / description
 *         结果的基础上追加"打包"的职责。
 * 设计思路：本类与 OatDecorator 形成互补示范——装饰器可叠加的职责不限于"同一类增量"：
 *         燕麦是配料（食品属性），打包是服务（交付属性），两者都能以装饰器形式
 *         套在同一杯咖啡上，说明装饰器模式适用于"任意可追加职责"的场景；
 *         也再次印证：新职责只加新类，旧类一律不动。
 * 适用场景：需要给对象追加与业务属性性质不同的附加服务（打包、发票、会员折扣）时。
 * 通俗理解：奶茶店里的"打包袋"——和加料不是一回事，但同样可以套在最外层：
 *         先问里层要多少钱、什么内容，再加 1 元打包费、补一句" + 打包"；
 *         加料杯托和打包袋一层套一层，最终交付的还是一杯"奶茶"（接口不变）。
 */
public class TakeawayDecorator extends CoffeeDecorator {

    /**
     * 构造打包装饰器
     *
     * @param decoratedCoffee 被装饰的咖啡对象
     */
    public TakeawayDecorator(Coffee decoratedCoffee) {
        super(decoratedCoffee);
    }

    /**
     * 打包 +1 元：在被装饰对象价格之上追加打包服务的增量
     *
     * @return 叠加打包服务后的总价
     */
    @Override
    public double cost() {
        return super.cost() + 1.0;
    }

    /**
     * 描述追加打包
     *
     * @return 被装饰对象描述之后追加" + 打包"
     */
    @Override
    public String description() {
        return super.description() + " + 打包";
    }
}
