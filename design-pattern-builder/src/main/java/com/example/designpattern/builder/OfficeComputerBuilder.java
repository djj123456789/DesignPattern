package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）——具体建造者：办公电脑
 * 角色：具体建造者（ConcreteBuilder）
 * 类结构：与 GameComputerBuilder 完全对称——实现同一抽象建造者 ComputerBuilder
 *         接口（接口＝约定类必须提供哪些方法的合同），同样由客户端 BuilderDemo 的
 *         main 创建实例并注入指挥者 Director、由 Director 按固定顺序驱动、经
 *         Computer.assemble 产出产品。
 * 设计思路：与游戏建造者共用同一套装配接口，仅各步骤的部件选型不同，用"换一个
 *         建造者实现"替代"写一份新的装配代码"，正是本模式要消除的重复。
 * 适用场景：需要产出经济实用办公电脑的装配流程；与 GameComputerBuilder 对照演示
 *         "同一流程、不同表示"。
 * 通俗理解：OfficeComputerBuilder 就像"经济套餐的配餐员"——流程和豪华套餐完全一样
 *         （同样是先 CPU、再显卡/内存/硬盘），只是每一格放进去的都是更实惠的规格
 *         （主流 CPU、核显、小容量硬盘）；这说明"流程"和"配置"是可以分开变化的——
 *         店长（Director）管流程，配餐员管放什么料。
 */
public class OfficeComputerBuilder implements ComputerBuilder {

    private String cpu;       // 部件暂存区：与游戏建造者同理，先记录中间状态，build() 时一次性交给产品
    private String gpu;       // 部件暂存区：同上，先暂存显卡选型，未 build 前允许被后续步骤覆盖
    private String memory;    // 部件暂存区：同上，先暂存内存选型，未 build 前允许被后续步骤覆盖
    private String disk;      // 部件暂存区：同上，先暂存硬盘选型，未 build 前允许被后续步骤覆盖

    /**
     * 安装 CPU 部件：按办公机标准选定主流 CPU 并暂存到字段
     * 返回 this 的意义：支持链式调用——与游戏建造者相同，装配流程可一行连贯写就。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildCpu() {
        this.cpu = "Intel i5-13400";            // 办公机：主流 CPU（为什么：办公场景性能要求不高，i5 兼顾性价比）
        System.out.println("  安装 CPU：" + cpu);
        return this;
    }

    /**
     * 安装显卡部件：按办公机标准选用核显并暂存到字段
     * 返回 this 的意义：同上，每一步返回自身，装配流程才能首尾相接形成链式调用。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildGpu() {
        this.gpu = "核显（集成显卡）";           // 办公机：无需独显（为什么：文档、网页等 2D 负载核显足够，省电又省钱）
        System.out.println("  安装显卡：" + gpu);
        return this;
    }

    /**
     * 安装内存部件：按办公机标准选定够用的内存并暂存到字段
     * 返回 this 的意义：同上，让调用方可以继续紧跟下一个步骤，链条不断。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildMemory() {
        this.memory = "16GB DDR4";              // 办公机：够用即可（为什么：办公软件内存占用有限，DDR4 性价比更高）
        System.out.println("  安装内存：" + memory);
        return this;
    }

    /**
     * 安装硬盘部件：按办公机标准选定常规容量固态硬盘并暂存到字段
     * 返回 this 的意义：同上，链式调用的最后一环，其后可直接紧跟 build() 收尾。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildDisk() {
        this.disk = "512GB SSD";                // 办公机：常规容量（为什么：办公文件以文档为主，容量需求远小于游戏）
        System.out.println("  安装硬盘：" + disk);
        return this;
    }

    /**
     * 装配收尾：把四个暂存部件一次性交给 Computer 的静态工厂，产出最终产品
     * 为什么不在这里 new Computer：产品构造器是私有的，唯一入口是 Computer.assemble，
     * 保证创建权始终集中在产品内部。
     *
     * @return 装配完成的办公电脑
     */
    @Override
    public Computer build() {
        return Computer.assemble(cpu, gpu, memory, disk);
    }
}
