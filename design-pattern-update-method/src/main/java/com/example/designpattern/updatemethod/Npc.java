package com.example.designpattern.updatemethod;

/**
 * 【更新方法模式】(Update Method，游戏编程类)——巡逻者对象：每帧沿巡逻路线挪一步，到端点就折返
 * 意图：演示第二个可更新对象——状态机（巡逻方向的切换逻辑）藏在 update 内部，
 *      主循环对它一无所知；两个对象在同一节拍下各自动作，互不打扰。
 * 角色：具体游戏对象（Concrete Game Object，巡逻者 NPC）——update 契约的实现者之二。
 * 类结构：持有 position（当前位置）与 movingRight（巡逻方向标志）；update() 里
 *         按方向挪一步，走到路线端点（0 或 10）自动折返；被 GameWorld 加入对象列表
 *         统一驱动，与 Player 并列，被 UpdateMethodDemo 演示。
 * 设计思路：巡逻是一个典型的状态机（按状态切换行为的逻辑）——方向就是状态，
 *         update 每帧做"按状态走一步 + 判断是否切换状态"；状态机整个封装在对象内部，
 *         主循环不需要知道 NPC 在巡逻还是发呆。与玩家的对比显示：同一接口下，
 *         每个对象的更新逻辑可以完全不同。
 * 适用场景（真实框架对照）：Unity 中 NPC 的 AI 脚本——Update() 里跑巡逻/追击等
 *         状态机逻辑；所有 AI 角色共享引擎节拍、各自维护状态。
 * 通俗理解：入场式里的"往返方阵"——指挥每拍喊"动！"，方阵在 0~10 米区间里
 *         来回走，走到头自己掉头；它和跑步方阵听的是同一个指挥，跳的却是另一套舞。
 */
public class Npc implements GameObject {

    /** 巡逻路线端点：0 ~ 10 米区间 */
    private static final int ROUTE_END = 10;

    /** 当前位置（米） */
    private int position;

    /** 巡逻方向：true=向右走，false=向左走（状态机的"状态"） */
    private boolean movingRight = true;

    /**
     * 每帧更新：按当前方向挪一步，走到端点自动折返（巡逻状态机每帧推进一格）
     */
    @Override
    public void update() {
        // 状态机推进：按当前方向走一步
        if (movingRight) {
            position++;
            if (position >= ROUTE_END) {
                movingRight = false;    // 走到右端点：切换状态，下一帧折返
                System.out.println("    [巡逻者] 走到 " + position + " 米处（右端点），掉头向左");
            } else {
                System.out.println("    [巡逻者] 向右巡逻，当前位置 " + position + " 米");
            }
        } else {
            position--;
            if (position <= 0) {
                movingRight = true;     // 走到左端点：切换状态，下一帧折返
                System.out.println("    [巡逻者] 走到 0 米处（左端点），掉头向右");
            } else {
                System.out.println("    [巡逻者] 向左巡逻，当前位置 " + position + " 米");
            }
        }
    }
}
