package com.example.designpattern.updatemethod;

/**
 * 【更新方法模式】(Update Method，游戏编程类)——玩家对象：每帧狂奔两步，偶尔来个跳跃动作
 * 意图：演示第一个可更新对象——状态（位置、更新次数）私有自持，每帧 update
 *      自己推进；主循环之外无人驱动它，它也不依赖任何外部输入。
 * 角色：具体游戏对象（Concrete Game Object，玩家）——update 契约的实现者之一。
 * 类结构：持有 position（当前位置）与 updateCount（已更新次数，用于隔几帧做跳跃动作）；
 *         update() 里位置 +2、计数 +1、每第 3 帧额外输出跳跃；被 GameWorld 加入
 *         对象列表统一驱动，与 Npc 并列，被 UpdateMethodDemo 演示。
 * 设计思路：每帧做什么完全封装在 update 内部——外界的"统一节拍"只负责按时喊，
 *         不负责内容；内部计时器（updateCount 对 3 取余）演示"对象可以有自己的节奏
 *         嵌套在统一节拍里"（每帧都更新，但每 3 帧才跳跃）。
 * 适用场景（真实框架对照）：Unity 中玩家角色的脚本——Update() 每帧被引擎调用，
 *         内部读输入、移位置、放动画；角色的状态永远属于角色自己。
 * 通俗理解：入场式里的"跑步方阵"——指挥每拍喊"动！"，方阵就自己向前跑两步，
 *         每逢第 3 拍还集体喊一声口号（跳跃）；指挥不用管方阵怎么跑。
 */
public class Player implements GameObject {

    /** 玩家名字（演示多个对象时便于区分输出） */
    private final String name;

    /** 当前位置（米）：每帧前进 2 米 */
    private int position;

    /** 已更新次数：内部计时器，每第 3 帧做一次跳跃动作 */
    private int updateCount;

    /**
     * 创建玩家：站在起点（位置 0）
     *
     * @param name 玩家名字
     */
    public Player(String name) {
        this.name = name;
        this.position = 0;
        this.updateCount = 0;
    }

    /**
     * 每帧更新：前进 2 米，每第 3 帧额外做一个跳跃动作——状态推进全是玩家自己的私事
     */
    @Override
    public void update() {
        position += 2;      // 本帧动作一：向前奔跑 2 米
        updateCount++;      // 本帧动作二：内部计时 +1
        if (updateCount % 3 == 0) {
            // 统一节拍里的自有节奏：虽然每帧都被喊，但跳跃只在每第 3 帧发生
            System.out.println("    [玩家" + name + "] 跑到 " + position + " 米处，顺势起跳！（每 3 帧一跳）");
        } else {
            System.out.println("    [玩家" + name + "] 向前奔跑，当前位置 " + position + " 米");
        }
    }
}
