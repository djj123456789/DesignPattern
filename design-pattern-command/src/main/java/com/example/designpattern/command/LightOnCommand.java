package com.example.designpattern.command;

/**
 * 【命令模式】（Command，行为型）——具体命令：开灯命令
 * 角色：具体命令（Concrete Command）
 * 类结构：实现 Command 接口，构造时接收接收者 Light 并持有其引用；由调用者
 *         （Invoker/客户端）调用 execute() 时转发给 light.on()，调用 undo() 时
 *         转发给 light.off()。
 * 设计思路：把"开灯"这个动作从客户端代码中提取成一个对象，客户端从"亲自动手
 *         开灯"变成"递出开灯命令"；同时约定撤销语义——开灯的逆操作是关灯，
 *         使动作可回滚，这是支持撤销功能的基础。
 * 适用场景：需要把某个业务动作包装成可执行、可撤销、可记录的命令对象时使用；
 *         与 LightOffCommand 成对出现，构成“开/关”一对互逆命令。
 * 通俗理解：餐厅点菜比喻里，本类就是那张写有“开灯”的菜单纸——把“开灯”这个动作
 *         封装成一张可传递的订单：纸上只写“请开灯”这一件事，交给谁都能执行，真正
 *         动手的还是后厨大厨（Light 的 on()）。纸的背面还附了一条反悔条款（undo
 *         对应关灯），开错了也能“退单”把灯再关回去。
 */
public class LightOnCommand implements Command {

    /** 命令绑定的接收者 */
    private Light light;

    /**
     * 构造开灯命令并绑定接收者。
     *
     * @param light 执行开灯动作的接收者（电灯）
     */
    public LightOnCommand(Light light) {
        this.light = light;
    }

    /**
     * 执行命令：委托接收者执行开灯动作。
     */
    @Override
    public void execute() {
        // 开灯命令的"执行"就是调用接收者的开灯动作，命令本身不包含业务逻辑
        light.on();
    }

    /**
     * 撤销命令：反向执行关灯，使灯恢复到执行本命令前的状态。
     */
    @Override
    public void undo() {
        // 撤销语义：开灯的逆操作是关灯，保证状态可回滚
        light.off();
    }
}
