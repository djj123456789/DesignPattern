package com.example.designpattern.bridge;

/**
 * 【桥接模式】（Bridge，结构型）——具体实现化：蓝色
 * 意图：将抽象部分与实现部分分离，使它们都可以独立地变化，从而化解"形状 × 颜色"的类爆炸。
 * 角色：具体实现化（ConcreteImplementor，把实现化接口的方法真正做出来的类）
 * 类结构：实现 DrawAPI 接口，是"颜色维度"的第三个具体实现，与 RedCircle / GreenCircle 平行，
 *         运行期可被注入任意形状（Circle / Square）完成蓝色绘制。
 * 设计思路：本类的存在本身就是桥接模式"实现维度可独立扩展"的活证据——
 *         新增蓝色只需要新写本类一个文件，抽象化 Shape、扩展抽象化 Circle 一行代码都不用改，
 *         已有形状立刻自动支持蓝色，这正是把"形状 × 颜色"拆成两个正交维度后的收益：
 *         类总数只随"形状数 + 颜色数"线性增长，而不是按"形状数 × 颜色数"爆炸。
 * 适用场景：颜色、皮肤、主题这类"可枚举且易扩展"的实现维度，新增一种实现即新增一个类。
 * 通俗理解：它像"C 品牌电视"——照旧按统一的接口规格（实现 DrawAPI）生产，
 *         被装进任何遥控器（Circle / Square）都能立刻播放"蓝色"频道；
 *         遥控器生产线的图纸（形状类代码）一个字都不用改。
 */
public class BlueCircle implements DrawAPI {

    /**
     * 蓝色实现：返回颜色名称
     *
     * @return 颜色名称"蓝色"
     */
    @Override
    public String fillColor() {
        return "蓝色";
    }
}
