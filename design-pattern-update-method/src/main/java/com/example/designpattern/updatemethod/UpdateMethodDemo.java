package com.example.designpattern.updatemethod;

/**
 * 【更新方法模式】(Update Method，游戏编程类)——演示客户端：先看主循环反例，再看统一 update 的正解与扩展
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 HardcodedGameWorld（硬编码主循环反例）、GameWorld（主循环）、Player/Npc/Drone（游戏对象）等模式角色组装起来跑一遍
 * 类结构：UpdateMethodDemo 扮演编排者：变体一用 HardcodedGameWorld 演示"行为写死在
 *         主循环"的反例；变体二用 GameWorld 驱动 Player/Npc 两个对象在统一节拍下
 *         各自动作；再现场新增一个 Drone 对象演示"加对象不改主循环"；
 *         与 GameObject/Player/Npc/Drone/GameWorld 协作演示。
 * 设计思路：分五步演示——(1) 变体一（反例）：硬编码主循环跑 2 帧，看对象行为与
 *         主循环焊死；(2) 变体二（正解）：创建玩家与巡逻者加入世界；(3) 主循环
 *         run 5 帧×400 毫秒——统一节拍下两个对象各自演进（玩家狂奔+隔帧跳跃、
 *         巡逻者往返折返）；(4) 开闭原则验证：加一个"无人机"对象——只写新类
 *         加一行 addObject，主循环一行不改；(5) 对照 Unity 与游戏循环模式讲解。
 *         主循环帧数固定、睡眠确定，演示输出确定、干净退出。
 * 适用场景：教学演示，直观感受"每个对象一个 update、主循环统一驱动"的解耦价值。
 * 运行方式：java com.example.designpattern.updatemethod.UpdateMethodDemo
 * 通俗理解：同一场入场式两种指挥——背谱指挥（反例）把每个方阵动作都背在脑子里，
 *         一个人演全场；名单指挥（正解）按名单每拍喊"动！"，方阵自己动自己的；
 *         新方阵入场，前者要重新背谱，后者往名单上添一行即可。
 */
public class UpdateMethodDemo {

    /**
     * 程序入口：演示更新方法模式——主循环统一驱动，每个对象各带 update 各自演进
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主循环帧间睡眠被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 更新方法模式（Update Method）演示 ==========");
        System.out.println("玩法：主循环（指挥）每拍喊一次“动！”，每个对象（方阵）自己 update 一步\n");

        // 1. 变体一：主循环反例——行为写死在循环里
        //    演示特征：没有 update 接口的恶果——主循环认识每个具体对象、包办每个
        //    对象的行为；对象一多，主循环就成意大利面条（比喻纠缠成一团的代码）
        System.out.println("【第一步】变体一：反例——主循环硬编码每个对象的行为（跑 2 帧）");
        HardcodedGameWorld hardcoded = new HardcodedGameWorld();
        hardcoded.run(2, 400L);
        System.out.println("  >> 点评：玩家、巡逻者的状态和行为全焊死在主循环里，加新对象=改主循环\n");

        // 2. 变体二：正解——创建两个游戏对象加入世界
        //    演示特征：对象自带 update——每个对象的"每帧做什么"封装在自己类里，
        //    世界只登记接口引用，不认识具体类
        System.out.println("【第二步】变体二：正解——创建两个游戏对象加入世界");
        GameWorld world = new GameWorld();
        world.addObject(new Player("小明"));
        world.addObject(new Npc());
        System.out.println("  >> 世界只认 GameObject 接口：玩家（狂奔+跳跃）与巡逻者（往返巡逻）各带自己的 update\n");

        // 3. 主循环统一驱动 5 帧
        //    演示特征：统一节拍、各自演进——每 400ms 一拍共 5 拍，两个对象在
        //    同一节拍下动作完全不同：玩家每帧 +2 米、每 3 帧跳跃；巡逻者每帧 ±1 米、
        //    到端点折返；主循环对各自细节一无所知
        System.out.println("【第三步】主循环统一驱动 5 帧（每拍 400ms）……");
        world.run(5, 400L);
        System.out.println("  >> 5 帧跑完：两个对象在统一节拍下各自演进，主循环干净收工\n");

        // 4. 开闭原则验证：现场新增一种对象
        //    演示特征：扩展不用改主循环——加"无人机"对象只需写新类 + addObject 一行；
        //    对照第一步反例"加新对象要改主循环 if-else"
        System.out.println("【第四步】开闭原则验证：新增无人机对象，主循环一行不改");
        world.addObject(new Drone());
        world.run(2, 400L);
        System.out.println("  >> 主循环（GameWorld）一行未改，新增对象立即被统一节拍驱动\n");

        // 5. 对照真实框架
        //    演示特征：模式的真实落地与边界——与游戏循环、事件机制的分工
        System.out.println("【第五步】对照真实世界");
        System.out.println("  - Unity MonoBehaviour：引擎每帧自动遍历调用所有脚本的 Update()");
        System.out.println("  - 与游戏循环模式（本项目 game-loop 模块）搭配：游戏循环负责打节拍（固定/变速帧率），");
        System.out.println("    更新方法负责响应节拍（每个对象这一帧做什么）——一个是鼓点，一个是舞步");
        System.out.println("  - 与观察者/事件对比：更新方法=每帧轮询（主动每帧去看），");
        System.out.println("    事件=变化时通知（出事才喊人）——高频连续变化用更新方法，稀疏偶发事件用事件");

        System.out.println("\n==================================================");
        System.out.println("总结：更新方法=每个对象一个 update，主循环统一驱动——对象各自演进，主循环永不变脸");
    }
}
