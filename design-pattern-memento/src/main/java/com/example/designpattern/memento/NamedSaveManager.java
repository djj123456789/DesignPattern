package com.example.designpattern.memento;

import java.util.HashMap;
import java.util.Map;

/**
 * 【备忘录模式】（Memento，行为型）——管理者变体：命名存档管理器
 * 意图：在不破坏封装性的前提下，捕获一个对象的内部状态，并在该对象之外保存这个状态，
 *       以便之后可将对象恢复到原先保存的状态。
 * 角色：管理者（CareTaker）的一种变体实现——同样是"只存不看的保险箱"，只是把
 *        存取索引从槽位序号换成存档名。
 * 类结构：内部用 Map（存档名 → Memento）保管多个备忘录；接收发起人（Originator）
 *         创建的存档并登记存档名，应发起人的请求按存档名交还存档，自身从不调用
 *         Memento 的业务方法（仅存储与取出），也不关心状态内容。
 * 设计思路：本类是"后加入"的管理者变体，专门演示"保管策略可以独立演化"——按
 *         槽位顺序存取（CareTaker）还是按存档名存取（本类），纯粹是管理者的内部
 *         选择；发起人 Originator 与备忘录 Memento 对这两种保管方式无感知，一行
 *         代码都不用改。按名存取让"撤销到任意历史点"更直观：想回哪个存档点，
 *         直接点名取档，不用掰着手指数槽位。
 * 适用场景：存档点需要以业务名称标识（如"新手村""迷雾森林""BOSS 战前"）、需要
 *         覆盖同名存档、或存档槽位语义化管理的场景；与 CareTaker 互为参照，说明
 *         管理者角色可以按需提供多种保管策略。
 * 通俗理解：本类就是给存档照片贴标签的相册——每张照片（Memento）拍好后写个
 *         名字再放进相册，想回哪个瞬间直接喊名字抽出来，不用翻第几张；
 *         相册仍然从不偷看照片内容，也不认识拍照的人，换个拍照的人照样能用。
 */
public class NamedSaveManager {

    /** 命名存档簿：存档名 → 备忘录快照 */
    private Map<String, Memento> saveMap = new HashMap<String, Memento>();

    /**
     * 以存档名登记一个新存档（同名存档会被新快照覆盖）。
     *
     * @param saveName 存档名（业务命名，如"新手村存档"）
     * @param memento  发起人创建的备忘录
     */
    public void save(String saveName, Memento memento) {
        // 与 CareTaker.add 同样的职责边界：只保管、不窥探、不改动
        saveMap.put(saveName, memento);
    }

    /**
     * 按存档名读取存档。
     *
     * @param saveName 存档名
     * @return 该名称对应的备忘录对象；未存过该名称时返回 null
     */
    public Memento load(String saveName) {
        // 按名取档：想回到哪个历史点，点名即可，不依赖存入顺序
        return saveMap.get(saveName);
    }

    /**
     * 判断指定存档名是否已存在存档。
     *
     * @param saveName 存档名
     * @return 存在该名称的存档返回 true，否则返回 false
     */
    public boolean contains(String saveName) {
        return saveMap.containsKey(saveName);
    }
}
