package com.example.designpattern.gameloop;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 【游戏循环】(Game Loop,架构类)——演示客户端:启动两种循环变体各跑约 5 帧,观察"输入→更新→渲染"的固定节拍
 * 角色:客户端(Client)——组装世界、渲染器与循环,负责启动与停止
 * 类结构:GameLoopDemo 组装 GameWorld/GameRenderer 与两个循环变体(SimpleGameLoop 一体化、
 *         CallbackGameLoop 回调解耦),把循环放到独立线程启动,主线程睡约 5 帧时长后 stop() 并回收线程。
 * 设计思路:验收游戏循环的三个核心特性——(1) 永不自行停止的无限循环(只能靠标志位 stop 刹车);
 *         (2) 每帧固定节拍"处理输入→更新→渲染";(3) 循环骨架可与业务解耦(两种变体共用同一骨架)。
 * 适用场景:教学演示;游戏循环 = 持续处理输入→更新→渲染,服务端游戏(逻辑跑在服务器的主循环)
 *         与 GUI 事件循环同构——Java Swing 的 EDT(事件派发线程)就是一个永不停止的
 *         while 循环,不停从事件队列取鼠标/键盘事件处理。
 * 通俗理解:本演示就是"开两台跑步机(两个循环变体)各跑约 5 步,看运动员按口令做的三步动作";
 *         一台是运动员自己包揽全部动作(一体化),一台是选手按教练口令自由发挥(回调解耦)。
 */
public class GameLoopDemo {

    /**
     * 程序入口:依次演示一体化循环与回调式循环,各跑约 5 帧后停止
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 游戏循环模式(Game Loop)演示 ==========");

        // 1. 准备世界与渲染器
        //    演示特征:循环只是"发动机",世界状态(模型)与渲染器(视图)是它的燃料——三者先分开组装
        System.out.println("--- 第 1 步:准备游戏世界(状态)与渲染器(表现) ---");
        GameWorld world = new GameWorld();
        GameRenderer renderer = new GameRenderer();
        System.out.println("  世界已创建:玩家初始位置 4(共 10 格)、方向右、得分 0");

        // 2. 变体一:一体化循环——三步全由循环类自己完成
        //    演示特征:循环类直连世界与渲染器,输入/更新/渲染细节写死在类里;固定帧率由骨架 sleep 控制
        System.out.println("\n--- 第 2 步:变体一(一体化循环),固定帧率 5 帧/秒,跑约 5 帧 ---");
        SimpleGameLoop simpleLoop = new SimpleGameLoop(world, renderer, 5);
        // 模拟键盘输入:预先塞三条方向指令,循环每帧消费一条
        simpleLoop.enqueueInput("左");
        simpleLoop.enqueueInput("左");
        simpleLoop.enqueueInput("右");
        // 把循环放到独立线程执行(lambda:一行匿名函数,run 方法体即 lambda 体),主线程不阻塞
        Thread simpleThread = new Thread(new Runnable() {
            @Override
            public void run() {
                simpleLoop.start();
            }
        }, "一体化循环线程");
        simpleThread.start();
        sleepMillis(1100);          // 主线程睡约 5 帧时长(5 帧 × 200 毫秒),期间循环线程持续跑帧
        simpleLoop.stop();          // 演示特征:置运行标志为 false,循环跑完当前帧后自行退出——无限循环靠标志位刹车
        joinQuietly(simpleThread);  // 等循环线程退出,保证输出顺序

        // 3. 变体二:回调式循环——同一个骨架,三步细节用 lambda 回调注入
        //    演示特征:循环只当发动机喊口令,输入/更新/渲染的细节全部由外部回调提供(引擎式做法)
        System.out.println("\n--- 第 3 步:变体二(回调解耦循环),同样 5 帧/秒,跑约 5 帧 ---");
        GameWorld world2 = new GameWorld();
        GameRenderer renderer2 = new GameRenderer();
        // 键盘模拟队列:回调通过捕获(闭包:函数记住了定义处的外部变量)共享这个队列
        final Deque<String> inputQueue = new ArrayDeque<String>();
        inputQueue.offerLast("右");
        inputQueue.offerLast("右");
        inputQueue.offerLast("右");
        inputQueue.offerLast("左");
        // 输入回调:从队列取指令(业务逻辑完全在循环类之外)
        Runnable inputCallback = new Runnable() {
            @Override
            public void run() {
                String command = inputQueue.pollFirst();
                if (command != null) {
                    world2.setDirection(command);
                    System.out.println("取到指令[" + command + "],玩家方向改为 " + world2.getDirection());
                } else {
                    System.out.println("输入队列为空,玩家方向保持 " + world2.getDirection());
                }
            }
        };
        // 更新回调:推进世界状态
        Runnable updateCallback = new Runnable() {
            @Override
            public void run() {
                int before = world2.getPlayerX();
                world2.update();
                System.out.println("玩家从位置 " + before + " 走到 " + world2.getPlayerX()
                        + "(撞墙会调头),得分增至 " + world2.getScore());
            }
        };
        // 渲染回调:画画面
        Runnable renderCallback = new Runnable() {
            @Override
            public void run() {
                renderer2.render(world2);
            }
        };
        // 同一 GameLoop 骨架 + 三份回调 = 一个全新的循环,骨架代码一行未改
        CallbackGameLoop callbackLoop = new CallbackGameLoop(world2, renderer2, 5,
                inputCallback, updateCallback, renderCallback);
        Thread callbackThread = new Thread(new Runnable() {
            @Override
            public void run() {
                callbackLoop.start();
            }
        }, "回调式循环线程");
        callbackThread.start();
        sleepMillis(1100);
        callbackLoop.stop();
        joinQuietly(callbackThread);

        // 4. 总结:两种变体对比与真实框架对照
        //    演示特征:两种变体共用同一循环骨架(模板方法复用),差异只在"三步细节写在哪"——
        //    一体化写死在循环类里,回调式由外部注入——这正是"节拍"与"内容"的解耦
        System.out.println("\n--- 第 4 步:两种变体对比与真实框架对照 ---");
        System.out.println("  一体化循环: 三步都写在循环类里,小游戏直来直去,但循环与业务代码耦合");
        System.out.println("  回调式循环: 循环只当发动机,业务以回调注入——引擎做法(Unity 引擎主循环每帧回调脚本的 Update)");
        System.out.println("  游戏循环 = 持续处理输入→更新→渲染,永不停止直到退出");
        System.out.println("  同构:Java Swing 的 EDT(事件派发线程)就是一个不停从事件队列取鼠标/键盘事件处理的 while 循环");

        System.out.println("==================================================");
    }

    /**
     * 安静地睡一会儿(封装 InterruptedException 处理,演示代码不向外抛)
     * @param millis 睡眠毫秒数
     */
    private static void sleepMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // 恢复中断状态,遵循 Java 中断惯例
        }
    }

    /**
     * 安静地等待线程结束(最多等 2 秒)
     * @param thread 要等待的线程
     */
    private static void joinQuietly(Thread thread) {
        try {
            thread.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
