package com.example.designpattern.command;

/**
 * 【命令模式】（Command，行为型）——调用者：多槽位遥控器
 * 职责：持有多个槽位上的开/关命令，按槽位执行命令并记录最近一次命令以支持撤销。
 * 角色：调用者（Invoker），命令模式四角色（Client/Invoker/Command/Receiver）中
 *        负责"触发"的一方，介于客户端与命令之间。
 * 类结构：内部用两个 Command 数组（onCommands / offCommands）模拟遥控器的多个
 *         按键槽位，每个槽位可绑定一对互逆命令；另持有一个 lastCommand 引用记录
 *         最近执行过的命令，为撤销（undo）提供依据。本类只面向 Command 接口编程，
 *         对具体命令类型与接收者（Light）一无所知。
 * 设计思路：把"按键触发"与"具体动作"彻底分开——遥控器只知道"按下某个键就该
 *         调用某个命令对象的 execute()"，至于这条命令最终让电灯还是空调干活，
 *         遥控器毫不关心。这样接收者/命令可以任意扩展（新增命令类即可），遥控器
 *         本身无需改动，符合开闭原则；同时通过 lastCommand 统一提供撤销入口，
 *         把撤销能力从各命令中剥离出来由调用者统一调度。
 * 适用场景：需要把请求排队、记录、延迟执行或统一支持撤销的场景（如智能家居
 *         控制面板、编辑器工具栏、宏录制器）；与 CommandDemo 配套演示四角色协作。
 * 通俗理解：本类就是家电遥控器本身——面板上有一排按键（槽位），每个键可以
 *         "学习"一对指令（开/关）。按下去它只负责把指令转发出去，灯泡怎么亮、
 *         空调怎么转它一概不问；它还偷偷记着"上一笔账"，按"撤销"键就能把最近
 *         那一下操作反悔掉。换个新家电，也只需要让按键重新学习新指令，遥控器
 *         本身的电路一行都不用改。
 */
public class RemoteControl {

    /** 遥控器槽位数：模拟面板上的按键数量 */
    private static final int SLOT_COUNT = 4;

    /** 各槽位绑定的"开"命令数组（下标即槽位号） */
    private Command[] onCommands = new Command[SLOT_COUNT];

    /** 各槽位绑定的"关"命令数组（下标即槽位号） */
    private Command[] offCommands = new Command[SLOT_COUNT];

    /** 最近一次执行的命令，用于撤销；执行撤销后清空 */
    private Command lastCommand;

    /**
     * 为指定槽位绑定一对互逆的开/关命令（相当于让遥控器按键"学习"指令）。
     *
     * @param slot       槽位号（0 起）
     * @param onCommand  该槽位的"开"命令
     * @param offCommand 该槽位的"关"命令
     */
    public void setCommand(int slot, Command onCommand, Command offCommand) {
        // 把一对命令分别存入开/关两个数组的同一槽位，按下对应按键时取出执行
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }

    /**
     * 按下指定槽位的"开"键：执行该槽位绑定的开启命令并记录为最近命令。
     *
     * @param slot 槽位号（0 起）
     */
    public void pressOn(int slot) {
        if (onCommands[slot] != null) {
            // 关键一行：遥控器只面向 Command 接口调用 execute()，不知道也不关心
            // 命令背后是哪个接收者在干活——这正是调用者与接收者解耦的体现
            onCommands[slot].execute();
            // 记录最近命令，为撤销提供依据
            lastCommand = onCommands[slot];
        } else {
            // 空槽位提示：多槽位遥控器允许部分按键未绑定命令
            System.out.println("槽位 " + slot + " 未设置开启命令，无法执行");
        }
    }

    /**
     * 按下指定槽位的"关"键：执行该槽位绑定的关闭命令并记录为最近命令。
     *
     * @param slot 槽位号（0 起）
     */
    public void pressOff(int slot) {
        if (offCommands[slot] != null) {
            // 同 pressOn：只认识命令接口，不认识具体命令与接收者
            offCommands[slot].execute();
            // 最近命令被新命令覆盖，撤销始终针对"最近一次"操作
            lastCommand = offCommands[slot];
        } else {
            // 空槽位提示
            System.out.println("槽位 " + slot + " 未设置关闭命令，无法执行");
        }
    }

    /**
     * 按下"撤销"键：对最近一次执行的命令调用其 undo()，并清空撤销历史。
     */
    public void pressUndo() {
        if (lastCommand != null) {
            System.out.print("撤销上一次操作：");
            // 撤销的具体含义由命令自己定义（开灯的 undo 是关灯，反之亦然），
            // 调用者只负责"把撤销请求转交给最近那条命令"
            lastCommand.undo();
            // 撤销后清空历史，避免重复撤销同一操作
            lastCommand = null;
        } else {
            System.out.println("没有可撤销的命令");
        }
    }
}
