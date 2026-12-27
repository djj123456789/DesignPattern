package com.example.designpattern.state;

/**
 * 【状态模式】（State，行为型）——环境类：播放器，持有当前状态并把按键动作委托给它
 * <p>
 * 意图：允许对象在内部状态改变时改变它的行为，看起来好像修改了它所属的类。
 * 角色：环境类（Context），状态模式三大角色之一。
 * 类结构：持有 State 接口引用（面向抽象编程），构造时初始化为 StopState；
 *         被各具体状态在按键处理中通过 setState() 回写新状态；
 *         对外暴露 doAction()，把按键动作委托给当前状态对象处理。
 * 设计思路：环境类只负责"持有状态并委托"，不包含任何状态判断逻辑，
 *         行为差异全部由状态对象的多态性消化，环境类保持稳定、不随状态增多而变化。
 * 适用场景：需要在多个状态间切换、行为随状态变化的对象（播放器、订单、文档编辑器等）。
 * <p>
 * 【通俗理解】本类就是红绿灯中的"那盏灯本身"：灯只负责"记住当前亮的是红灯还是绿灯"，
 * 以及把"车辆现在该怎么办"转交给当前灯色对应的规则去回答——灯自己从不写一大串
 * if-else 判断"如果是红灯就怎样"。PlayerContext 同样只持有当前状态并转发按键请求，
 * 按下同一个键，当前状态对象不同，行为就自动不同，这就是术语"多态"（同一个方法调用，
 * 对象类型不同行为就不同）在状态模式中的运用。换状态就像换灯色：灯没变，行为全变；
 * 状态可以随时通过 setState() 切换，环境类一行判断逻辑都不用写。
 */
public class PlayerContext {

    /** 当前状态对象：播放器的行为随它变化（面向 State 接口编程，运行时可替换） */
    private State state;

    /**
     * 构造播放器：初始状态设为"暂停/停止"，保证状态机有确定起点
     */
    public PlayerContext() {
        // 初始状态固定为"暂停/停止"：就像新灯默认亮红灯，让状态机有一个确定的起点
        this.state = new StopState();
    }

    /**
     * 切换状态：由各状态对象在按键处理中调用，实现状态机流转
     * @param state 要切换到的新状态对象
     */
    public void setState(State state) {
        // 用新状态对象替换当前状态，此后 doAction 的委托目标随之改变
        this.state = state;
        System.out.println("      >> 播放器状态切换为：" + state);
    }

    /**
     * 获取当前状态对象
     * @return 当前状态（播放中或暂停/停止）
     */
    public State getState() {
        return state;
    }

    /**
     * 按下按键：把动作委托给当前状态对象处理（状态模式核心——用多态代替条件判断）
     * @param action 按键名：play / pause / stop
     */
    public void doAction(String action) {
        // 环境类不做任何"当前是什么状态"的判断，直接委托给状态对象；
        // 不同状态对象对同一按键有不同实现，行为差异由多态决定
        if ("play".equals(action)) {
            // 把"播放"动作交给当前状态对象：同一句 state.play(this)，状态对象不同，
            // 执行的行为就不同（这就是多态的体现），环境类无需知道当前是什么状态
            state.play(this);
        } else if ("pause".equals(action)) {
            // 把"暂停"动作交给当前状态对象处理，具体行为由"当前是什么状态"决定
            state.pause(this);
        } else if ("stop".equals(action)) {
            // 把"停止"动作交给当前状态对象处理，具体行为由"当前是什么状态"决定
            state.stop(this);
        } else {
            System.out.println("  未知按键：" + action);
        }
    }
}
