package com.example.designpattern.microkernel;

/**
 * 【微内核模式】(Microkernel，架构模式)——对照反例：胖内核，业务功能全部用 if-else 硬编码写死在"内核"里
 * 意图：作为微内核模式的对照反例——功能不是插件，而是内核代码的一部分；
 *      每加一个功能都要改内核，每改内核都牵一发动全身。
 * 角色：对照反例（不是模式角色）——教学上用来反衬微内核"功能插件化"的价值。
 * 类结构：executeService() 用 if-else 逐个判断服务名并直接 new 服务对象执行；
 *         被客户端（MicrokernelDemo）在变体一里演示。
 * 设计思路：把"日志""告警"两个功能直接焊死在内核代码里——新增"报表"功能必须
 *         修改内核的 if-else 分支（修改既有类），违背开闭原则（对扩展开放、对修改关闭）；
 *         业务代码与调度代码混在一起，内核再也无法保持"稳定最小化"。
 * 适用场景：只在教学演示中作为反例出现；真实系统里应避免这种"上帝类"（什么都知道、什么都干的类）。
 * 通俗理解：本类就是"万事通管家"——所有业务都装在他脑子里（if-else 分支），
 *         新来一种业务（报表）他就得先"改脑子"（改内核代码）才能办；而微内核总机只记分机号，
 *         新部门登记一下就行，谁的脑子都不用改。
 */
public class HardcodedKernel {

    /**
     * 按名执行服务：用 if-else 硬编码判断（反例写法——每加一个服务都要改这个分支）
     * @param name     要执行的服务名
     * @param argument 传给服务的业务参数
     */
    public void executeService(String name, String argument) {
        System.out.println("  [胖内核] 调度前：准备执行服务 \"" + name + "\"，参数：" + argument);
        if ("日志".equals(name)) {
            // 反例特征：服务与调度焊死——直接 new 具体服务类，内核认识每一个服务
            new LogService().execute(argument);
        } else if ("告警".equals(name)) {
            new AlertService().execute(argument);
        } else {
            // 反例特征：不认识的服务直接"抓瞎"——想支持报表服务？改内核代码加分支吧
            System.out.println("  [胖内核] 不识别服务 \"" + name + "\"：功能全硬编码在内核里，"
                    + "新增报表服务必须修改内核代码（加 if-else 分支）");
        }
    }
}
