package com.example.designpattern.builder;

/**
 * 【建造者模式】（Builder，创建型）——产品：电脑
 * 意图：将复杂对象的构建与它的表示分离，使得同样的构建过程可以创建不同的表示。
 * 角色：产品（Product）
 * 类结构：本类是构建流水线的最终产物，处于模式的最下游；
 *         具体建造者（GameComputerBuilder / OfficeComputerBuilder，同包独立类）
 *         通过静态工厂方法 assemble 创建它，指挥者（Director）负责驱动建造流程，
 *         客户端（BuilderDemo）最终只拿到并使用成品，全程不接触构造细节。
 * 设计思路：电脑配置项多（CPU、显卡、内存、硬盘）且每个字段都是 final，
 *         如果开放公开构造器，客户端可能参数顺序写错、漏传参数、甚至绕开流程直接 new 出"半成品"；
 *         因此将构造器设为私有、只保留包内静态工厂 assemble 作为唯一创建入口，
 *         强制所有电脑都必须经由建造者按步骤装配完成，构造细节被完全封装在产品内部。
 * 适用场景：字段较多、创建后即不可变（不可变对象）、且必须按规范流程逐步构造的复杂产品；
 *         任何不希望被外部直接 new 的领域对象都可以参考此写法。
 */
public class Computer {

    private final String cpu;      // CPU 型号；final 保证配置一经创建不可被篡改，只能由建造者写入一次
    private final String gpu;      // 显卡型号；与 cpu 同理，final 让产品成为不可变对象，杜绝创建后改配置
    private final String memory;   // 内存大小；final 保证配置一经创建不可被篡改，只能由建造者写入一次
    private final String disk;     // 硬盘容量；与 memory 同理，final 让产品成为不可变对象，杜绝创建后改配置

    /**
     * 私有构造：外部禁止直接 new，只能通过建造者构建
     * 为什么私有：一旦公开构造器，客户端就可能绕过建造流程直接 new Computer(...)，
     * 四个 String 参数极易按错误顺序传入；收窄可见性后，"创建电脑"只剩建造者一条合法路径。
     *
     * @param cpu    CPU 型号
     * @param gpu    显卡型号
     * @param memory 内存大小
     * @param disk   硬盘容量
     */
    private Computer(String cpu, String gpu, String memory, String disk) {
        this.cpu = cpu;
        this.gpu = gpu;
        this.memory = memory;
        this.disk = disk;
    }

    /**
     * 唯一创建入口：供具体建造者的 build() 调用，构造方法保持私有
     * 为什么用包级静态工厂而不是公开构造器：既能保住构造器私有的封装性，
     * 又能把"如何装配出一台电脑"的职责收敛到产品自身；未来产品内部结构变化时，
     * 各建造者调用的 assemble 签名可以保持不变，实现细节只需改这一处。
     *
     * @param cpu    CPU 型号
     * @param gpu    显卡型号
     * @param memory 内存大小
     * @param disk   硬盘容量
     * @return 装配完成的电脑产品
     */
    static Computer assemble(String cpu, String gpu, String memory, String disk) {
        return new Computer(cpu, gpu, memory, disk);
    }

    /**
     * 获取 CPU 型号
     *
     * @return CPU 型号字符串
     */
    public String getCpu() {
        return cpu;
    }

    /**
     * 获取显卡型号
     *
     * @return 显卡型号字符串
     */
    public String getGpu() {
        return gpu;
    }

    /**
     * 获取内存大小
     *
     * @return 内存大小字符串
     */
    public String getMemory() {
        return memory;
    }

    /**
     * 获取硬盘容量
     *
     * @return 硬盘容量字符串
     */
    public String getDisk() {
        return disk;
    }

    /**
     * 以中文摘要输出整机配置，供演示时直观查看构建结果
     *
     * @return 形如"电脑配置：CPU=...，显卡=...，内存=...，硬盘=..."的配置描述
     */
    @Override
    public String toString() {
        return "电脑配置：CPU=" + cpu + "，显卡=" + gpu + "，内存=" + memory + "，硬盘=" + disk;
    }
}
