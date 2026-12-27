package com.example.designpattern.flyweight;

/**
 * 【享元模式】（Flyweight，结构型）——具体享元：圆形
 * 意图：运用共享技术有效地支持大量细粒度对象的复用，将对象状态分为内部状态（共享）与外部状态（传入）。
 * 角色：具体享元（ConcreteFlyweight）
 * 类结构：实现抽象享元 Shape，被享元工厂 ShapeFactory 按颜色（内部状态）缓存复用；
 *         外部状态（坐标 x、y）每次绘制时经 draw 参数传入，不保存在对象里。
 * 设计思路：颜色 final 且构造后不可变，保证同一实例被多方共享时状态不会被污染，
 *         这是享元对象能被安全共享的前提。
 * 适用场景：颜色、字体、纹理等变化少、可枚举、可被大量对象共用的内部状态。
 * 优点：颜色作为内部状态被共享，画 1 万个红圆只需 1 个 Circle 对象，内存占用与圆的数量解耦；
 * 缺点：内部状态必须不可变，否则一处修改会"污染"所有共享同一实例的调用方。
 * Spring 对照：Spring 默认 scope="singleton" 的 bean 即享元——所有注入点共享同一实例；
 *             JDK 的 Integer.valueOf() 对 -128~127 的整数缓存也是同一思想。
 * <p>
 * 通俗理解：某一款共享单车——比如所有"小蓝车"其实就是同一辆，
 *         颜色一旦出厂就定了（final，构造后不可变），谁骑都不会把车骑变色；
 *         大家轮流骑它（共享内部状态），骑行路线（外部状态）每次现说现走，
 *         而不是每人买一辆同款车。
 */
public class Circle implements Shape {

    /** 内部状态：颜色，构造时传入后不可变，可被所有同色圆共享 */
    private final String color;

    /**
     * 构造具体享元：注入内部状态
     * @param color 颜色（内部状态）：构造后不可变，同色圆共享同一实例
     */
    public Circle(String color) {
        this.color = color;
    }

    /**
     * 绘制：内部状态（颜色）取自共享对象自身，外部状态（坐标）由调用方传入
     * @param x 圆心横坐标（外部状态，随每次调用变化）
     * @param y 圆心纵坐标（外部状态，随每次调用变化）
     */
    @Override
    public void draw(int x, int y) {
        // 打印 hashCode 以证明同色圆共享同一实例（演示用）
        System.out.println("  画一个" + color + "圆形，圆心(" + x + ", " + y + ")，hashCode=" + this.hashCode());
    }
}
