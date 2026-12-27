package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）——具体建造者：游戏电脑
 * 角色：具体建造者（ConcreteBuilder）
 * 类结构：实现抽象建造者 ComputerBuilder 接口（接口＝约定类必须提供哪些方法的合同）；
 *         由客户端 BuilderDemo 的 main 创建实例并注入指挥者 Director，在
 *         Director.construct() 的驱动下逐步填充部件，最后经 build() 调用
 *         Computer.assemble 产出产品——建造者不直接 new Computer（new＝直接实例化），
 *         产品创建权始终在产品手中。
 * 设计思路：把"游戏机每个部件选什么"这类易变细节封装在建造者内部，每一步把选定的
 *         部件暂存到自身字段（构建过程中的中间状态），待 build() 时一次性交给产品，
 *         产品构造器因而可以保持私有且参数可控；每个步骤方法返回 this（当前实例自身），
 *         使装配流程可以被链式书写（buildCpu().buildGpu()...一行连贯写就）。
 * 适用场景：需要产出高配游戏电脑的装配流程；与 OfficeComputerBuilder 形成对照，
 *         演示"同一流程、不同表示"。
 * 通俗理解：GameComputerBuilder 就像"豪华套餐的配餐员"——他按固定流程依次装入旗舰
 *         CPU、顶级显卡、大容量内存等"豪华规格"的部件；流程顺序不是他说了算（由
 *         Director 这个"店长"规定），但每个工位放什么料由他决定。换成
 *         OfficeComputerBuilder 这个"经济套餐配餐员"，流程一模一样，只有料的规格不同。
 */
public class GameComputerBuilder implements ComputerBuilder {

    private String cpu;       // 部件暂存区：构建过程中先记录中间状态，build() 时才一次性交给 Computer
    private String gpu;       // 部件暂存区：同上，先暂存显卡选型，未 build 前允许被后续步骤覆盖
    private String memory;    // 部件暂存区：同上，先暂存内存选型，未 build 前允许被后续步骤覆盖
    private String disk;      // 部件暂存区：同上，先暂存硬盘选型，未 build 前允许被后续步骤覆盖

    /**
     * 安装 CPU 部件：按游戏机标准选定旗舰 CPU 并暂存到字段
     * 返回 this 的意义：支持链式调用——Director.construct 因而可以把四个装配步骤连成一行。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildCpu() {
        this.cpu = "Intel i9-13900K";           // 游戏机：旗舰 CPU（为什么：游戏对单核性能敏感，i9 保证高帧率）
        System.out.println("  安装 CPU：" + cpu);
        return this;
    }

    /**
     * 安装显卡部件：按游戏机标准选定顶级显卡并暂存到字段
     * 返回 this 的意义：同上，每一步返回自身，装配流程才能首尾相接形成链式调用。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildGpu() {
        this.gpu = "NVIDIA RTX 4090";           // 游戏机：顶级显卡（为什么：游戏画面渲染的瓶颈主要在显卡）
        System.out.println("  安装显卡：" + gpu);
        return this;
    }

    /**
     * 安装内存部件：按游戏机标准选定大容量内存并暂存到字段
     * 返回 this 的意义：同上，让调用方可以继续紧跟下一个步骤，链条不断。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildMemory() {
        this.memory = "32GB DDR5";              // 游戏机：大容量内存（为什么：大型游戏与多任务常驻需要更大内存）
        System.out.println("  安装内存：" + memory);
        return this;
    }

    /**
     * 安装硬盘部件：按游戏机标准选定高速固态硬盘并暂存到字段
     * 返回 this 的意义：同上，链式调用的最后一环，其后可直接紧跟 build() 收尾。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildDisk() {
        this.disk = "2TB NVMe SSD";             // 游戏机：高速固态硬盘（为什么：游戏体积大且读盘频繁，NVMe 缩短加载时间）
        System.out.println("  安装硬盘：" + disk);
        return this;
    }

    /**
     * 装配收尾：把四个暂存部件一次性交给 Computer 的静态工厂，产出最终产品
     * 为什么不在这里 new Computer：产品构造器是私有的，唯一入口是 Computer.assemble，
     * 保证创建权始终集中在产品内部。
     *
     * @return 装配完成的游戏电脑
     */
    @Override
    public Computer build() {
        return Computer.assemble(cpu, gpu, memory, disk);
    }
}
