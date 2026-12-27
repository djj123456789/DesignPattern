package com.example.designpattern.mvp;

/**
 * 【模型-视图-表现器模式】（MVP，架构类）——控制台视图：被动视图的落地实现，模拟"用户界面"
 * 意图：用控制台输出模拟真实界面——只负责显示表现器推来的数据、把用户操作上报给表现器。
 * 角色：具体视图（Concrete View），MVP 三大角色中视图角色的实现。
 * 类结构：实现 UserView 接口；持有表现器引用与一串预设的"用户输入 id"队列；
 *         被 MvpDemo 演示——simulateUserQuery 模拟用户点击查询按钮。
 * 设计思路：视图彻底"哑掉"（被动视图）：不查数据、不算业务、不判流程——
 *         用户点按钮时，视图只把事件交给表现器；表现器算好结果再推回来渲染。
 *         好处是视图层薄如纸，界面再花哨也不会把业务逻辑弄脏。
 * 适用场景：任何界面层的实现；Android MVP 架构中的 Activity/Fragment 即此角色。
 * 通俗理解：控制台视图就是那位服务员——客人点单（模拟输入）它记下来转告领班
 *         （表现器），领班配好菜（格式化数据）它端上桌（showUser 渲染）；
 *         服务员从头到尾不碰后厨（模型），也不替客人做主。
 */
public class ConsoleUserView implements UserView {

    /** 表现器引用：视图上报事件的唯一对象 */
    private UserPresenter presenter;

    /** 预设的用户输入 id 队列：模拟用户依次键入的查询编号 */
    private final int[] inputIds;

    /** 当前读到队列的第几个输入 */
    private int inputIndex;

    /**
     * 构造控制台视图：传入模拟的用户输入序列
     * @param inputIds 模拟用户依次输入的 id（如 {1, 2, 99} 表示先查 1、再查 2、最后查 99）
     */
    public ConsoleUserView(int[] inputIds) {
        this.inputIds = inputIds;
        this.inputIndex = 0;
    }

    /**
     * 注入表现器：视图保存引用，以便把用户操作上报给它
     * @param presenter 负责协调本视图的表现器
     */
    @Override
    public void setPresenter(UserPresenter presenter) {
        // 保存表现器引用：视图不碰模型，所有事件都只交给这一个对象
        this.presenter = presenter;
    }

    /**
     * 取用户输入：从预设队列弹出一个 id（模拟读取输入框内容）
     * @return 下一个模拟输入 id；输入用尽时返回 -1
     */
    @Override
    public int getUserIdInput() {
        if (inputIndex >= inputIds.length) {
            return -1;
        }
        return inputIds[inputIndex++];
    }

    /**
     * 渲染用户信息：表现器给什么就显示什么，视图自己不做任何计算
     * @param name  用户姓名
     * @param age   用户年龄
     * @param level 会员等级
     */
    @Override
    public void showUser(String name, int age, String level) {
        // 纯渲染：把表现器格式化好的数据原样输出——被动视图"给什么显示什么"
        System.out.println("  [界面渲染] 姓名：" + name + "，年龄：" + age + "，会员等级：" + level);
    }

    /**
     * 渲染"用户不存在"提示
     * @param id 没有查到的用户编号
     */
    @Override
    public void showNotFound(int id) {
        // 纯渲染：异常分支的文案也是表现器决定、视图只管显示
        System.out.println("  [界面渲染] 提示：id=" + id + " 的用户不存在，请重新输入");
    }

    /**
     * 模拟用户点击"查询"按钮：视图把事件交给表现器处理（MVP 的关键动作）
     * 为什么只转交：视图是"被动视图"，点击按钮后自己不查数据、不算业务，
     * 只喊一句"表现器，来活儿了"——流程怎么走完全是表现器的事。
     */
    public void simulateUserQuery() {
        if (presenter == null) {
            System.out.println("  [界面] 尚未绑定表现器，无法上报事件");
            return;
        }
        System.out.println("  [界面] 用户点击了'查询'按钮 → 事件上报给表现器");
        // 视图把事件交给表现器：这是 MVP 与"视图自己动手"的老写法的分水岭
        presenter.handleUserRequest();
    }
}
