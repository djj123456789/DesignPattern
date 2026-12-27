package com.example.designpattern.mvvm;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * 【模型-视图-视图模型模式】（MVVM，架构类）——视图：只负责渲染，收到视图模型的通知后自动刷新
 * 意图：展示数据；不做任何业务与流程判断，唯一"主动"的动作是把用户输入写进视图模型。
 * 角色：视图（View），MVVM 三大角色之一。
 * 类结构：实现 JDK 的 PropertyChangeListener（属性变更监听者）接口，
 *         构造时注册到 UserViewModel 上；被 MvvmDemo 演示——
 *         VM.setName 后视图无需任何手动调用就自动刷新。
 * 设计思路：视图订阅视图模型的事件（订阅：主动登记"有事叫我"），
 *         之后彻底变"懒"——不轮询、不手动刷新，全靠事件推着走；
 *         这就是数据绑定与"MVC 里控制器手动通知视图刷新"的本质区别。
 * 适用场景：任何界面层；真实框架对照 Android DataBinding 生成的绑定类、
 *         Vue 的模板响应式渲染、React 的 setState 重渲染。
 * 通俗理解：视图就是大厅里盯着公示屏的群众——登记过"屏变了喊我"（注册监听），
 *         之后就干自己的事；屏一更新（firePropertyChange），他抬头就看到新内容，
 *         完全不需要谁专门跑过来拍他肩膀（手动刷新）。
 */
public class UserView implements PropertyChangeListener {

    /** 视图模型：视图显示的数据来源与事件来源 */
    private final UserViewModel viewModel;

    /**
     * 构造视图：绑定视图模型并注册监听（视图从此进入"等着被通知"的状态）
     * @param viewModel 要绑定的视图模型
     */
    public UserView(UserViewModel viewModel) {
        this.viewModel = viewModel;
        // 注册监听：视图把自己登记成视图模型的监听者——数据绑定的"接线"动作
        viewModel.addPropertyChangeListener(this);
    }

    /**
     * 渲染：把视图模型的当前数据显示出来（初始显示与事件触发的自动刷新共用本方法）
     */
    public void render() {
        // 纯渲染：从视图模型取数据，视图不做任何计算
        System.out.println("  [视图渲染] 当前显示姓名：" + viewModel.getName());
    }

    /**
     * 属性变更回调：视图模型发来通知时由框架（PropertyChangeSupport）自动调用
     * @param evt 属性变更事件（携带属性名、旧值、新值）
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // 收到通知 → 自动刷新显示：视图没有被人手动调用，是事件"推"着它刷新——
        // 这就是数据绑定的核心："改数据"自动等于"改界面"
        System.out.println("  [视图收到通知] 属性 '" + evt.getPropertyName()
                + "' 已从 '" + evt.getOldValue() + "' 变为 '" + evt.getNewValue() + "' → 自动刷新显示");
        render();
    }

    /**
     * 模拟用户输入：把输入写进视图模型（双向绑定的"界面→数据"方向）
     * @param newName 用户输入的新姓名
     */
    public void submitInput(String newName) {
        // 用户输入不直接碰模型，先写进视图模型；视图模型改完属性自会发通知，
        // 视图也会跟着自动刷新——输入→数据→界面的链路全程自动
        System.out.println("  [界面输入] 用户输入新姓名：" + newName + " → 写入视图模型");
        viewModel.setName(newName);
    }
}
