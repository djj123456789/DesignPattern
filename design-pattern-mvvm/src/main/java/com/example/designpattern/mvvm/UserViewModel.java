package com.example.designpattern.mvvm;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * 【模型-视图-视图模型模式】（MVVM，架构类）——视图模型：包装模型数据副本，属性一变就发通知
 * 意图：在模型与视图之间架起"数据绑定"（改数据自动改界面）的桥梁——视图只盯着视图模型，
 *      视图模型属性变化时通过属性变更事件自动通知视图刷新。
 * 角色：视图模型（ViewModel，模型的"界面专用替身"），MVVM 三大角色之一。
 * 类结构：包装 UserModel 的姓名副本；组合持有 JDK 自带的
 *         PropertyChangeSupport（属性变更通知工具：负责登记监听者并群发变更事件）；
 *         被 UserView 注册监听、被 MvvmDemo 调用 setName 触发通知。
 * 设计思路：模型"哑"（改数据不通知），视图也"哑"（不主动刷新）——
 *         中间的视图模型负责"会喊"：setName 时用 PropertyChangeSupport.firePropertyChange
 *         把变更事件广播给所有监听者（视图），视图收到事件自动重新渲染，
 *         这就是双向绑定（数据→界面、界面→数据两个方向自动同步）的基础。
 * 适用场景：任何需要数据绑定的界面；真实框架对照 Android DataBinding、
 *         前端 Vue（v-model）/React（state）、JavaFX 的 Property 机制。
 * 通俗理解：视图模型就是档案室的"电子公示屏"——屏上显示的是档案的副本（不直接翻原件），
 *         有人更新屏上内容（setName）时，公示屏自动发通知（firePropertyChange），
 *         大厅里盯着屏看的群众（视图）收到通知立刻看到新内容，谁也不用挨个去喊。
 */
public class UserViewModel {

    /** 姓名：模型的界面专用副本（界面读写都经过它） */
    private String name;

    /** 属性变更通知工具（JDK 自带）：负责登记监听者、群发"某属性变了"的事件 */
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    /**
     * 构造视图模型：从模型拷贝一份姓名副本
     * @param name 初始姓名（通常从模型拷贝而来）
     */
    public UserViewModel(String name) {
        this.name = name;
    }

    /**
     * 读取姓名（视图渲染时从这里取数据）
     * @return 当前姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 修改姓名：值真的变了就发属性变更事件，通知所有监听者（视图）自动刷新
     * @param newName 新姓名
     */
    public void setName(String newName) {
        String oldName = this.name;
        // 值没变化就不发通知：避免无意义的刷新（数据绑定的一个小优化）
        if (oldName.equals(newName)) {
            return;
        }
        this.name = newName;
        // firePropertyChange（属性变更广播）：把"属性名、旧值、新值"打包成事件发给所有监听者；
        // 视图收到事件后自动重新渲染——这就是"改数据 = 改界面"的关键一跳
        support.firePropertyChange("name", oldName, newName);
    }

    /**
     * 注册监听者（视图启动时调用，把自己登记为"收到变更通知的对象"）
     * @param listener 属性变更监听者（本例是视图）
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * 把视图模型里的数据写回模型（双向绑定的"界面→数据"方向：用户输入最终要落到模型）
     * @param model 要同步到的模型对象
     */
    public void applyToModel(UserModel model) {
        model.changeName(this.name);
    }

    /**
     * 从模型拉取最新数据刷新视图模型（数据不一致时的手动回拉，同样会触发界面刷新）
     * @param model 数据来源的模型对象
     */
    public void syncFromModel(UserModel model) {
        // 复用 setName：拉取新值也走"发通知"这条路，视图因此自动刷新
        setName(model.getName());
    }
}
