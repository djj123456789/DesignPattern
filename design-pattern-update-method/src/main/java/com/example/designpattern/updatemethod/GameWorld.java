package com.example.designpattern.updatemethod;

import java.util.ArrayList;
import java.util.List;

/**
 * 【更新方法模式】(Update Method，游戏编程类)——游戏世界：持对象列表的主循环，每帧统一喊"动！"
 * 意图：把"驱动所有对象"的责任集中到一个主循环——每帧遍历对象列表逐个调用
 *       update()，帧与帧之间睡固定间隔（节拍）；对象与对象、对象与循环彼此解耦。
 * 角色：主循环/世界（Game World / Main Loop）——统一节拍的发出者。
 * 类结构：持有 List&lt;GameObject&gt; 对象列表；addObject() 登记对象（任何实现 GameObject
 *         接口的都能进世界）；run(frames, frameIntervalMillis) 跑主循环：每帧打印
 *         帧头、遍历调用 update()、除最后一帧外睡间隔毫秒；被 UpdateMethodDemo 调用。
 * 设计思路：主循环只面向 GameObject 接口（不认识 Player/Npc 具体类）——
 *         这是"新增对象不改主循环"的关键；固定间隔 sleep 模拟固定帧率（每秒帧数，
 *         如 60 FPS 即每帧约 16 毫秒），演示里放慢到 400 毫秒让过程看得清。
 * 适用场景（真实框架对照）：Unity 引擎的帧循环——每帧引擎遍历场景里所有
 *         MonoBehaviour 调 Update()；与游戏循环模式（本项目 game-loop 模块）的分工：
 *         游戏循环负责"节拍怎么打"（固定/变速/多线程），更新方法负责"每个对象怎么响应节拍"。
 * 通俗理解：运动会入场式的"现场指挥"——指挥（主循环）手里只有一张方阵名单
 *         （对象列表），每拍按名单挨个喊"动！"（遍历 update），喊完一拍歇半秒
 *         再喊下一拍；名单上写的是"方阵"这个头衔（接口），具体跳什么指挥不背。
 */
public class GameWorld {

    /** 对象列表：世界里的全部可更新对象（只存接口引用，不认识具体类） */
    private final List<GameObject> objects = new ArrayList<GameObject>();

    /**
     * 登记一个游戏对象：实现 GameObject 接口的任何对象都能进世界、被主循环驱动
     *
     * @param object 要加入世界的游戏对象
     */
    public void addObject(GameObject object) {
        objects.add(object);
    }

    /**
     * 跑主循环：共 frames 帧，每帧遍历调用所有对象的 update()，帧间睡 frameIntervalMillis 毫秒
     * 为什么最后一帧不睡：跑完最后一帧立刻收工，演示干净退出、不空等一拍。
     *
     * @param frames              总帧数
     * @param frameIntervalMillis 帧间隔（毫秒，模拟固定帧率的节拍）
     * @throws InterruptedException 帧间睡眠被中断
     */
    public void run(int frames, long frameIntervalMillis) throws InterruptedException {
        for (int frame = 1; frame <= frames; frame++) {
            System.out.println("--- 第 " + frame + " 帧：主循环统一喊一声“动！” ---");
            for (GameObject object : objects) {
                object.update();    // 统一节拍：每个对象在同一帧里各自动作一步
            }
            if (frame < frames) {
                Thread.sleep(frameIntervalMillis);  // 节拍间隔：真实游戏是 16ms（60FPS），演示放慢到 400ms
            }
        }
    }
}
