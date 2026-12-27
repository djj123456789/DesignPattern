package com.example.designpattern.flyweight;

import java.util.HashMap;
import java.util.Map;

/**
 * 【享元模式】（Flyweight，结构型）——享元工厂变体：带统计的计数工厂
 * 意图：运用共享技术有效地支持大量细粒度对象的复用，将对象状态分为内部状态（共享）与外部状态（传入）。
 * 角色：享元工厂（FlyweightFactory）——集中管理共享对象的创建与复用，并额外记录
 *      "请求获取次数 / 实际创建次数"两项统计，用于量化享元模式的省内存效果。
 * 类结构：与 ShapeFactory 平行，是其"统计变体"：同样聚合缓存集合 circleMap
 *         （key=颜色，value=共享的 Circle），另加 requestCount / missCount 两个计数器；
 *         本模块中由 FlyweightDemo 的 main 连续调用 1000 次 getCircle，
 *         用统计数字对比"请求 N 次 vs 实际创建 M 个实例"。
 * 设计思路：统计变体回答享元模式最常被问的问题——"到底省了多少？"
 *         requestCount 记录客户端总共索取了多少次（等价于无享元时的 new 次数），
 *         missCount 记录工厂实际 new 了多少个对象（等价于享元模式的实例数），
 *         两者之差就是"少创建的对象数"，直观凸显共享复用带来的内存节省。
 *         与 ShapeFactory 一样，缓存命中直接复用、未命中创建并缓存，
 *         客户端永远通过工厂获取对象，"同色全局唯一"依然成立。
 * 适用场景：需要向团队/评审量化展示享元模式收益时；性能压测中统计共享对象复用率时。
 * 通俗理解：共享单车调度中心加装的"统计看板"——总共 1000 次借车申请（requestCount），
 *         实际只造了 3 辆车（missCount）：借车次数再多，车还是那 3 辆，
 *         看板上的数字一目了然地说明"大家是在共享，而不是各买各的"。
 */
public class CountingShapeFactory {

    /** 缓存池：key=颜色（内部状态），value=该颜色共享的 Circle 对象 */
    private Map<String, Shape> circleMap = new HashMap<String, Shape>();

    /** 请求获取次数：客户端总共索取了多少次，等价于"无享元时的 new 次数" */
    private int requestCount;

    /** 实际创建次数：工厂真正 new 了多少个对象，等价于"享元模式的实例数" */
    private int missCount;

    /**
     * 获取圆形并计数：命中缓存直接返回，未命中则创建、计数并放入缓存
     * 为什么能据此算节省：requestCount - missCount 就是"少创建的对象数"，
     * 因为无享元时每次请求都要 new 一个对象，而有享元时只有首次遇到的颜色才 new。
     *
     * @param color 颜色（内部状态）：决定缓存键，同色必返回同一实例
     * @return 该颜色共享的圆形对象
     */
    public Shape getCircle(String color) {
        requestCount++;                        // 每次索取都计数：这就是"无享元时本应 new 的次数"
        Shape circle = circleMap.get(color);
        if (circle == null) {
            missCount++;                       // 首次遇到的颜色才真正创建：这就是"享元模式的实际实例数"
            circle = new Circle(color);
            circleMap.put(color, circle);
        }
        return circle;
    }

    /**
     * 获取请求获取次数（演示用：对比"要了多少次"与"创建了多少个"）
     *
     * @return 客户端累计请求获取的次数
     */
    public int getRequestCount() {
        return requestCount;
    }

    /**
     * 获取实际创建次数（演示用：享元模式真正 new 出的对象个数）
     *
     * @return 工厂累计实际创建的对象个数
     */
    public int getMissCount() {
        return missCount;
    }

    /**
     * 查询缓存中的对象个数（演示用：与请求次数对照，证明大量使用只占少量对象）
     *
     * @return 缓存池中共享对象的数量
     */
    public int getCacheSize() {
        return circleMap.size();
    }
}
