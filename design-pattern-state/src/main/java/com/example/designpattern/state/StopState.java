package com.example.designpattern.state;

/**
 * 【状态模式】（State，行为型）——具体状态：暂停/停止，处理非播放状态下各按键的行为
 * <p>
 * 意图：允许对象在内部状态改变时改变它的行为，看起来好像修改了它所属的类。
 * 角色：具体状态（ConcreteState），状态模式三大角色之一。
 * 类结构：实现 State 接口，被 PlayerContext.doAction() 调用；
 *         在 play() 中通过 context.setState(new StartState())
 *         把播放器切换为"播放中"状态；同时也是播放器的初始状态
 *         （由 PlayerContext 构造器设置）。
 * 设计思路：把"已暂停/已停止"两种相近的非播放状态合并为一个状态类，
 *         用同一套行为逻辑覆盖，减少状态类数量同时保持行为正确。
 * 适用场景：播放器处于停止/暂停时，只有按下播放键才会恢复播放并切换状态。
 * <p>
 * 【通俗理解】红绿灯中的"红灯"规则：亮红灯时车辆停下等待，红灯只管"停车时段内车辆该怎么办"。
 * 本类就是播放器的"暂停/停止"规则——车已经停着，再按【暂停】【停止】自然无效，
 * 只有按【播放】才能"重新上路"，并顺手把"灯"拨成绿灯（通过 context.setState() 切换到播放中状态）。
 * 另外，播放器刚创建时默认就处在本状态：灯一亮就是红灯，车先停着，等按了播放才走。
 */
public class StopState implements State {

    /**
     * 暂停/停止状态按播放键：开始播放，并把播放器切换为"播放中"状态
     * @param context 播放器环境对象，用于回写新状态
     */
    @Override
    public void play(PlayerContext context) {
        // 已暂停/停止：状态迁移"非播放 → 播放中"，按播放恢复播放
        System.out.println("  已暂停/停止，按【播放】→ 开始播放");
        context.setState(new StartState());
    }

    /**
     * 暂停/停止状态按暂停键：状态不变、按键无效
     * @param context 播放器环境对象（本行为不会改变其状态）
     */
    @Override
    public void pause(PlayerContext context) {
        // 已暂停：再按暂停无状态迁移，直接提示无效
        System.out.println("  已暂停，按【暂停】无效，请按【播放】恢复");
    }

    /**
     * 暂停/停止状态按停止键：状态不变、按键无效
     * @param context 播放器环境对象（本行为不会改变其状态）
     */
    @Override
    public void stop(PlayerContext context) {
        // 已停止：再按停止无状态迁移，直接提示无效
        System.out.println("  已停止，按【停止】无效，请按【播放】开始");
    }

    /**
     * 返回状态的文字描述，用于控制台输出当前状态
     * @return 状态名称："暂停/停止状态"
     */
    @Override
    public String toString() {
        return "暂停/停止状态";
    }
}
