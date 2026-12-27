package com.example.designpattern.memento;

import java.util.ArrayList;
import java.util.List;

/**
 * 【备忘录模式】（Memento，行为型）——管理者：存档管理器
 * 意图：在不破坏封装性的前提下，捕获一个对象的内部状态，并在该对象之外保存这个状态，
 *       以便之后可将对象恢复到原先保存的状态。
 * 角色：管理者（CareTaker）
 * 类结构：内部用 List 按存入顺序保管多个 Memento；接收发起人（Originator）创建的
 *         存档，并应发起人的请求按槽位序号交还存档，自身从不调用 Memento 的业务
 *         方法（仅存储与取出）。
 * 设计思路：把"状态的保管"与"状态的创建/恢复"分离——发起人专注业务，管理者专注
 *         存储；管理多个槽位即天然支持多级存档/多次撤销，而状态细节依旧封装在
 *         备忘录内部，管理者充当"只进不看的保险箱"。
 * 适用场景：需要统一保管多个历史状态快照的场景（多存档槽位、撤销栈、限时快照
 *         轮换等）。
 * 说明：只负责按顺序保管存档，不查看也不修改存档内容；
 *       状态由 Originator 私有、Memento 只读，管理者仅充当"保险箱"。
 * <p>
 * 通俗理解：存档栏（保险箱）——你只管把存档一张张塞进来、按编号取出去，
 *         柜子从来不打开看里面的内容；
 *         多存几张就能"回到第 1 关"或"回到第 2 关"，想回哪张取哪张。
 */
public class CareTaker {

    /** 存档槽位：按存入顺序保管多个备忘录 */
    private List<Memento> mementoList = new ArrayList<Memento>();

    /**
     * 存入一个新存档。
     *
     * @param memento 发起人创建的备忘录，按顺序追加到存档槽位
     */
    public void add(Memento memento) {
        mementoList.add(memento);
    }

    /**
     * 按槽位序号读取存档。
     *
     * @param index 存档槽位序号（从 0 开始）
     * @return 该槽位的备忘录对象
     */
    public Memento get(int index) {
        return mementoList.get(index);
    }
}
