package com.example.designpattern.simplefactory;

/**
 * 【简单工厂】(Simple Factory,创建型)模式演示:客户端只报类型名,工厂集中创建图形。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Shape（产品接口）与 ShapeFactory（工厂）
 *         等模式角色组装起来跑一遍；具体产品 Circle/Square/Rectangle 由工厂内部创建，本类零接触。
 * <p>
 * 演示场景:图形绘制程序——客户端只知道"我要画圆/方/矩形",不必关心具体类名与 new 细节。
 * 类结构:本类为演示入口(客户端 Client),只依赖 Shape 接口与 ShapeFactory 工厂,
 *         与 Circle/Square/Rectangle 三个具体产品类零接触(源码层面不需要知道它们存在)。
 * 设计思路:分别演示 if-else 创建与反射创建两种变体:
 *         变体一适合类型少且固定的场景,变体二把类名当参数,新增产品类可不动工厂代码;
 *         两种变体的共同点:创建逻辑全部集中在一个工厂类里,客户端只面向接口。
 * 适用场景:对照实际开发中"按类型名或配置创建对象"的代码,并与工厂方法模式做辨析。
 * 通俗理解:到快餐店点餐——你只报菜名(类型名),后厨(工厂)按菜单做菜;
 *         换菜名就能换菜,你完全不用进后厨。
 * 运行方式:java com.example.designpattern.simplefactory.SimpleFactoryDemo
 */
public class SimpleFactoryDemo {

    /**
     * 程序入口:演示 if-else 与反射两种创建方式,并对比简单工厂与工厂方法模式。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 简单工厂（Simple Factory）演示 ==========");

        // 1. if-else 变体:按类型名创建三种图形
        //    演示特征:创建决策集中在工厂一处,客户端只报名字、只拿到 Shape 接口类型,
        //    不接触任何具体产品类
        System.out.println("--- 1. if-else 变体:报类型名创建图形 ---");
        Shape circle = ShapeFactory.createShape("circle");
        circle.draw();
        Shape square = ShapeFactory.createShape("SQUARE");   // 忽略大小写,总机照样接通
        square.draw();
        Shape rectangle = ShapeFactory.createShape("rectangle");
        rectangle.draw();

        // 2. 未知类型返回 null
        //    演示特征:工厂对不认识的名字有兜底策略(返回 null),客户端需要判空——
        //    这也是"集中创建"带来的集中容错
        System.out.println("--- 2. 未知类型返回 null ---");
        Shape triangle = ShapeFactory.createShape("triangle");
        System.out.println("  请求不存在的类型得到:" + triangle);

        // 3. 反射变体:传全限定类名创建
        //    演示特征:类名作为参数传入,工厂代码无需 if-else 分支;
        //    将来新增产品类(如 Triangle),只要类名正确即可创建,工厂方法一行不改(缓解开闭原则问题)
        System.out.println("--- 3. 反射变体:传类名创建 ---");
        Shape reflectCircle = ShapeFactory.createShapeByReflect("com.example.designpattern.simplefactory.Circle");
        reflectCircle.draw();

        // 4. 反射变体的错误处理
        //    演示特征:类名拼错在编译期发现不了(编译照样通过),运行时返回 null——
        //    这是反射创建的代价,适合"类名来自配置/数据库"的可信场景
        System.out.println("--- 4. 反射变体:拼错类名的兜底 ---");
        Shape notFound = ShapeFactory.createShapeByReflect("com.example.designpattern.simplefactory.Triangle");
        System.out.println("  拼错类名得到:" + notFound);

        // 5. 与工厂方法模式的区别总结
        //    演示特征辨析:简单工厂只有一个工厂类且用 if-else,新增产品要改工厂(违反开闭原则);
        //    工厂方法为每个产品配一个工厂(见 design-pattern-factory-method),新增产品只加新工厂类
        System.out.println("--- 5. 与工厂方法模式的区别 ---");
        System.out.println("  简单工厂:1 个工厂类 + if-else 分支,新增产品改工厂(违反开闭原则);");
        System.out.println("  工厂方法:每个产品 1 个工厂类,新增产品只加新工厂(符合开闭原则);");
        System.out.println("  共同点:客户端都只依赖产品接口,不感知具体产品类。");

        System.out.println("==================================================");
    }
}
