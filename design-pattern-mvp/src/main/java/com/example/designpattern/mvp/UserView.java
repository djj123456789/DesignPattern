package com.example.designpattern.mvp;

/**
 * 【模型-视图-表现器模式】（MVP，架构类）——视图接口：被动视图的契约，只负责显示与上报输入
 * 意图：把"界面长什么样、怎么渲染"的契约固定下来，视图本身不做任何业务与流程判断。
 * 角色：视图（View，被动视图：完全听表现器指挥、自己没有任何主见的视图），MVP 三大角色之一。
 * 类结构：被控制台视图 ConsoleUserView 实现；被表现器 UserPresenter 注入并调用
 *         showUser/showNotFound 推送渲染数据、调用 getUserIdInput 取用户输入。
 * 设计思路：把视图抽象成接口，换来两大好处——其一，表现器只依赖接口，换界面
 *         （控制台换成 Swing/网页）只需换一个实现类；其二，单元测试可以用假视图
 *         （把接口实现成只记录调用的桩）直接测表现器，不必启动真实界面。
 * 适用场景：需要"界面可替换、表现器可测试"的应用；Android MVP 架构的 View 接口即此角色。
 * 通俗理解：本接口就是"服务员上岗守则"——规定了服务员必须会两件事：
 *         报菜（showUser 把菜端给客人看）和听单（getUserIdInput 记下客人点了什么）；
 *         至于穿什么工服（具体实现），守则不管。
 */
public interface UserView {

    /**
     * 注入表现器：把界面与表现器互相绑定（表现器构造时调用，视图保存引用以便上报事件）
     * @param presenter 负责协调本视图的表现器
     */
    void setPresenter(UserPresenter presenter);

    /**
     * 从界面取用户输入的 id（模拟用户查询请求；真实界面这里是读取输入框内容）
     * @return 用户输入的 id；没有更多输入时返回 -1
     */
    int getUserIdInput();

    /**
     * 展示用户信息：把表现器格式化好的数据渲染出来（视图不做任何计算，给什么显示什么）
     * @param name  用户姓名
     * @param age   用户年龄
     * @param level 会员等级（模型层算好的结果）
     */
    void showUser(String name, int age, String level);

    /**
     * 展示"用户不存在"提示（表现器处理异常分支后，通知视图显示对应文案）
     * @param id 没有查到的用户编号
     */
    void showNotFound(int id);
}
