package com.example.designpattern.gameloop;

/**
 * 【游戏循环】(Game Loop,架构类)——渲染器:把游戏世界状态画成一帧文字画面,只读状态、从不修改
 * 角色:视图(View)——游戏循环三个环节中"渲染"环节的执行者
 * 类结构:被 GameLoop 骨架及其两个变体(SimpleGameLoop/CallbackGameLoop)持有;
 *         render(GameWorld) 读取世界状态并打印一行赛道画面,对世界只读不改。
 * 设计思路:渲染独立成类,循环里每帧调一次 render() 即可;将来换成真正的图形引擎
 *         (如 Unity 的 Camera 渲染)只需替换本类,世界与循环都不用动——
 *         这就是"状态、逻辑、表现分离"带来的可替换性。
 * 适用场景:本演示用文字画板;真实游戏对应 GPU(显卡)渲染管线;Swing 的
 *         paintComponent(Graphics) 也是"把状态画出来"的渲染环节,由 EDT 在合适时机调用。
 * 通俗理解:渲染器就是"赛况解说员"——看着棋盘把当前局面念给观众听,自己绝不动棋子。
 */
public class GameRenderer {

    /**
     * 渲染一帧:把玩家位置画成一行赛道(P 表示玩家),并打印方向与得分
     * @param world 要渲染的游戏世界(只读,不修改)
     */
    public void render(GameWorld world) {
        StringBuilder track = new StringBuilder();
        for (int i = 0; i < GameWorld.TRACK_LENGTH; i++) {
            // 玩家所在的格子画 P,其余画 -,形成一行可读的赛道
            track.append(i == world.getPlayerX() ? "P" : "-");
        }
        System.out.println("[" + track + "]  方向=" + world.getDirection() + "  得分=" + world.getScore());
    }
}
