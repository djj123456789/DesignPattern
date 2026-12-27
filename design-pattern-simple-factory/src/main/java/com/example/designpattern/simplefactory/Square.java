package com.example.designpattern.simplefactory;

/**
 * 【简单工厂】(Simple Factory,创建型)——具体产品:正方形,封装"画方形"的具体实现。
 * <p>
 * 意图:作为图形产品族的一员,由工厂按需创建。
 * 角色:具体产品(ConcreteProduct),简单工厂三大角色之一。
 * 类结构:实现 Shape 接口,由 ShapeFactory.createShape("square") 创建返回,
 *         与 Circle/Rectangle 等产品互不感知、地位平等。
 * 设计思路:方形的绘制细节(边长等)封闭在本类内部,
 *         工厂与客户端都不需要知道"方形怎么画",只管调用统一的 draw()。
 * 适用场景:需要绘制正方形的场景。
 * <p>
 * 通俗理解:正方形就是画图机里那套"方形模具"——工厂装上它,
 *         按下按钮画出来的就是方。
 */
public class Square implements Shape {

    /**
     * 绘制正方形:打印一个方形图案。
     */
    @Override
    public void draw() {
        System.out.println("  画一个正方形:□(边长 4)");
    }
}
