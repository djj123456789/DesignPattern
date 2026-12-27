package com.example.designpattern.decorator;

/**
 * 【装饰器模式】（Decorator，结构型）——抽象装饰器：咖啡装饰器
 * 意图：动态地给对象添加额外的职责，就增加功能来说，装饰器模式比继承更加灵活。
 * 角色：抽象装饰器（Decorator）——实现组件接口并持有组件引用，
 *      为所有具体装饰器提供"转发给被装饰对象"的骨架，装饰器可层层嵌套。
 * 类结构：本抽象类实现 Coffee 并聚合被装饰对象 decoratedCoffee，
 *         具体装饰器 MilkDecorator / SugarDecorator 继承本类，在转发结果上追加自身职责。
 * 设计思路：装饰器与被装饰对象实现同一接口，因此装饰器本身还可以再被装饰——
 *         嵌套结构带来"运行期任意组合、重复叠加职责"的能力，这是继承做不到的。
 * 适用场景：配料、包装、样式等可叠加、可重复的职责需要动态组合时。
 * 优点：装饰类与被装饰类可独立发展，运行期可任意叠加、重复装饰，避免继承造成的子类组合爆炸；
 * 缺点：装饰链过长会产生较多小对象，排查问题时不如继承直观。
 * Spring 对照：Spring AOP 的 TransactionInterceptor 在目标 service 方法前后追加
 *             开启/提交事务等职责，即是对目标 bean 的"装饰"；
 *             JDK 的 BufferedReader 包装 Reader、InputStreamReader 包装 InputStream
 *             同样是装饰器模式的典型应用。
 * <p>
 * 通俗理解：奶茶的加料杯托——杯托里还套着一个杯子，
 *         被套的可以是原味奶茶，也可以是"已经套了珍珠杯托的奶茶"。
 *         收款和报单时，杯托先问里层要结果，再把自己的料钱加上，
 *         这种"层层转发（把方法调用原样交给里层对象处理）再各自加料"的套娃结构，
 *         就是装饰器能无限加料、加料后还是那杯奶茶的原因。
 */
public abstract class CoffeeDecorator implements Coffee {

    /** 被装饰的咖啡对象：装饰器持有组件引用 */
    protected Coffee decoratedCoffee;

    /**
     * 构造传入被装饰对象：装饰器可层层嵌套
     * @param decoratedCoffee 被装饰的咖啡（可能是具体组件，也可能是另一层装饰器）
     */
    public CoffeeDecorator(Coffee decoratedCoffee) {
        this.decoratedCoffee = decoratedCoffee;
    }

    /**
     * 默认转发：价格委托给被装饰对象，具体装饰器在此基础上追加
     * @return 被装饰对象计算出的价格
     */
    @Override
    public double cost() {
        return decoratedCoffee.cost();
    }

    /**
     * 默认转发：描述委托给被装饰对象，具体装饰器在此基础上追加
     * @return 被装饰对象拼接出的描述
     */
    @Override
    public String description() {
        return decoratedCoffee.description();
    }
}
