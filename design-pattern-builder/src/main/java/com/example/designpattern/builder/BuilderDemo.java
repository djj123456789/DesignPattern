package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）演示类：同一装配流程（Director.construct）产出游戏机/办公机两套不同配置。
 * 装配顺序由 Director 固定，具体部件由建造者决定——构建过程与表示分离。
 * 角色：客户端（Client）
 * 类结构：main 扮演客户端——创建 Director 并注入具体建造者、发起 construct() 调用、使用返回的产品；
 *         具体建造者等角色由同包独立类承担：GameComputerBuilder / OfficeComputerBuilder
 *         实现 ComputerBuilder 接口；实际构建经由 Director → ComputerBuilder →
 *         Computer.assemble 的链路完成，客户端自始至终没有触碰 Computer 的构造细节。
 * 设计思路：用最小代码演示建造者模式的两条使用路径——(1) 指挥者路径：Director 固定装配顺序，
 *         只需更换注入的建造者即可切换整套配置；(2) 链式调用路径：各 buildXxx 步骤返回 this，
 *         装配流程可以 buildCpu().buildGpu()... 一行连贯书写（见 Director.construct 内部实现）。
 * 适用场景：作为建造者模式的教学演示入口；真实项目中客户端通常是业务代码，
 *         只需面向 Director 与 ComputerBuilder 编程，即可获得"构建过程与表示分离"的收益。
 * 通俗理解：建造者模式 = "装修房子"——设计师（Director）给出固定的施工流程
 *         （水电→墙面→地板），但每个环节用哪个品牌的材料由你选定的装修队（具体建造者）
 *         决定；换一家装修队，流程还是那套流程，装出来的却是另一套配置。
 * 运行方式：java com.example.designpattern.builder.BuilderDemo
 */
public class BuilderDemo {

    /**
     * 演示入口：用同一个 Director、同一段 construct() 流程，仅替换注入的具体建造者，
     * 依次产出游戏电脑与办公电脑两套配置，验证"构建过程与表示分离"。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 建造者模式（Builder）演示 ==========");

        // 1. 指挥者路径演示：创建 Director 并注入游戏建造者，由 construct() 按固定顺序驱动构建。
        //    这一步验证"装配顺序由 Director 决定、部件细节由建造者决定"——客户端零装配细节。
        System.out.println("—— 使用游戏电脑建造者 ——");
        Director director = new Director(new GameComputerBuilder());
        Computer gameComputer = director.construct();
        System.out.println("游戏电脑：" + gameComputer);

        // 2. 复用同一 Director 变量、同一段 construct() 流程，只替换办公建造者 → 产出办公配置。
        //    这一步验证构建流程的可复用性：装配顺序是稳定资产，部件选型是可以自由替换的变量。
        System.out.println("—— 使用办公电脑建造者 ——");
        director = new Director(new OfficeComputerBuilder());
        Computer officeComputer = director.construct();
        System.out.println("办公电脑：" + officeComputer);

        // 3. 关键点总结：装配顺序被 Director 固定，具体部件由建造者决定——
        //    同样的构建过程产出两种不同表示，客户端全程未接触任何构造细节。
        System.out.println("同一装配流程产出两套不同配置——构建过程与表示分离。");

        // 4. 新增第三个建造者：服务器电脑——只新增 ServerComputerBuilder 一个类，
        //    复用既有 Director 与 ComputerBuilder 接口，既有代码零改动
        //    这一步验证"构建过程与表示分离"的扩展能力：换一个建造者实现，就多一种配置
        System.out.println("—— 使用服务器电脑建造者 ——");
        director = new Director(new ServerComputerBuilder());
        Computer serverComputer = director.construct();
        System.out.println("服务器电脑：" + serverComputer);

        // 5. 链式调用变体：不经过 Director，客户端直接拿建造者按步骤链式装配
        //    为什么：各 buildXxx 步骤都返回 this（自身），装配流程可以一行连贯书写——
        //    演示"没有指挥者也能装配"：当装配顺序是一次性、无需复用时，可跳过 Director，
        //    由调用方自己掌握装配顺序（流程与配置的耦合进一步松绑）
        System.out.println("—— 不用 Director，直接链式调用办公建造者 ——");
        Computer chainedComputer = new OfficeComputerBuilder()
                .buildCpu()
                .buildGpu()
                .buildMemory()
                .buildDisk()
                .build();
        System.out.println("链式装配的电脑：" + chainedComputer);

        System.out.println("==================================================");
    }
}
