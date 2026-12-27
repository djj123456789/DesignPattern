package com.example.designpattern.facade;

/**
 * 【外观模式】演示：对比"没有外观时手动按顺序操作 4 个子系统"与"外观一键开机/关机"。
 * 演示场景：用户开关电脑——真实用户只按机箱电源键，由主板固件协调 CPU、内存、硬盘的上电顺序，
 *          用户无需（也不应）知道内部顺序；外观模式把这份复杂度收敛到一个门面里。
 * 角色：客户端（Client）——外观模式的调用方，本类是演示程序的入口。
 * 类结构：JVM 从 main 方法直接启动本类，不实现任何接口、不继承任何类；
 *         main 中先直接创建并操作 Power / Cpu / Memory / HardDrive 这 4 个子系统
 *         （功能相对独立的多个类，组合起来完成一件事）演示手动模式，
 *         再创建门面 ComputerFacade（它内部聚合（整体持有部分的引用）这 4 个子系统）演示一键模式，
 *         最后用加装显卡的升级门面 ComputerWithGpuFacade（聚合 5 个子系统）演示子系统扩展与一键重启。
 * 设计思路：先用"手动按顺序操作"暴露痛点（顺序要牢记、漏一步就出错、关机还得逆序），
 *          再用"一键开关机"形成对照，让客户端与子系统解耦（降低相互依赖，
 *          一方变化不影响另一方）的价值一目了然。
 * 适用场景：想直观感受外观模式解决了什么问题、对比两种调用方式的差异时，直接运行本类即可。
 * 运行方式：java com.example.designpattern.facade.FacadeDemo
 * 通俗理解：你就是想开关电脑的用户——没有开机键时，你得自己拆机箱、按顺序摆弄零件；
 *          有了开机键（门面）之后，你只需伸手按一下，其余全部交给机箱内部处理。
 */
public class FacadeDemo {

    /**
     * 程序入口：对比"没有外观时手动操作 4 个子系统"与"外观一键开关机"，
     * 再演示子系统新增显卡组件后的一键开关机与一键重启
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 外观模式（Facade）演示 ==========");

        // 1. 没有外观：客户端必须了解子系统内部结构，手动按顺序操作 4 个组件
        System.out.println("--- 场景一：没有外观，用户手动开机 ---");
        Power power = new Power();
        Cpu cpu = new Cpu();
        Memory memory = new Memory();
        HardDrive hardDrive = new HardDrive();
        power.start();
        cpu.start();
        memory.start();
        hardDrive.start();
        System.out.println("（用户必须牢记启动顺序：电源→CPU→内存→硬盘，漏一步就开不了机）\n");

        // 2. 手动关机：顺序还不能错，必须先停硬盘防止数据丢失
        System.out.println("--- 场景一：没有外观，用户手动关机 ---");
        hardDrive.stop();
        memory.stop();
        cpu.stop();
        power.stop();
        System.out.println("（关机顺序是逆序：硬盘→内存→CPU→电源，搞错顺序数据可能丢失）\n");

        // 3. 使用外观：客户端只面对 ComputerFacade 一个入口，顺序由外观内部保证
        System.out.println("--- 场景二：使用外观，一键开关机 ---");
        ComputerFacade computer = new ComputerFacade();
        // 开机流程浓缩成一行调用：客户端不知道（也不需要知道）门面内部有几个子系统、先后顺序是什么
        computer.startComputer();
        System.out.println();
        // 关机同理只有一行，逆序细节全部由外观承担——这正是"一个门面屏蔽多个子系统"的价值
        computer.shutdownComputer();
        System.out.println("（客户端与子系统解耦：换主板、加显卡都不影响\"一键开机\"的调用方式）");

        // 4. 新增可选子系统：显卡 Gpu——旧门面与四个旧子系统零改动，由新门面承接新组合
        // 本步演示：外观模式对扩展开放——新增子系统组件只需新建组件类与新门面，
        // 客户端仍只面对"一键开关机"的高层入口，调用方式完全不变
        System.out.println("--- 场景三：新增显卡子系统，升级门面一键开关机 ---");
        ComputerWithGpuFacade gamingComputer = new ComputerWithGpuFacade();
        gamingComputer.startComputer();
        System.out.println();
        gamingComputer.shutdownComputer();
        System.out.println("（新增子系统后，客户端仍是只按'开机键'这一个入口）");

        // 5. 外观对外屏蔽子系统重启顺序：一键重启 = 门面内部先逆序关机、再正序开机
        // 本步演示：外观封装的核心价值——重启需要"硬盘→显卡→内存→CPU→电源"逆序关机
        // 再加正序开机，客户端只调 rebootComputer() 一个方法，顺序知识全部被外观屏蔽
        System.out.println("--- 场景四：一键重启（外观屏蔽关机逆序 + 开机正序） ---");
        gamingComputer.rebootComputer();
        System.out.println("（重启只需一次高层调用，内部顺序由外观保证，客户端无需了解任何子系统）");

        System.out.println("==================================================");
    }
}
