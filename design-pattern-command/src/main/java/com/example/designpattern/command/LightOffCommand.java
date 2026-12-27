package com.example.designpattern.command;

/**
 * 【命令模式】（Command，行为型）——具体命令：关灯命令
 * 角色：具体命令（Concrete Command）
 * 类结构：实现 Command 接口，构造时接收接收者 Light 并持有其引用；由调用者
 *         （Invoker/客户端）调用 execute() 时转发给 light.off()，调用 undo() 时
 *         转发给 light.on()。
 * 设计思路：与 LightOnCommand 成对构成互逆命令，把"关灯"动作参数化；客户端
 *         面对的是统一的 Command 接口，将来增加"调暗灯光"等新动作时只需新增
 *         命令类，无需改动调用方代码，符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：需要把某个业务动作包装成可执行、可撤销、可记录的命令对象时使用；
 *         与 LightOnCommand 配对，验证命令模式“执行/撤销”对称性的最小示例。
 * 通俗理解：餐厅点菜比喻里，本类就是那张写有“关灯”的菜单纸——把关灯这个动作
 *         封装成一张订单，与写有“开灯”的菜单纸（LightOnCommand）正好配成一对：
 *         一张点“开”、一张点“关”，互为对方的反悔条款（开灯的 undo 是关灯，关灯
 *         的 undo 是开灯），点错方向随时可以“撤单”换回来。
 */
public class LightOffCommand implements Command {

    /** 命令绑定的接收者 */
    private Light light;

    /**
     * 构造关灯命令并绑定接收者。
     *
     * @param light 执行关灯动作的接收者（电灯）
     */
    public LightOffCommand(Light light) {
        this.light = light;
    }

    /**
     * 执行命令：委托接收者执行关灯动作。
     */
    @Override
    public void execute() {
        // 关灯命令的"执行"就是调用接收者的关灯动作，命令本身不包含业务逻辑
        light.off();
    }

    /**
     * 撤销命令：反向执行开灯，使灯恢复到执行本命令前的状态。
     */
    @Override
    public void undo() {
        // 撤销语义：关灯的逆操作是开灯，保证状态可回滚
        light.on();
    }
}
