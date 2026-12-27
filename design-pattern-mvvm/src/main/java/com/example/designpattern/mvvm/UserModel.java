package com.example.designpattern.mvvm;

/**
 * 【模型-视图-视图模型模式】（MVVM，架构类）——模型：纯数据与业务逻辑，不知道任何界面的存在
 * 意图：作为数据与业务逻辑的家，与视图、视图模型完全解耦。
 * 角色：模型（Model），MVVM 三大角色之一。
 * 类结构：持有姓名字段与业务方法；被视图模型 UserViewModel 包装（副本）后间接进入界面；
 *         被 MvvmDemo 直接修改以演示"绕过视图模型的修改不会被界面感知"。
 * 设计思路：模型越"纯"越好——不依赖 java.beans 事件、不依赖任何界面，
 *         只有字段与业务方法（改名、问候语）；界面关心的"变化通知"职责全部上移到视图模型层。
 * 适用场景：任何需要数据与界面解耦的应用；前端 Vue/React 的 store、Android 的数据层即此角色。
 * 通俗理解：模型就是保险柜里的原始档案——档案上只写事实（姓名）和办事规则（改名手续）；
 *         档案怎么展示给群众、改完怎么广播通知，那是档案室窗口（视图模型）的事。
 */
public class UserModel {

    /** 用户姓名 */
    private String name;

    /**
     * 构造模型：初始化姓名
     * @param name 初始姓名
     */
    public UserModel(String name) {
        this.name = name;
    }

    /**
     * 读取姓名
     * @return 当前姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 业务方法：改名（模型层的业务入口）
     * 注意：本方法只改数据、不发任何通知——界面要感知变化，必须走视图模型（见 MvvmDemo 第 3 步）
     * @param newName 新姓名
     */
    public void changeName(String newName) {
        // 纯业务：改数据而已，不广播、不通知——"发通知"不是模型的职责
        this.name = newName;
    }

    /**
     * 业务方法：生成问候语（模型层业务逻辑示例）
     * @return 问候语
     */
    public String createGreeting() {
        return "您好，" + name + "！";
    }
}
