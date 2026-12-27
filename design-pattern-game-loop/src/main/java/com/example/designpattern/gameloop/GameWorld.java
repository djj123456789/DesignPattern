package com.example.designpattern.gameloop;

/**
 * 【游戏循环】(Game Loop,架构类)——游戏世界状态:玩家位置、移动方向与分数,只存状态、不管怎么画怎么驱动
 * 角色:模型(Model,世界状态)——游戏循环三个环节中"更新"环节操作的对象,循环的"内容"
 * 类结构:被 GameLoop 骨架及其两个变体(SimpleGameLoop/CallbackGameLoop)持有并驱动;
 *         setDirection(String) 由"处理输入"环节调用,update() 由"更新状态"环节调用;
 *         GameRenderer 只读它的状态做渲染,从不修改它——状态与表现彻底分离。
 * 设计思路:把"世界长什么样"(状态)、"怎么画出来"(渲染)、"怎么驱动它"(循环)拆成三个角色——
 *         世界只负责记住玩家在哪、朝哪走、得了多少分,并提供一个 update() 模拟世界的自主演变
 *         (即使玩家不动,分数也随时间增长)。这样渲染器与循环骨架都可以独立替换,世界不感知它们。
 * 适用场景:游戏里的地图/角色/得分等运行时状态;GUI 程序的数据模型(Model)——Swing 的 MVC 中
 *         Model 存放界面状态,渲染由 View(视图)完成,两者互不干扰。
 * 通俗理解:游戏世界就像"棋盘"——只记录棋子现在的位置和比分;至于棋子是谁挪的(循环)、
 *         观众怎么看到的(渲染),棋盘一概不管。
 */
public class GameWorld {

    /** 赛道长度(演示用一维场地:0~9 共 10 格,简化地图) */
    public static final int TRACK_LENGTH = 10;

    /** 玩家当前位置(格子下标 0~TRACK_LENGTH-1) */
    private int playerX;

    /** 玩家当前移动方向:"右" 或 "左",由"处理输入"环节设置 */
    private String direction;

    /** 玩家得分:每帧世界自主演变时自然增长 */
    private int score;

    /**
     * 创建游戏世界:玩家站在赛道中央、面朝右、零分
     */
    public GameWorld() {
        this.playerX = 4;
        this.direction = "右";
        this.score = 0;
    }

    /**
     * 获取玩家当前位置
     * @return 格子下标(0 起)
     */
    public int getPlayerX() {
        return playerX;
    }

    /**
     * 获取玩家当前方向
     * @return "右" 或 "左"
     */
    public String getDirection() {
        return direction;
    }

    /**
     * 获取当前得分
     * @return 分数
     */
    public int getScore() {
        return score;
    }

    /**
     * 设置玩家移动方向(供"处理输入"环节调用:把玩家按键翻译成世界能懂的方向)
     * @param direction 方向文字,只接受"右"/"左",其他值忽略
     */
    public void setDirection(String direction) {
        if ("右".equals(direction) || "左".equals(direction)) {
            this.direction = direction;
        }
    }

    /**
     * 更新世界状态(供"更新"环节调用):玩家按当前方向前进一格,撞到赛道两端就调头,分数每帧自然增长
     * 为什么撞墙调头:让世界在无人输入时也能"自主演变",演示循环中"更新"环节的独立意义。
     */
    public void update() {
        // 按当前方向移动一格;到达赛道尽头(0 或 TRACK_LENGTH-1)就调头,下一帧反向走
        if ("右".equals(direction)) {
            if (playerX < TRACK_LENGTH - 1) {
                playerX++;
            } else {
                direction = "左";   // 撞右墙:调头
            }
        } else {
            if (playerX > 0) {
                playerX--;
            } else {
                direction = "右";   // 撞左墙:调头
            }
        }
        // 分数每帧自然 +10:代表"即使玩家不动,世界也在按自己的节奏演变"(如时间流逝、生命回复)
        score += 10;
    }
}
