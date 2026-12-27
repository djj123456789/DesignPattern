package com.example.designpattern.state;

/**
 * 【状态模式】（State，行为型）——具体状态：播放中，处理播放中状态下各按键的行为
 * <p>
 * 意图：允许对象在内部状态改变时改变它的行为，看起来好像修改了它所属的类。
 * 角色：具体状态（ConcreteState），状态模式三大角色之一。
 * 类结构：实现 State 接口，被 PlayerContext.doAction() 调用；
 *         在 pause()/stop() 中通过 context.setState(new StopState())
 *         把播放器切换到"暂停/停止"状态，完成状态机流转。
 * 设计思路：本类只封装"播放中"状态下的按键行为，状态切换的细节内聚在自身，
 *         环境类 PlayerContext 无需感知各状态之间的流转规则。
 * 适用场景：播放器处于播放中时，按暂停/停止键需要转入其他状态并改变后续行为。
 * <p>
 * 【通俗理解】红绿灯中的"绿灯"规则：亮绿灯时车辆可以通行，但绿灯只管"通行时段内车辆该怎么办"，
 * 不负责整盏灯的明暗。本类就是播放器的"播放中"规则——播放中按【播放】无效（已经在通行），
 * 按【暂停】【停止】则执行对应动作，并顺手把"灯"拨成红灯（通过 context.setState() 切换到停止状态），
 * 之后按键该走哪套规则，由新状态对象说了算，本类不再操心。灯色和规则分家后，
 * 环境类（那盏灯）永远不用写"如果正在播放就怎样"的 if 判断。
 */
public class StartState implements State {

    /**
     * 播放中按播放键：状态不变、按键无效（同一状态下重复动作不产生状态迁移）
     * @param context 播放器环境对象（本行为不会改变其状态）
     */
    @Override
    public void play(PlayerContext context) {
        // 已在播放中：状态机中该动作没有对应迁移路径，直接提示无效
        System.out.println("  播放中，按【播放】无效，请先暂停或停止");
    }

    /**
     * 播放中按暂停键：执行暂停行为，并把播放器切换为"暂停/停止"状态
     * @param context 播放器环境对象，用于回写新状态
     */
    @Override
    public void pause(PlayerContext context) {
        // 播放中按暂停：状态迁移"播放中 → 暂停"，此后按键行为交给 StopState 处理
        System.out.println("  播放中，按【暂停】→ 已暂停");
        context.setState(new StopState());
    }

    /**
     * 播放中按停止键：执行停止行为，并把播放器切换为"暂停/停止"状态
     * @param context 播放器环境对象，用于回写新状态
     */
    @Override
    public void stop(PlayerContext context) {
        // 播放中按停止：状态迁移"播放中 → 停止"，此后按键行为交给 StopState 处理
        System.out.println("  播放中，按【停止】→ 已停止");
        context.setState(new StopState());
    }

    /**
     * 返回状态的文字描述，用于控制台输出当前状态
     * @return 状态名称："播放状态"
     */
    @Override
    public String toString() {
        return "播放状态";
    }
}
