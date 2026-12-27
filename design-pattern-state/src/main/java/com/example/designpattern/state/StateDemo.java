package com.example.designpattern.state;

/**
 * 【状态模式】演示：播放器的播放/暂停/停止按键流转，同一按键在不同状态下行为不同。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 PlayerContext（环境类 Context）
 *         与 FastForwardState（main 中直接 new 的新增状态类）等模式角色组装起来跑一遍；
 *         既有状态 StartState/StopState 由环境类内部创建，本类不直接接触。
 * <p>
 * 演示场景：播放器状态机——同一按键【播放】在停止态启动播放、在播放中则无效，
 *          【暂停】【停止】同理，验证"行为随内部状态改变而变化"。
 * 类结构：本类为演示入口，只依赖环境类 PlayerContext（不直接依赖任何具体状态类），
 *         状态切换全部由 PlayerContext 与 StartState/StopState 内部协作完成。
 * 设计思路：把验证要点拆成"初始停止→按键流转（play/pause/stop）→无效按键对照→新增快进状态"逐步演示，
 *         每一次按键打印一行输出并配行注释，让学习者对照输出理解"行为随内部状态改变而变化、环境类全程无 if-else"。
 * 适用场景：学习状态模式时直接运行本类 main 方法，对照输出与注释理解同一按键在不同状态下的行为差异，
 *         以及新增状态类（FastForwardState）时环境类与既有状态类零改动。
 * 运行方式：java com.example.designpattern.state.StateDemo
 * <p>
 * 【通俗理解】本类演示的正是红绿灯实验：把同一盏灯从红拨到绿、再从绿拨回红——
 * 灯还是那盏灯（同一个 player），但灯色一变，按键行为立刻跟着变：停止态按【播放】能启动，
 * 播放态按【播放】却无效。main 方法里没有任何一行"if 当前是XX状态"的判断，
 * 行为差异全部由红灯规则/绿灯规则（StopState/StartState）自己负责，这正是状态模式的精髓：
 * 状态一变行为就变，而且以后新增状态（如快进状态）时环境类一行都不用改。
 */
public class StateDemo {

    /**
     * 程序入口：演示状态模式下同一按键在不同状态下的不同行为与状态自动流转
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 状态模式（State）演示 ==========");

        // 1. 创建播放器（环境类），初始为停止状态——初始状态对象在环境类内部创建，外部无感知
        PlayerContext player = new PlayerContext();
        System.out.println("初始状态：" + player.getState());

        // 2. 按键流转：同一按键【播放】在不同状态下行为完全不同——演示"行为随内部状态改变"
        System.out.println("\n--- 按【播放】：停止 → 播放 ---");
        player.doAction("play");
        System.out.println("当前状态：" + player.getState());

        // 同一按键在"播放中"状态下无效——演示环境类无 if-else，行为差异由状态对象多态决定
        System.out.println("\n--- 再按【播放】：已播放中，按键无效 ---");
        player.doAction("play");

        // 播放中按暂停触发状态迁移：状态对象内部回写环境类，演示状态机的自我流转
        System.out.println("\n--- 按【暂停】：播放 → 暂停 ---");
        player.doAction("pause");
        System.out.println("当前状态：" + player.getState());

        // 暂停态下再按暂停无效——再次验证同一按键行为随状态改变
        System.out.println("\n--- 再按【暂停】：已暂停，按键无效 ---");
        player.doAction("pause");

        // 暂停态按播放恢复：演示"暂停 → 播放"反向状态迁移
        System.out.println("\n--- 按【播放】：暂停 → 恢复播放 ---");
        player.doAction("play");

        // 播放中按停止：演示"播放 → 停止"状态迁移
        System.out.println("\n--- 按【停止】：播放 → 停止 ---");
        player.doAction("stop");
        System.out.println("当前状态：" + player.getState());

        // 停止态下再按停止无效——状态机闭环，无迁移路径的动作直接忽略
        System.out.println("\n--- 再按【停止】：已停止，按键无效 ---");
        player.doAction("stop");

        // 7. 新增演示：状态机扩展——新增"快进"状态（FastForwardState）
        // 演示特征：新增状态只需新增一个实现类，环境类 PlayerContext 与既有状态
        //         StartState/StopState 一行不改；外部通过 setState 即可切入新状态
        player.setState(new FastForwardState());
        System.out.println("当前状态：" + player.getState());

        // 8. 快进态下按【播放】：恢复常速播放
        // 演示特征：新状态自动接入既有按键体系——同一句 doAction("play")，
        //         当前状态对象不同（快进态），行为就不同，环境类依旧零判断
        System.out.println("\n--- 快进态按【播放】：快进 → 恢复常速播放 ---");
        player.doAction("play");
        System.out.println("当前状态：" + player.getState());

        // 9. 再次切入快进态后按【停止】：快进 → 停止
        // 演示特征：新状态与既有状态可自由双向流转，状态机由两态顺利扩展为三态
        player.setState(new FastForwardState());
        System.out.println("\n--- 快进态按【停止】：快进 → 停止 ---");
        player.doAction("stop");
        System.out.println("当前状态：" + player.getState());

        System.out.println("==================================================");
    }
}
