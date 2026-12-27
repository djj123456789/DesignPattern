package com.example.designpattern.facade;

/**
 * 【外观模式】（Facade，结构型）——外观类：电脑门面
 * 意图：为子系统中的一组接口提供一个统一的接口，外观定义了一个高层接口，
 *      使子系统更易使用。
 * 角色：外观（Facade）——聚合（整体持有部分的引用）4 个子系统（功能相对独立的多个类，
 *      组合起来完成一件事），把"开机/关机"的固定调用顺序收敛到两个方法里，
 *      客户端从"了解全部子系统和顺序"简化为"只按一个键"。
 * 类结构：聚合 Power / Cpu / Memory / HardDrive 四个子系统并负责创建它们，
 *         是客户端 FacadeDemo 唯一接触的入口，内部封装开机/关机的固定调用顺序。
 * 设计思路：把"多个子系统的复杂交互顺序"收敛到两个高层方法里，
 *         客户端与子系统彻底解耦——换主板、加显卡都不影响"一键开机"的调用方式。
 * 适用场景：子系统较多且调用有固定顺序、客户端只关心最终效果时
 *         （如编译一条龙、一键部署、客服工单流转）。
 * 优点：降低客户端与子系统的耦合，简化调用；子系统可独立演进，换硬件不影响外观入口。
 * Spring 对照：Spring 的 JdbcTemplate 就是典型的门面——把 DataSource、Connection、
 *             Statement、ResultSet 的获取/释放/异常转换全部收敛到 query/update 等
 *             几个高层方法里，调用方不再直接操作底层 JDBC（Java 访问数据库的标准 API）细节。
 * 通俗理解：它就是机箱面板上那颗"开机键"——用户只按这一下，门面就在内部自动按正确顺序
 *         指挥电源、CPU、内存、硬盘完成开机或关机；顺序、漏步、逆序这类细节，
 *         用户永远不用操心。
 */
public class ComputerFacade {

    /** 聚合的 4 个子系统：外观持有它们的引用 */
    private Power power;
    private Cpu cpu;
    private Memory memory;
    private HardDrive hardDrive;

    /**
     * 构造时组装全部子系统：创建细节与依赖关系对外界隐藏
     */
    public ComputerFacade() {
        power = new Power();
        cpu = new Cpu();
        memory = new Memory();
        hardDrive = new HardDrive();
    }

    /**
     * 一键开机：电源→CPU→内存→硬盘，顺序由外观内部保证
     */
    public void startComputer() {
        System.out.println("=== 一键开机 ===");
        // 上电顺序是固定知识，客户端不需要知道，更不可能漏步骤
        power.start();
        cpu.start();
        memory.start();
        hardDrive.start();
    }

    /**
     * 一键关机：硬盘→内存→CPU→电源（逆序，先停硬盘防数据丢失）
     */
    public void shutdownComputer() {
        System.out.println("=== 一键关机 ===");
        // 关机必须逆序执行，顺序错误可能导致数据损坏——这正是外观要封装的核心价值
        hardDrive.stop();
        memory.stop();
        cpu.stop();
        power.stop();
    }
}
