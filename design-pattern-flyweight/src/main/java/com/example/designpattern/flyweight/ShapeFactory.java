package com.example.designpattern.flyweight;

import java.util.HashMap;
import java.util.Map;

/**
 * 【享元模式】（Flyweight，结构型）——享元工厂：按颜色缓存圆形
 * 意图：运用共享技术有效地支持大量细粒度对象的复用，将对象状态分为内部状态（共享）与外部状态（传入）。
 * 角色：享元工厂（FlyweightFactory）——集中管理共享对象的创建与复用
 * 类结构：聚合缓存集合 circleMap（key=内部状态颜色，value=共享的 Circle），
 *         被客户端 FlyweightDemo 调用以获取享元对象，是共享对象唯一的创建入口。
 * 设计思路：把"创建与复用"集中到工厂，客户端永远通过工厂获取对象，
 *         保证同色圆全局唯一实例——若允许任意 new，共享就无从谈起。
 * 适用场景：享元对象种类多、创建成本高、需要集中管理生命周期时。
 * Spring 对照：Spring 的 DefaultSingletonBeanRegistry 按 beanName 缓存单例 bean，
 *             与这里的 circleMap 按颜色缓存 Circle 如出一辙。
 * <p>
 * 通俗理解：共享单车的调度中心——想骑车先到调度中心要车：
 *         仓库里已经有这个颜色的车（缓存命中，把结果存起来下次直接用）就直接骑走，
 *         没有就新造一辆放进仓库（创建并缓存）；
 *         谁都不能绕过调度中心私自造车，这样"同色只有一辆"才能保证。
 */
public class ShapeFactory {

    /** 缓存池：key=颜色（内部状态），value=该颜色共享的 Circle 对象 */
    private Map<String, Shape> circleMap = new HashMap<String, Shape>();

    /**
     * 获取圆形：命中缓存直接返回，未命中则创建并放入缓存
     * @param color 颜色（内部状态）：决定缓存键，同色必返回同一实例
     * @return 该颜色共享的圆形对象
     */
    public Shape getCircle(String color) {
        // 先查缓存：共享的前提是"同色只创建一次"
        Shape circle = circleMap.get(color);
        if (circle == null) {
            // 缓存未命中：首次遇到该颜色，创建新实例并放入缓存供后续复用
            System.out.println("  [工厂] 缓存中没有" + color + "圆形，创建一个新对象并缓存");
            circle = new Circle(color);
            circleMap.put(color, circle);
        } else {
            // 缓存命中：直接复用既有实例，避免重复创建
            System.out.println("  [工厂] 缓存命中：" + color + "圆形已存在，直接复用");
        }
        return circle;
    }

    /**
     * 查询缓存中的对象个数（演示用：证明大量绘制只占用少量对象）
     * @return 缓存池中共享对象的数量
     */
    public int getCacheSize() {
        return circleMap.size();
    }
}
