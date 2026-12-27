package com.example.designpattern.state;

/**
 * 【状态模式】（State，行为型）——具体状态：快进，处理快进状态下各按键的行为
 * <p>
 * 意图：允许对象在内部状态改变时改变它的行为，看起来好像修改了它所属的类。
 * 角色：具体状态（ConcreteState），状态模式三大角色之一——本示例中作为"后加入"
 *        的第三种状态，演示状态机的扩展性。
 * 类结构：实现 State 接口，被 PlayerContext.doAction() 调用（与 StartState/StopState
 *         走完全相同的通道）；在 play() 中通过 context.setState(new StartState())
 *         切回"播放中"、在 pause()/stop() 中通过 context.setState(new StopState())
 *         切回"暂停/停止"，完成与既有状态之间的自由流转。
 * 设计思路：本类是"后加入"的状态，专门演示状态模式对扩展的开放性——新增一种
 *         播放器状态（如快进）只需新增一个实现类，环境类 PlayerContext 与既有
 *         状态 StartState/StopState 一行代码都不用改；快进状态自己决定"每个按键
 *         在我这里该怎么表现、按完跳到哪个状态"，状态机从两态轻松扩展为三态，
 *         符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：播放器在"播放/暂停/停止"之外还需要更多工作模式（快进、慢放、循环
 *         等）时使用；与 StartState/StopState 互为参照，说明状态越多，行为差异
 *         越适合由独立状态类各自封装。
 * <p>
 * 【通俗理解】红绿灯多了一盏"黄灯"——灯还是那盏灯（PlayerContext 不用改），
 * 只是新增一本"黄灯规则"（本类）：黄灯亮起时按【播放】回到绿灯常速、按【暂停】
 * 【停止】则拨回红灯。加新灯色不需要改造整盏灯，只需把新规则插进灯座，这正是
 * "状态机可扩展"的通俗含义。
 */
public class FastForwardState implements State {

    /**
     * 快进中按播放键：恢复常速播放，并把播放器切换为"播放中"状态
     *
     * @param context 播放器环境对象，用于回写新状态
     */
    @Override
    public void play(PlayerContext context) {
        // 快进中按播放：状态迁移"快进 → 播放中"，恢复常速
        System.out.println("  快进中，按【播放】→ 恢复常速播放");
        context.setState(new StartState());
    }

    /**
     * 快进中按暂停键：暂停快进，并把播放器切换为"暂停/停止"状态
     *
     * @param context 播放器环境对象，用于回写新状态
     */
    @Override
    public void pause(PlayerContext context) {
        // 快进中按暂停：状态迁移"快进 → 暂停"，此后按键行为交给 StopState 处理
        System.out.println("  快进中，按【暂停】→ 已暂停快进");
        context.setState(new StopState());
    }

    /**
     * 快进中按停止键：停止快进，并把播放器切换为"暂停/停止"状态
     *
     * @param context 播放器环境对象，用于回写新状态
     */
    @Override
    public void stop(PlayerContext context) {
        // 快进中按停止：状态迁移"快进 → 停止"，此后按键行为交给 StopState 处理
        System.out.println("  快进中，按【停止】→ 已停止");
        context.setState(new StopState());
    }

    /**
     * 返回状态的文字描述，用于控制台输出当前状态
     *
     * @return 状态名称："快进状态"
     */
    @Override
    public String toString() {
        return "快进状态";
    }
}
