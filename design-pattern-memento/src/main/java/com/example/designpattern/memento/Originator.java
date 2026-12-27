package com.example.designpattern.memento;

/**
 * 【备忘录模式】（Memento，行为型）——发起人：游戏
 * 意图：在不破坏封装性的前提下，捕获一个对象的内部状态，并在该对象之外保存这个状态，
 *       以便之后可将对象恢复到原先保存的状态。
 * 角色：发起人（Originator）
 * 类结构：自身持有可变状态 state；通过 saveStateToMemento() 把当前状态快照
 *         封装成 Memento 交给管理者 CareTaker 保管，需要回退时再通过
 *         getStateFromMemento(...) 从管理者取回的备忘录中恢复 state。
 * 设计思路：状态字段对外私有，只有发起人自己知道"如何打包状态、如何还原状态"；
 *         外部对象自始至终接触不到内部字段，只能保管或递交备忘录，由此同时满足
 *         "状态可外存"与"封装不破坏"两个看似矛盾的需求。
 * 适用场景：需要记录自身历史状态并支持回滚的业务对象（游戏进度、文档内容、
 *         表单草稿等）。
 * 说明：只有 Originator 能创建并读取存档；状态字段对外私有，
 *       外部（如 CareTaker）拿到存档后只能原样保管，无法窥探或篡改内容。
 * <p>
 * 通俗理解：打游戏的玩家——玩到哪一关自己最清楚，
 *         存档、读档也只有自己会操作：存档时把当前进度拍成一张照片（Memento），
 *         读档时照着照片把进度还原；别人既看不到也改不了你的游戏进度。
 */
public class Originator {

    /** 当前游戏进度（关卡描述） */
    private String state;

    /**
     * 更新当前进度：进入新关卡。
     *
     * @param state 新的关卡描述
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * 查询当前进度。
     *
     * @return 当前关卡描述
     */
    public String getState() {
        return state;
    }

    /**
     * 把当前状态快照保存为备忘录（存档）。
     *
     * @return 包含当前状态的备忘录对象
     */
    public Memento saveStateToMemento() {
        return new Memento(state);
    }

    /**
     * 从备忘录恢复状态（读档）。
     *
     * @param memento 之前保存的备忘录，其状态将覆盖当前状态
     */
    public void getStateFromMemento(Memento memento) {
        state = memento.getState();
    }
}
