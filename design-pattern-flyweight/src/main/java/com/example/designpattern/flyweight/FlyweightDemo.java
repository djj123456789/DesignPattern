package com.example.designpattern.flyweight;

/**
 * 【享元模式】(Flyweight，结构型)——模式演示类：画图程序批量画 5 个圆（红、红、蓝、红、蓝），坐标各不相同；
 * 通过打印 hashCode 证明同色圆共享同一实例，末尾对比工厂缓存对象数（2）与实际画圆次数（5）。
 * 角色：客户端（Client）——模式的使用者，只通过工厂获取享元对象，从不直接 new。
 * 类结构：本演示类作为程序入口兼客户端角色，创建享元工厂 ShapeFactory 后反复调用
 *         getCircle/draw，与 Shape 接口、Circle 具体享元、ShapeFactory 享元工厂协作完成演示；
 *         演示末尾用带统计的计数工厂 CountingShapeFactory 做 1000 次大规模获取，
 *         量化对比"请求次数 vs 实际创建实例数"。
 * 设计思路：画布上有成千上万个圆，若逐个 new 会耗尽内存；
 *         颜色是内部状态（可共享），坐标是外部状态（每次绘制传入），
 *         同色共享实例大幅降低内存占用——直观演示"共享复用、内存占用与对象数量解耦"。
 * 适用场景：需要创建大量相似对象、内存吃紧、对象状态可拆分时。
 * 演示场景：画布上有成千上万个圆，若逐个 new 会耗尽内存；
 *          颜色是内部状态（可共享），坐标是外部状态（每次绘制传入），同色共享实例大幅降低内存占用。
 * <p>
 * 通俗理解：小区门口的共享单车——5 个人先后扫码骑车，其中 3 个人都骑小蓝车：
 *         调度中心只备了一辆小蓝车（缓存里只有 1 个对象），大家轮流骑它（共享内部状态），
 *         只是各自的目的地（外部状态）不同；谁都不用为骑一趟车而买一辆新车。
 * 运行方式：java com.example.designpattern.flyweight.FlyweightDemo
 */
public class FlyweightDemo {

    /**
     * 程序入口：批量绘制 5 个圆，演示同色共享实例、缓存对象数与绘制次数解耦；
     * 再用计数工厂做 1000 次大规模获取，统计"实际只创建 3 个实例"凸显省内存
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 享元模式（Flyweight）演示 ==========");

        // 1. 工厂按颜色缓存对象：同色圆共享同一实例
        ShapeFactory factory = new ShapeFactory();

        // 2. 批量画 5 个圆：颜色（内部状态）+ 坐标（外部状态）
        System.out.println("画图程序开始批量绘制 5 个圆（红、红、蓝、红、蓝）：");
        String[] colors = {"红色", "红色", "蓝色", "红色", "蓝色"};
        int[][] positions = {{10, 20}, {30, 40}, {50, 60}, {70, 80}, {90, 100}};
        for (int i = 0; i < colors.length; i++) {
            Shape circle = factory.getCircle(colors[i]);
            circle.draw(positions[i][0], positions[i][1]);
        }

        // 3. 对比：实际画了 5 次，工厂只缓存了 2 个对象
        System.out.println("\n汇总：实际画圆 " + colors.length + " 次，工厂缓存对象 " + factory.getCacheSize() + " 个");
        System.out.println("结论：内存占用只与颜色种类有关、与圆的数量无关——");
        System.out.println("     画 10000 个红圆也只需 1 个红色 Circle 对象，坐标作为外部状态每次传入。");

        // 4. 大规模共享统计：用计数工厂连续获取 1000 次圆（3 种颜色轮换）
        // 本步演示：享元模式"共享对象数量统计"——请求获取 1000 次实际只创建 3 个实例，
        // 凸显"对象数量与使用次数解耦、内存占用大幅下降"的省内存效果
        System.out.println("\n--- 大规模统计：计数工厂连续获取 1000 次圆（红、蓝、绿轮换） ---");
        CountingShapeFactory countingFactory = new CountingShapeFactory();
        String[] bigColors = {"红色", "蓝色", "绿色"};
        for (int i = 0; i < 1000; i++) {
            // 为控制控制台输出量，本轮只获取共享对象做统计，不逐次打印绘制
            countingFactory.getCircle(bigColors[i % bigColors.length]);
        }
        // 顺带演示外部状态：坐标在绘制时才传入，共享对象自身从不保存坐标
        countingFactory.getCircle("红色").draw(1, 1);
        System.out.println("统计：请求获取 " + countingFactory.getRequestCount() + " 次，"
                + "实际创建实例 " + countingFactory.getMissCount() + " 个，"
                + "缓存共享对象 " + countingFactory.getCacheSize() + " 个");
        System.out.println("对比：无享元要 new " + countingFactory.getRequestCount()
                + " 个 Circle；享元实际只创建 " + countingFactory.getMissCount()
                + " 个实例，少创建 " + (countingFactory.getRequestCount() - countingFactory.getMissCount()) + " 个对象");
        System.out.println("结论：实例数量只与内部状态种类（3 种颜色）有关、与获取次数（1000+）无关，节省内存立竿见影。");

        System.out.println("==================================================");
    }
}
