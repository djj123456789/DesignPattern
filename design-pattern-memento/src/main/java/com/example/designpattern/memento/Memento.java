package com.example.designpattern.memento;

/**
 * 【备忘录模式】（Memento，行为型）——备忘录：游戏关卡存档
 * 意图：在不破坏封装性的前提下，捕获一个对象的内部状态，并在该对象之外保存这个状态，
 *       以便之后可将对象恢复到原先保存的状态。
 * 角色：备忘录（Memento）
 * 类结构：由发起人（Originator.saveStateToMemento()）创建、由管理者（CareTaker）
 *         保管、最终交回发起人（Originator.getStateFromMemento()）用于恢复；
 *         管理者不访问内部字段，只以 Memento 引用原样存放。
 * 设计思路：把"状态的快照"封装成独立对象，配合只读设计（有 getter 无 setter、
 *         构造后不再提供任何修改入口）保证外部无法篡改存档；状态细节对外隐藏，
 *         只有发起人知道如何从快照恢复自己，从而在不破坏封装性的前提下实现外部存档。
 * 适用场景：需要保存/恢复对象状态且状态细节不宜对外暴露的场景（游戏存档、
 *         编辑器撤销重做、事务回滚快照）。
 * 说明：存档只暴露 getState() 读取状态，不暴露任何 setter，
 *       存档内容一旦生成就不可篡改（发起人可写、管理者只读）。
 * <p>
 * 通俗理解：拍立得照片——按下快门那一刻的画面被完整定格（状态快照），
 *         照片洗出来后只能看、不能改（没有 setter，即没有修改入口）；
 *         想回到那个瞬间，拿出照片照着还原即可。
 */
public class Memento {

    /** 存档内容：关卡描述，例如"第 1 关：新手村" */
    private String state;

    /**
     * 构造时写入状态，之后只读。
     *
     * @param state 要存档的状态快照（关卡描述）
     */
    public Memento(String state) {
        this.state = state;
    }

    /**
     * 读取存档内容。
     *
     * @return 存档的状态快照
     */
    public String getState() {
        return state;
    }
}
