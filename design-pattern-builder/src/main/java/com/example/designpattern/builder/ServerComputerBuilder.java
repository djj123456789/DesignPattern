package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）——具体建造者：服务器电脑
 * 角色：具体建造者（ConcreteBuilder）
 * 类结构：与 GameComputerBuilder/OfficeComputerBuilder 完全对称——实现同一抽象建造者
 *         ComputerBuilder 接口（接口＝约定类必须提供哪些方法的合同），同样由客户端
 *         BuilderDemo 的 main 创建实例并注入指挥者 Director、由 Director 按固定顺序
 *         驱动、经 Computer.assemble 产出产品。
 * 设计思路：作为第三个建造者变体，本类不需要改动 Director、ComputerBuilder、Computer
 *         以及任何既有建造者——只需按同一接口给出服务器场景的部件选型，恰好验证
 *         "同一流程、不同表示"的扩展能力：换一个建造者实现，就多一种产品配置
 *         （开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：需要产出面向服务器场景的电脑配置（多核 CPU、大容量纠错内存、双盘冗余）
 *         的装配流程；与游戏机/办公机建造者并列，演示"构建过程与表示分离"。
 * 通俗理解：ServerComputerBuilder 就像"团餐套餐的配餐员"——流程还是店长（Director）
 *         规定的那套（先 CPU、再显卡/内存/硬盘），只是每个工位放进去的都是为服务器
 *         场景准备的料（多核 CPU、大内存、双硬盘），换配餐员不换流程。
 */
public class ServerComputerBuilder implements ComputerBuilder {

    private String cpu;       // 部件暂存区：与其他建造者同理，先记录中间状态，build() 时一次性交给产品
    private String gpu;       // 部件暂存区：同上，先暂存显卡选型，未 build 前允许被后续步骤覆盖
    private String memory;    // 部件暂存区：同上，先暂存内存选型，未 build 前允许被后续步骤覆盖
    private String disk;      // 部件暂存区：同上，先暂存硬盘选型，未 build 前允许被后续步骤覆盖

    /**
     * 安装 CPU 部件：按服务器标准选定多核 CPU 并暂存到字段
     * 返回 this 的意义：支持链式调用——与其他建造者相同，装配流程可一行连贯写就。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildCpu() {
        this.cpu = "AMD EPYC 9654（96核）";     // 服务器：多核 CPU（为什么：服务器要并行处理海量请求，核心越多吞吐越高）
        System.out.println("  安装 CPU：" + cpu);
        return this;
    }

    /**
     * 安装显卡部件：按服务器标准选定集成显卡并暂存到字段
     * 返回 this 的意义：同上，每一步返回自身，装配流程才能首尾相接形成链式调用。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildGpu() {
        this.gpu = "集成显卡（远程管理用）";     // 服务器：无需独显（为什么：服务器不跑图形界面，显卡只用于远程带外管理）
        System.out.println("  安装显卡：" + gpu);
        return this;
    }

    /**
     * 安装内存部件：按服务器标准选定大容量纠错内存并暂存到字段
     * 返回 this 的意义：同上，让调用方可以继续紧跟下一个步骤，链条不断。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildMemory() {
        this.memory = "256GB DDR5 ECC";         // 服务器：大容量纠错内存（为什么：服务常驻不重启，ECC 纠错可降低内存位翻转引发的宕机风险）
        System.out.println("  安装内存：" + memory);
        return this;
    }

    /**
     * 安装硬盘部件：按服务器标准选定双盘镜像并暂存到字段
     * 返回 this 的意义：同上，链式调用的最后一环，其后可直接紧跟 build() 收尾。
     *
     * @return 当前建造者自身，用于支持链式调用
     */
    @Override
    public ComputerBuilder buildDisk() {
        this.disk = "2×4TB NVMe SSD（RAID 1）"; // 服务器：双盘镜像（为什么：数据要冗余备份，坏一块盘也不丢数据）
        System.out.println("  安装硬盘：" + disk);
        return this;
    }

    /**
     * 装配收尾：把四个暂存部件一次性交给 Computer 的静态工厂，产出最终产品
     * 为什么不在这里 new Computer：产品构造器是私有的，唯一入口是 Computer.assemble，
     * 保证创建权始终集中在产品内部。
     *
     * @return 装配完成的服务器电脑
     */
    @Override
    public Computer build() {
        return Computer.assemble(cpu, gpu, memory, disk);
    }
}
