package com.example.designpattern.mvvm;

/**
 * 【模型-视图-视图模型模式】（MVVM，架构类）——演示客户端：改视图模型属性，视图自动刷新
 * 类结构：MvvmDemo 扮演客户端（Client）角色，组装模型 UserModel、视图模型
 *         UserViewModel 与视图 UserView，并演示绑定后的自动刷新链路。
 * 设计思路：验收 MVVM 的三个核心特性——(1) 改视图模型属性 = 视图自动刷新（数据绑定）；
 *         (2) 绕过视图模型直接改模型，界面不会更新（绑定的边界）；
 *         (3) 用户输入经视图模型自动回流界面，并可写回模型（双向绑定）。
 * 适用场景：教学演示，直观对比"手动刷新"与"事件驱动的自动刷新"两种界面更新方式。
 * 运行方式：java com.example.designpattern.mvvm.MvvmDemo
 * 通俗理解：演示就是档案室大厅的一次改名公示——窗口人员更新公示屏（VM.setName），
 *         群众自动看到新名字（视图自动刷新）；有人偷偷改了柜子里的原始档案（直接改模型），
 *         屏上毫无动静；群众在窗口提意见（输入），窗口更新屏并归档（写回模型）。
 */
public class MvvmDemo {

    /**
     * 程序入口：演示数据绑定自动刷新、绑定边界与双向绑定闭环
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 模型-视图-视图模型模式（MVVM）演示 ==========");

        // 1. 组装三件套：模型（哑数据）、视图模型（会广播）、视图（等通知）
        //    演示特征：视图构造时注册到视图模型——"接线"完成后，之后的所有刷新
        //    都不需要任何人手动指挥，全靠属性变更事件自动驱动
        UserModel model = new UserModel("张三");
        UserViewModel viewModel = new UserViewModel(model.getName());
        UserView view = new UserView(viewModel);
        System.out.println("--- 第 1 步：组装并初始渲染（视图注册监听视图模型） ---");
        view.render(); // 首次显示需要手动调一次（真实框架里首屏渲染也由框架完成）
        System.out.println();

        // 2. 修改视图模型属性：视图自动刷新（变体一：事件驱动的自动刷新）
        //    演示特征：全程只调了 viewModel.setName，没有人调 view.render()——
        //    视图是收到 firePropertyChange 通知后自己刷新的，这就是数据绑定
        System.out.println("--- 第 2 步：修改视图模型属性 → 视图自动刷新（数据绑定） ---");
        viewModel.setName("张小三");
        System.out.println();

        // 3. 变体二对比：直接修改模型，绕过视图模型
        //    演示特征：模型不广播、视图只盯视图模型——直接改模型界面毫无反应，
        //    说明 MVVM 里"改数据=改界面"只在走视图模型时成立；想恢复一致，
        //    需要手动把模型数据拉回视图模型（syncFromModel 复用 setName 自动触发刷新）
        System.out.println("--- 第 3 步：变体对比——绕过视图模型直接改模型，界面无反应 ---");
        model.changeName("张三丰");
        System.out.println("  直接改模型后：模型姓名=" + model.getName() + "，但视图毫无反应（模型不广播）");
        System.out.println("  手动拉回数据：viewModel.syncFromModel(model) →");
        viewModel.syncFromModel(model);
        System.out.println();

        // 4. 模拟用户输入：输入写进视图模型，界面自动回流（双向绑定的"界面→数据"方向）
        //    演示特征：视图把输入写进 VM（submitInput），VM 广播属性变更，
        //    视图收到通知自动刷新——输入、数据、界面三个环节自动联动
        System.out.println("--- 第 4 步：模拟用户输入 → 写入视图模型 → 界面自动回流 ---");
        view.submitInput("张老师");
        System.out.println();

        // 5. 把视图模型数据写回模型（双向绑定的另一半：界面变化最终落到业务数据）
        //    演示特征：界面只操作视图模型，视图模型再负责把数据同步给模型——
        //    模型全程保持"纯净"，不知道界面发生过什么
        System.out.println("--- 第 5 步：视图模型数据写回模型（双向绑定闭环） ---");
        viewModel.applyToModel(model);
        System.out.println("  写回后模型姓名=" + model.getName() + "，模型问候语：" + model.createGreeting());
        System.out.println();

        // 6. 真实框架对照（仅注释讲解）：
        //    Android DataBinding：布局里直接写 @{viewModel.name}，属性变更自动刷控件；
        //    前端 Vue 的 v-model / React 的受控组件：输入框与数据双向绑定；
        //    JavaFX 的 SimpleStringProperty 与这里的 PropertyChangeSupport 是同一思路。
        System.out.println("--- 第 6 步：框架对照 —— Android DataBinding / Vue / React 都是同一套'数据绑定'思想 ---");

        System.out.println("==================================================");
    }
}
