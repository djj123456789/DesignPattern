package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）——抽象建造者：电脑
 * 意图：声明各部件构建方法与产品装配方法，构建方法返回自身以支持链式调用。
 * 角色：抽象建造者（Builder）
 * 类结构：本接口是建造者体系的抽象层；GameComputerBuilder、OfficeComputerBuilder
 *         是它的具体实现（同包独立类）；指挥者（Director）只面向本接口编程，
 *         依次调用各 buildXxx 步骤，最后通过 build() 拿到产品（Computer）。
 * 设计思路：把"一台电脑怎么装"拆成 CPU、显卡、内存、硬盘四个可选步骤 + 一个收尾的 build()；
 *         每一步的返回类型都声明为建造者自身，这是实现流畅接口（流式/链式调用）的关键，
 *         调用方可以 buildCpu().buildGpu()... 一行写完装配流程而无需反复书写建造者变量名；
 *         "步骤如何执行"留给具体建造者，"步骤按什么顺序执行"留给指挥者，两者互不耦合。
 * 适用场景：产品构造过程可分解为若干稳定步骤、但各步骤的具体实现因产品变体而异时，
 *         例如游戏机与办公机共用同一套装配流程、仅每个部件的选型不同。
 */
public interface ComputerBuilder {

    /**
     * 构建 CPU 部件
     * 返回 this（自身）的意义：每一步都返回建造者自身，调用方才能把
     * buildCpu().buildGpu().buildMemory().buildDisk().build() 连成一条链，一气呵成地完成装配。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    ComputerBuilder buildCpu();

    /**
     * 构建显卡部件
     * 返回 this（自身）的意义：同上，每一步返回建造者自身，步骤才能首尾相接形成链式调用。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    ComputerBuilder buildGpu();

    /**
     * 构建内存部件
     * 返回 this（自身）的意义：同上，每一步返回建造者自身，调用方才能连续书写后续步骤。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    ComputerBuilder buildMemory();

    /**
     * 构建硬盘部件
     * 返回 this（自身）的意义：同上，链式调用的最后一环，其后可直接紧跟 build() 收尾。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    ComputerBuilder buildDisk();

    /**
     * 装配收尾：所有部件构建完成后，返回最终产品
     *
     * @return 装配完成的 Computer 产品
     */
    Computer build();
}
