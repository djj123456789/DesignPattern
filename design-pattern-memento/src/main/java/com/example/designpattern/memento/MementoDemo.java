package com.example.designpattern.memento;

/**
 * 【备忘录模式】（Memento，行为型）——演示客户端：游戏关卡存档与读档
 * 角色：客户端（Client），驱动 发起人/备忘录/管理者 三者按协议协作。
 * 类结构：持有发起人（Originator）与管理者（CareTaker）两个对象；游戏进度变更
 *         时由发起人创建 Memento 交给管理者存档，需要回退时从管理者取回 Memento
 *         交还发起人恢复，客户端不接触任何内部状态字段。
 * 设计思路：演示"存/取分离、封装不破"的完整协作流程——发起人只负责打包/还原，
 *         管理者只负责保管，客户端按需在两个角色之间传递备忘录对象；多槽位存档
 *         证明状态快照可任意回退，只读备忘录证明外部无法篡改历史状态。
 * 适用场景：作为模式的演示/教学入口，也可作为"编辑器撤销栈、事务快照回滚"等
 *         真实场景的客户端调用示例参考。
 * 演示场景：玩家一路闯关，每到新关卡就存一次档；在第 3 关被 BOSS 击败后，
 *           通过读档回到上一个存档点，实现"读档复活"；
 *           存档（CareTaker 保管的 Memento）只读不可改，外部无法篡改存档内容。
 * <p>
 * 通俗理解：游戏存档/读档的完整流程——玩家每过一关存一次档，
 *         打 BOSS 阵亡后读档复活，还能回退到更早的存档；
 *         存档是当时的完整快照，读档恢复状态，存档本身不允许篡改。
 * 运行方式：java com.example.designpattern.memento.MementoDemo
 */
public class MementoDemo {

    /**
     * 演示入口：闯关存档、战败读档复活、多槽位回退与存档只读验证。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 备忘录模式（Memento）演示 ==========");

        // 1. 游戏开始，玩家进入第 1 关
        Originator game = new Originator();
        game.setState("第 1 关：新手村");
        System.out.println("当前进度：" + game.getState());

        // 2. 在第 1 关存档（槽位 0）
        CareTaker saveManager = new CareTaker();
        // 演示特征：由发起人自己打包状态快照，客户端只把备忘录转交给管理者保管
        saveManager.add(game.saveStateToMemento());
        System.out.println(">>> 已在槽位 0 存档");

        // 3. 闯关成功进入第 2 关，再次存档（槽位 1）
        game.setState("第 2 关：迷雾森林");
        System.out.println("当前进度：" + game.getState());
        saveManager.add(game.saveStateToMemento());
        System.out.println(">>> 已在槽位 1 存档");

        // 4. 进入第 3 关挑战 BOSS，不幸被击败
        game.setState("第 3 关：魔王城");
        System.out.println("当前进度：" + game.getState());
        System.out.println(">>> 挑战 BOSS 失败，角色阵亡！");

        // 5. 读档槽位 1：回到第 2 关，读档复活
        // 演示特征：从管理者取回备忘录交还发起人，由发起人自行恢复内部状态
        game.getStateFromMemento(saveManager.get(1));
        System.out.println(">>> 读档槽位 1，当前进度：" + game.getState());

        // 6. 再读档槽位 0：回到第 1 关，证明多个存档可任意回退
        // 演示特征：多个快照并存于管理者处，可按槽位任意回退到历史任一状态
        game.getStateFromMemento(saveManager.get(0));
        System.out.println(">>> 读档槽位 0，当前进度：" + game.getState());

        // 7. 尝试篡改存档？Memento 只有 getter 没有 setter，外部只能读不能写
        // 演示特征：备忘录只读设计保证存档不可篡改，封装性未被破坏
        Memento slot1 = saveManager.get(1);
        System.out.println("槽位 1 存档内容只读：" + slot1.getState() + "（存档不可篡改）");

        // 8. 新增演示：按存档名管理多存档——命名存档管理器（NamedSaveManager）
        // 演示特征：管理者角色可以有多种保管策略——新管理器改用"存档名"代替"槽位
        //         序号"存取，发起人 Originator 与备忘录 Memento 一行代码不改即可复用
        NamedSaveManager namedManager = new NamedSaveManager();
        namedManager.save("新手村存档", game.saveStateToMemento()); // 此刻进度为第 1 关
        System.out.println(">>> 已按名存档：\"新手村存档\"（当前进度：" + game.getState() + "）");
        game.setState("第 2 关：迷雾森林");
        System.out.println("当前进度：" + game.getState());
        namedManager.save("迷雾森林存档", game.saveStateToMemento());
        System.out.println(">>> 已按名存档：\"迷雾森林存档\"");
        game.setState("第 3 关：魔王城");
        System.out.println("当前进度：" + game.getState());

        // 9. 新增演示：按名读档，"撤销"到任意历史点
        // 演示特征：不用数槽位序号，直接点名取档——名字对应哪个快照就回退到哪里，
        //         多存档管理与任意历史点回退都更直观
        game.getStateFromMemento(namedManager.load("新手村存档"));
        System.out.println(">>> 按名读档\"新手村存档\"，当前进度：" + game.getState());
        game.getStateFromMemento(namedManager.load("迷雾森林存档"));
        System.out.println(">>> 按名读档\"迷雾森林存档\"，当前进度：" + game.getState());

        // 10. 新增演示：命名存档簿可查询存档是否存在（contains）
        // 演示特征：管理者只提供保管/取档能力，不泄露状态内容——封装性依旧完好
        System.out.println("是否已存\"BOSS 战前存档\"？" + namedManager.contains("BOSS 战前存档"));

        System.out.println("==================================================");
    }
}
