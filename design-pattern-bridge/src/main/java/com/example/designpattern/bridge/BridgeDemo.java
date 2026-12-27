package com.example.designpattern.bridge;

/**
 * 【桥接模式】（Bridge，结构型）——演示入口：画图程序中“形状 × 颜色”两个维度解耦，运行时任意组合。
 * 角色：演示入口（不属于模式内部结构，只负责把抽象与实现拼起来跑一遍）
 * 类结构：在 main() 中创建 Circle / Square（扩展抽象化），通过构造注入（由调用方把依赖传进来）
 *         拼出各种“形状 × 颜色”组合并调用 draw()；Circle / Square 依赖父类 Shape（抽象化）
 *         持有的 DrawAPI（实现化接口）引用完成绘制，RedCircle / GreenCircle / BlueCircle 提供具体颜色。
 * 设计思路：用一个可运行的 main 把桥接模式“两个维度独立变化”的核心思想串起来，
 *         让初学者先看到输出效果，再回头读各角色的源码，降低理解门槛。
 * 适用场景：想快速看懂桥接模式整体运作方式、或向初学者演示该模式时；
 *         新增形状/颜色实现类后，也可参照这里的组合方式验证效果。
 * 若用继承实现：2 种形状 × 2 种颜色需写 4 个类，3×3 则爆炸为 9 个类；
 * 桥接拆开后只需"形状数 + 颜色数"个类（3 种形状 + 3 种颜色 = 6 个类即可覆盖 9 种组合），
 * 新增一种颜色只加 1 个类，所有形状自动受益。
 * 演示场景：画图程序形状与颜色的独立扩展。
 * 运行方式：java com.example.designpattern.bridge.BridgeDemo
 * 通俗理解：它像一场“换电视 / 换遥控器”的现场演示——分别演示同一遥控器配不同品牌
 *         电视、同一台电视配不同遥控器，证明抽象与实现两端各自独立、可以随意搭配。
 */
public class BridgeDemo {

    /**
     * 程序入口：演示形状维度与颜色维度在运行时的任意组合
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 桥接模式（Bridge）演示 ==========");

        // 演示1：抽象（形状）与实现（颜色）分离——组合出什么颜色，由调用方注入决定
        // 1. 红色小圆：Circle（形状维度）注入 RedCircle（颜色维度）
        Shape redCircle = new Circle(new RedCircle(), 5);
        redCircle.draw();

        // 演示2：新增颜色不碰形状类——同一个 Circle 换一个实现即可
        // 2. 绿色大圆：同一个 Circle 类，换一个颜色实现即可
        Shape greenCircle = new Circle(new GreenCircle(), 8);
        greenCircle.draw();

        // 演示3：颜色实现可复用——同一个 RedCircle / GreenCircle 同时服务多个形状对象
        // 3. 颜色实现可被多个形状复用：红绿圆各再来一个，无需新增任何类
        Shape redCircleBig = new Circle(new RedCircle(), 10);
        redCircleBig.draw();
        Shape greenCircleSmall = new Circle(new GreenCircle(), 2);
        greenCircleSmall.draw();

        // 演示4：扩展性——新增颜色只需新增一个实现类，抽象端（Shape/Circle）零改动
        // 4. 新增颜色只需新写一个实现类（如 BlueCircle 实现 DrawAPI 返回“蓝色”），
        //    Shape、Circle 一行都不用改，不会出现“红色圆/绿色圆/蓝色圆”各写一个类的爆炸。

        // 演示5：实现维度（颜色）独立扩展——新增 BlueCircle 后，已有形状零改动即可支持蓝色
        // 本步演示：桥接模式"任一侧扩展不影响另一侧"——颜色侧加一个实现类，形状侧代码一字不改
        Shape blueCircle = new Circle(new BlueCircle(), 6);
        blueCircle.draw();

        // 演示6：抽象维度（形状）独立扩展——新增 Square 后，已有颜色零改动即可支持方形
        // 本步演示：桥接模式"任一侧扩展不影响另一侧"——形状侧加一个扩展抽象化类，颜色侧代码一字不改
        Shape redSquare = new Square(new RedCircle(), 4);
        redSquare.draw();

        // 演示7：两侧同时扩展后的新组合——新形状 Square × 新颜色 BlueCircle 无需任何额外代码
        // 本步演示：桥接模式的组合收益——两侧各加 1 个类，可用组合从 2×2 变 3×3，
        // 而类总数只是"形状数 + 颜色数"（3+3），不需要为每个组合各写一个类
        Shape blueSquare = new Square(new BlueCircle(), 7);
        blueSquare.draw();

        System.out.println("==================================================");
    }
}
