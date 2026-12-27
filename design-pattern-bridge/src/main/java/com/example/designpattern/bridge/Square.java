package com.example.designpattern.bridge;

/**
 * 【桥接模式】（Bridge，结构型）——扩展抽象化：方形
 * 意图：将抽象部分与实现部分分离，使它们都可以独立地变化，从而化解"形状 × 颜色"的类爆炸。
 * 角色：扩展抽象化（RefinedAbstraction，在抽象化骨架上做出具体功能的类，如"方形"）
 * 类结构：继承抽象化 Shape 并实现 draw()，通过父类持有的 DrawAPI 引用调用颜色实现；
 *         与 Circle 平行，是"形状维度"的第二个具体形状，自身只关心"方形"的属性（边长、绘制逻辑）。
 * 设计思路：本类是桥接模式"抽象维度可独立扩展"的活证据——新增方形只需新写本类一个文件，
 *         实现化 DrawAPI 及其所有颜色实现（RedCircle / GreenCircle / BlueCircle）零改动，
 *         所有已有颜色立刻自动支持方形。与"新增 BlueCircle 颜色"合起来看：
 *         两侧各加一个类，可用组合数从 2×2 翻到 3×3，而类总数只是"形状数 + 颜色数"，
 *         任何一侧的扩展都不影响另一侧。
 * 适用场景：扩展抽象化可按需新增（方形、三角形……），均复用同一套颜色实现。
 * 通俗理解：它像"带方形按钮的遥控器"——按下按钮时同样只把"显示画面"的请求转给
 *         装好的电视（颜色实现方）去办；换一台电视（换颜色实现），按钮和遥控器都不用换。
 */
public class Square extends Shape {

    /** 方形边长（厘米），形状维度自身的属性 */
    private int side;

    /**
     * 构造时同时注入实现化（颜色）与形状自身属性（边长），运行时自由组合
     *
     * @param drawAPI 颜色维度实现（RedCircle / GreenCircle / BlueCircle 等）
     * @param side    方形边长（厘米），形状维度自身的属性
     */
    public Square(DrawAPI drawAPI, int side) {
        super(drawAPI);    // 把颜色实现交给父类 Shape 保存，本类只专注"方形"自身的属性
        this.side = side;
    }

    /**
     * 绘制：颜色由实现化维度提供，形状由抽象化维度提供，互不影响
     */
    @Override
    public void draw() {
        // 把"上色"委托给实现方 drawAPI：本类只负责"方形"本身，具体填什么颜色由实现方决定
        System.out.println("画一个 " + drawAPI.fillColor() + " 的方形，边长 " + side + " 厘米");
    }
}
