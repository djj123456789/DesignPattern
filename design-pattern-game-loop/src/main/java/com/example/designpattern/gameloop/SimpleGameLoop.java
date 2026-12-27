package com.example.designpattern.gameloop;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 【游戏循环】(Game Loop,架构类)——变体一(一体化循环):输入/更新/渲染三步全部由循环类自己直连世界与渲染器完成
 * 角色:循环器(Loop)的具体实现——简单一体化循环
 * 类结构:继承 GameLoop 骨架,实现三个抽象方法;额外持一个输入队列 Deque<String>
 *         (键盘模拟:演示程序先把指令塞进去,循环每帧"处理输入"环节取一条)。
 * 设计思路:小型游戏里最常用的写法——循环类把三步都干了,直来直去、一眼看懂;
 *         代价是循环与业务代码耦在一起,想换个游戏复用这个循环骨架就得改类甚至重写。
 * 适用场景:体量小、逻辑少的游戏原型;教学上与"回调解耦式"变体(CallbackGameLoop)对比。
 * 通俗理解:一体化循环就像"一个人连跑步机、领操、解说全包了"——自己按节拍干完所有活,简单直接。
 */
public class SimpleGameLoop extends GameLoop {

    /** 输入队列(键盘模拟):主程序先 enqueueInput("右") 塞指令,循环每帧取一条处理 */
    private final Deque<String> inputQueue = new ArrayDeque<String>();

    /**
     * 创建一体化循环
     * @param world 游戏世界状态
     * @param renderer 渲染器
     * @param fps 帧率(每秒帧数)
     */
    public SimpleGameLoop(GameWorld world, GameRenderer renderer, int fps) {
        super(world, renderer, fps);
    }

    /**
     * 把一条输入指令塞进队列(模拟玩家按了键,由演示程序在启动循环前/中调用)
     * @param command 指令文字,如"右"/"左"
     */
    public void enqueueInput(String command) {
        inputQueue.offerLast(command);
    }

    /**
     * 处理输入(循环第一步):从队列取一条指令设置世界方向;队列空则本帧无输入
     * 为什么用队列:按键可能比帧来得快,队列(先进先出)把按键攒起来逐帧消费,不会丢键。
     */
    @Override
    protected void processInput() {
        String command = inputQueue.pollFirst();
        if (command != null) {
            world.setDirection(command);
            System.out.println("取到指令[" + command + "],玩家方向改为 " + world.getDirection());
        } else {
            System.out.println("输入队列为空,玩家方向保持 " + world.getDirection());
        }
    }

    /**
     * 更新状态(循环第二步):驱动世界演变——玩家按方向移动、撞墙调头、分数增长
     */
    @Override
    protected void update() {
        int before = world.getPlayerX();
        world.update();
        System.out.println("玩家从位置 " + before + " 走到 " + world.getPlayerX()
                + "(撞墙会调头),得分增至 " + world.getScore());
    }

    /**
     * 渲染画面(循环第三步):把世界状态交给渲染器画出来
     */
    @Override
    protected void render() {
        renderer.render(world);
    }
}
