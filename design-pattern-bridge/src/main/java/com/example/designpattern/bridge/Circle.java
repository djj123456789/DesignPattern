package com.example.designpattern.bridge;

/**
 * 【桥接模式】（Bridge，结构型）——扩展抽象化：圆形
 * 意图：将抽象部分与实现部分分离，使它们都可以独立地变化，从而化解"形状 × 颜色"的类爆炸。
 * 角色：扩展抽象化（RefinedAbstraction，在抽象化骨架上做出具体功能的类，如“圆形”）
 * 类结构：继承抽象化 Shape 并实现 draw()，通过父类持有的 DrawAPI 引用调用颜色实现；
 *         自身只关心"圆形"这一形状维度（半径、绘制逻辑）。
 * 设计思路：形状类完全不感知颜色细节（不知道红色/绿色的存在），
 *         颜色维度经接口注入，两个维度互不影响、可任意组合。
 * 适用场景：扩展抽象化可按需新增（方形、三角形……），均复用同一套颜色实现。
 * 通俗理解：它像“带圆形按钮的遥控器”——按下按钮时只把“显示画面”这个请求转给
 *         装好的电视（颜色实现方）去办；换一台电视（换颜色实现），按钮和遥控器都不用换。
 */
public class Circle extends Shape {

    /** 圆形半径（厘米），形状维度自身的属性 */
    private int radius;

    /**
     * 构造时同时注入实现化（颜色）与形状自身属性（半径），运行时自由组合
     * @param drawAPI 颜色维度实现（RedCircle / GreenCircle 等）
     * @param radius  圆形半径（厘米），形状维度自身的属性
     */
    public Circle(DrawAPI drawAPI, int radius) {
        super(drawAPI); // 把颜色实现交给父类 Shape 保存，本类只专注“圆形”自身的属性
        this.radius = radius;
    }

    /**
     * 绘制：颜色由实现化维度提供，形状由抽象化维度提供，互不影响
     */
    @Override
    public void draw() {
        // 把“上色”这件事委托（委托 = 把活转交给别人干）给实现方 drawAPI：
        // 本类只负责“圆形”本身，具体填什么颜色由实现方决定——这正是抽象与实现分离的关键一步
        System.out.println("画一个 " + drawAPI.fillColor() + " 的圆形，半径 " + radius + " 厘米");
    }
}
