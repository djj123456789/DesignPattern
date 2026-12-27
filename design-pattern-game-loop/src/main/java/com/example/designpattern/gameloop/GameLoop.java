package com.example.designpattern.gameloop;

/**
 * 【游戏循环】(Game Loop,架构类)——循环骨架:while(运行中){ 处理输入 → 更新 → 渲染 → 控帧 },驱动游戏永不停转
 * 角色:循环器(Loop)——游戏主循环的骨架,规定"输入→更新→渲染"的固定节拍,三步细节交给子类实现
 * 类结构:持有 GameWorld(状态)与 GameRenderer(渲染器);提供 start()/stop() 用运行标志位控制启停;
 *         run() 是模板方法(固定流程不变,每步细节由子类实现),被 SimpleGameLoop(一体化)与
 *         CallbackGameLoop(回调解耦)两个变体继承;GameLoopDemo 在独立线程里启动循环跑约 5 帧后停止。
 * 设计思路:把"循环的节拍"(每帧做什么、每秒多少帧)与"每步具体怎么做"(子类实现)分离;
 *         运行标志位用 volatile(易变关键字:保证变量修改对其他线程立即可见)修饰,主线程一调 stop(),
 *         循环线程立刻感知并在跑完当前帧后退出;循环体本身是无限循环(没有退出条件的 while 循环),
 *         永不自停——游戏循环 = 持续处理输入→更新→渲染,服务端游戏与 GUI 事件循环同构。
 * 适用场景:Unity 主循环(引擎每帧回调脚本的 Update);Java Swing 的 EDT(事件派发线程:
 *         一个永不停止的 while 循环,不停从事件队列取出鼠标/键盘事件处理);嵌入式实时系统轮询。
 * 通俗理解:游戏循环就是"跑步机"——机器永远在转,人在上面按固定节奏做三件事:
 *         看你的动作(处理输入)、挪身体(更新状态)、看前方(渲染画面);要停下只能有人按停止键(stop)。
 */
public abstract class GameLoop {

    /** 帧率:每秒帧数(演示用 5 帧/秒,放慢节奏方便观察每一帧的三个环节) */
    protected final int fps;

    /** 运行标志:volatile 保证主线程 stop() 后,循环线程立刻可见(跨线程共享的开关变量必须 volatile) */
    private volatile boolean running;

    /** 帧计数器:从 1 开始编号,演示时打印"第 N 帧" */
    protected int frameCount;

    /** 游戏世界状态(模型) */
    protected final GameWorld world;

    /** 渲染器(视图) */
    protected final GameRenderer renderer;

    /**
     * 构造循环骨架
     * @param world 游戏世界状态
     * @param renderer 渲染器
     * @param fps 目标帧率(每秒帧数)
     */
    public GameLoop(GameWorld world, GameRenderer renderer, int fps) {
        this.world = world;
        this.renderer = renderer;
        this.fps = fps;
        this.running = false;
        this.frameCount = 0;
    }

    /**
     * 启动循环:置运行标志后进入 run(),由调用方决定在哪个线程执行(演示中放到独立线程)
     */
    public final void start() {
        if (running) {
            System.out.println("    [循环已在运行,忽略重复启动]");
            return;
        }
        running = true;
        run();
    }

    /**
     * 停止循环:把运行标志置为 false,循环线程跑完当前帧后退出(永不自行停止的循环靠它刹车)
     */
    public final void stop() {
        running = false;
    }

    /**
     * 主循环:只要运行标志为真,就按"处理输入→更新→渲染→控帧"的节拍无限重复
     * 为什么是无限循环:游戏世界必须"永不停转"——每一帧都重新读输入、推进状态、刷新画面,
     * 直到外部调用 stop() 把标志位置为 false;这正是游戏循环与普通"执行完就结束"程序的根本区别。
     */
    public final void run() {
        while (running) {
            frameCount++;
            // 每帧按固定节拍走三步,每步的细节由子类实现——循环骨架只负责"喊口令"
            System.out.println("  第 " + frameCount + " 帧:");
            System.out.print("    ① 处理输入: ");
            processInput();
            System.out.print("    ② 更新状态: ");
            update();
            System.out.print("    ③ 渲染画面: ");
            render();
            sleepPerFrame();
        }
        System.out.println("    [循环停止:运行标志被置为 false,共跑 " + frameCount + " 帧]");
    }

    /**
     * 查询循环是否还在运行
     * @return true=运行中,false=已停止
     */
    protected final boolean isRunning() {
        return running;
    }

    /**
     * 处理输入:读取玩家按键/指令并作用于世界(每帧第一步,子类实现细节)
     */
    protected abstract void processInput();

    /**
     * 更新状态:推进游戏世界演变(每帧第二步,子类实现细节)
     */
    protected abstract void update();

    /**
     * 渲染画面:把世界状态画出来(每帧第三步,子类实现细节)
     */
    protected abstract void render();

    /**
     * 控帧:sleep 睡满一帧的时长,把帧率钉在 fps 上(固定帧率:用 Thread.sleep 控制节奏)
     */
    private void sleepPerFrame() {
        try {
            Thread.sleep(1000L / fps);
        } catch (InterruptedException e) {
            // 线程被外部打断(如程序退出):恢复中断状态并停循环,避免吞掉中断信号
            Thread.currentThread().interrupt();
            running = false;
        }
    }
}
