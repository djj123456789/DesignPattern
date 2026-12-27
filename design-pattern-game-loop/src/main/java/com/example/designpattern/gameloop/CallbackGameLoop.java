package com.example.designpattern.gameloop;

/**
 * 【游戏循环】(Game Loop,架构类)——变体二(回调解耦循环):循环只当"发动机",输入/更新/渲染三步作为回调注入
 * 角色:循环器(Loop)的具体实现——回调驱动的解耦式循环
 * 类结构:继承 GameLoop 骨架;构造时注入三个 Runnable(可运行任务:一段可以当作参数传递、
 *         由别人在合适时机调用的代码)回调,run() 的每个环节只是调用对应回调,
 *         循环类本身完全不知道业务细节。
 * 设计思路:把"节拍"(骨架)与"内容"(回调)彻底解耦——同一个循环骨架可以驱动任何游戏逻辑,
 *         这正是现代引擎的做法:Unity 的引擎循环固定回调你脚本里的 Update(),引擎不认识
 *         你的业务代码,你的业务代码也不用自己写 while(true) 循环——循环只归引擎所有。
 * 适用场景:引擎/框架的循环内核;需要复用同一循环骨架跑不同逻辑的场合。
 * 通俗理解:回调式循环就像"跑步机 + 教练喊口令"——机器(骨架)只管转,教练按节拍喊
 *         "看输入!更新!渲染!",每一步具体干什么由选手(回调)自己决定,教练不代劳。
 */
public class CallbackGameLoop extends GameLoop {

    /** 每帧"处理输入"环节执行的回调 */
    private final Runnable inputCallback;

    /** 每帧"更新状态"环节执行的回调 */
    private final Runnable updateCallback;

    /** 每帧"渲染画面"环节执行的回调 */
    private final Runnable renderCallback;

    /**
     * 构造回调式循环:注入三个环节各自要执行的动作(回调:把一段代码作为参数传进去,由骨架在合适时机调用)
     * @param world 游戏世界状态
     * @param renderer 渲染器
     * @param fps 帧率(每秒帧数)
     * @param inputCallback 每帧"处理输入"环节执行的回调
     * @param updateCallback 每帧"更新状态"环节执行的回调
     * @param renderCallback 每帧"渲染画面"环节执行的回调
     */
    public CallbackGameLoop(GameWorld world, GameRenderer renderer, int fps,
                            Runnable inputCallback, Runnable updateCallback, Runnable renderCallback) {
        super(world, renderer, fps);
        this.inputCallback = inputCallback;
        this.updateCallback = updateCallback;
        this.renderCallback = renderCallback;
    }

    /**
     * 处理输入(循环第一步):骨架自己不实现输入逻辑,只把"该处理输入了"这个节拍通知给回调
     * 为什么只转发:循环与业务解耦——换成键盘、手柄还是网络指令,循环类一行都不用改。
     */
    @Override
    protected void processInput() {
        inputCallback.run();
    }

    /**
     * 更新状态(循环第二步):把"该推进世界了"的节拍通知给回调
     */
    @Override
    protected void update() {
        updateCallback.run();
    }

    /**
     * 渲染画面(循环第三步):把"该画画面了"的节拍通知给回调
     */
    @Override
    protected void render() {
        renderCallback.run();
    }
}
