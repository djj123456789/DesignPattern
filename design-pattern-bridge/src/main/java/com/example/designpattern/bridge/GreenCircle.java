package com.example.designpattern.bridge;

/**
 * 【桥接模式】（Bridge，结构型）——具体实现化：绿色
 * 意图：将抽象部分与实现部分分离，使它们都可以独立地变化，从而化解"形状 × 颜色"的类爆炸。
 * 角色：具体实现化（ConcreteImplementor，把实现化接口的方法真正做出来的类）
 * 类结构：实现 DrawAPI 接口，是"颜色维度"的另一个具体实现，
 *         与 RedCircle 平行，运行期可被注入任意形状完成绿色绘制。
 * 设计思路：新增一种颜色只需新增本类这样一个实现，形状维度零改动，
 *         这就是"两个维度独立变化"带来的扩展性。
 * 适用场景：颜色、皮肤、主题这类“可枚举且易扩展”的实现维度。
 * 通俗理解：它像“B 品牌电视”——同样按统一规格生产，播放“绿色”频道；
 *         遥控器不变，想换就换——这正是“换电视不用换遥控器”的由来。
 */
public class GreenCircle implements DrawAPI {

    /**
     * 绿色实现：返回颜色名称
     * @return 颜色名称"绿色"
     */
    @Override
    public String fillColor() {
        return "绿色";
    }
}
