package com.example.designpattern.simplefactory;

/**
 * 【简单工厂】(Simple Factory,创建型)——具体产品:矩形,封装"画矩形"的具体实现。
 * <p>
 * 意图:作为图形产品族的一员,由工厂按需创建。
 * 角色:具体产品(ConcreteProduct),简单工厂三大角色之一。
 * 类结构:实现 Shape 接口,由 ShapeFactory.createShape("rectangle") 创建返回,
 *         与 Circle/Square 等产品互不感知、地位平等。
 * 设计思路:矩形的绘制细节(长宽等)封闭在本类内部,
 *         工厂与客户端都不需要知道"矩形怎么画",只管调用统一的 draw()。
 * 适用场景:需要绘制矩形的场景。
 * <p>
 * 通俗理解:矩形就是画图机里那套"矩形模具"——工厂装上它,
 *         按下按钮画出来的就是矩形。
 */
public class Rectangle implements Shape {

    /**
     * 绘制矩形:打印一个矩形图案。
     */
    @Override
    public void draw() {
        System.out.println("  画一个矩形:▭(长 5 宽 3)");
    }
}
