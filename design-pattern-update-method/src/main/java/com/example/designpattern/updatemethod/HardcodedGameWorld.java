package com.example.designpattern.updatemethod;

/**
 * 【更新方法模式】(Update Method，游戏编程类)——硬编码主循环（反例）：对象行为写死在主循环里，加新对象要改循环
 * 意图：作为反面教材——不抽 update 接口时，主循环必须认识每个具体对象、
 *      把每个对象的行为代码都写在自己肚子里；对象一多，主循环就成了
 *      意大利面条（比喻：纠缠成一团、理不清的代码）。
 * 角色：反例主循环（Hard-coded Main Loop）——没有 update 接口时的错误示范。
 * 类结构：自己持有 playerX/npcX/npcRight 等所有对象的状态，run() 里每帧用
 *         if-else 分对象写行为；与正解 GameWorld（面向接口遍历 update）对照，
 *         被 UpdateMethodDemo 演示。
 * 设计思路：反例的病灶是"主循环知道太多"——对象的状态、行为全摊在主循环里，
 *         加一种新对象（无人机、子弹、野怪……）就要在主循环里再塞一段代码，
 *         所有对象共享一份大函数，改一处动全身；对照正解：对象自带 update，
 *         主循环只认接口，加对象=新类 + addObject 一行。
 * 适用场景：仅用于教学对照；真实游戏开发中哪怕只有两种对象也不该这么写。
 * 通俗理解：入场式的"背谱指挥"——不列方阵名单，把每个方阵的每个动作都背在
 *         自己脑子里，每拍自己一个人演所有方阵；来一个新方阵，指挥就得重新背谱。
 */
public class HardcodedGameWorld {

    /** 巡逻路线端点（反例：连这个常量都属于主循环自己的记忆） */
    private static final int ROUTE_END = 10;

    /** 玩家位置（反例：主循环亲自持有每个对象的状态） */
    private int playerX;

    /** 巡逻者位置（反例：状态全摊在主循环里） */
    private int npcX;

    /** 巡逻者方向（反例：状态机逻辑也写在主循环里） */
    private boolean npcRight = true;

    /**
     * 跑反例主循环：每帧用 if-else 挨个对象写死行为——对象的行为代码都堆在循环里
     *
     * @param frames              总帧数
     * @param frameIntervalMillis 帧间隔（毫秒）
     * @throws InterruptedException 帧间睡眠被中断
     */
    public void run(int frames, long frameIntervalMillis) throws InterruptedException {
        for (int frame = 1; frame <= frames; frame++) {
            System.out.println("--- 反例第 " + frame + " 帧：主循环亲自上阵（if-else 写死每种对象） ---");
            // 玩家行为写死在主循环里
            playerX += 2;
            System.out.println("    [玩家] 向前奔跑，当前位置 " + playerX + " 米（主循环亲自算）");
            // 巡逻者行为也写死在主循环里
            if (npcRight) {
                npcX++;
                if (npcX >= ROUTE_END) {
                    npcRight = false;
                }
            } else {
                npcX--;
                if (npcX <= 0) {
                    npcRight = true;
                }
            }
            System.out.println("    [巡逻者] 巡逻到 " + npcX + " 米（主循环亲自算）");
            if (frame < frames) {
                Thread.sleep(frameIntervalMillis);
            }
        }
    }
}
