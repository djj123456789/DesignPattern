package com.example.designpattern.updatemethod;

/**
 * 【更新方法模式】(Update Method，游戏编程类)——无人机对象：第三个可更新对象，证明"加对象不用改主循环"
 * 意图：演示模式的开闭原则（对扩展开放、对修改关闭）——新增一种对象只需写新类
 *      实现 GameObject 接口，主循环与已有对象一行不改。
 * 角色：具体游戏对象（Concrete Game Object，无人机）——update 契约的实现者之三。
 * 类结构：持有 altitude（悬停高度）与 circles（已更新帧数）；update() 里模拟
 *         空中悬停盘旋；被 UpdateMethodDemo 在演示中途 addObject 进 GameWorld——
 *         此刻起它立即被主循环的统一节拍驱动。
 * 设计思路：本类存在的意义就是"新面孔"——主循环只认 GameObject 接口，所以它
 *         无需向任何人报到，实现接口即自动获得被驱动的资格；这正是第一步反例
 *         （主循环 if-else 写死对象）做不到的。
 * 适用场景（真实框架对照）：Unity 中新增任何脚本组件——写个类继承 MonoBehaviour，
 *         挂到场景里，引擎下一帧就开始调它的 Update()，引擎代码零改动。
 * 通俗理解：入场式临时加入的"航模方阵"——名单指挥（主循环）看都不看它跳什么，
 *         名字往名单上一添（addObject），下一拍就跟着全场的节拍一起动。
 */
public class Drone implements GameObject {

    /** 已更新帧数：既当"每帧做点不一样的事"的计时器，又当盘旋圈数展示 */
    private int frames;

    /**
     * 每帧更新：悬停高度在 1~3 米间随帧循环起伏——自己的节奏自己做主
     */
    @Override
    public void update() {
        frames++;
        int altitude = (frames % 3) + 1;    // 高度随帧循环起伏（1→2→3→1……）
        System.out.println("    [无人机] 在 " + altitude + " 米高度盘旋（第 " + frames + " 帧），为入场式航拍");
    }
}
