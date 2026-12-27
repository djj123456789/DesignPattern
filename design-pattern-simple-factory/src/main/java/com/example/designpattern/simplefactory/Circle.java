package com.example.designpattern.simplefactory;

/**
 * 【简单工厂】(Simple Factory,创建型)——具体产品:圆形,封装"画圆"的具体实现。
 * <p>
 * 意图:作为图形产品族的一员,由工厂按需创建。
 * 角色:具体产品(ConcreteProduct),简单工厂三大角色之一。
 * 类结构:实现 Shape 接口,由 ShapeFactory.createShape("circle") 创建返回,
 *         客户端只以 Shape 接口类型持有它,不知道也不关心本类存在。
 * 设计思路:每种图形的绘制细节封闭在各自类中,产品之间互不感知;
 *         工厂只负责"决定创建谁",怎么画由产品自己决定。
 * 适用场景:需要绘制圆形的场景。
 * <p>
 * 通俗理解:圆形就是画图机里那套"圆形模具"——工厂把它装进画图机,
 *         按下按钮画出来的就是圆。
 */
public class Circle implements Shape {

    /**
     * 绘制圆形:打印一个圆形图案。
     */
    @Override
    public void draw() {
        System.out.println("  画一个圆形:○(半径 3)");
    }
}
