package com.example.designpattern.mvp;

/**
 * 【模型-视图-表现器模式】（MVP，架构类）——演示客户端：视图上报事件，表现器协调模型与视图
 * 类结构：MvpDemo 扮演客户端（Client）角色，组装模型 UserModel、控制台视图
 *         ConsoleUserView 与表现器 UserPresenter，并模拟多次用户点击。
 * 设计思路：验收 MVP 的两个核心特性——(1) 视图不碰模型、模型不碰视图，表现器是唯一桥梁；
 *         (2) 与"没有表现器"的传统直连写法对比，突出流程收敛的价值。
 * 适用场景：教学演示，直观对比"直连写法"与"MVP 写法"在维护性上的差异。
 * 运行方式：java com.example.designpattern.mvp.MvpDemo
 * 通俗理解：演示就是餐厅的几次点单——服务员（视图）按下点单铃，领班（表现器）
 *         跑前跑后张罗（取输入→取菜→上桌），客人全程只跟服务员说话；
 *         对比之下，"没有领班"的老餐厅里客人得自己冲进后厨端菜（直连写法），乱成一团。
 */
public class MvpDemo {

    /**
     * 程序入口：演示 MVP 的完整流程、异常分支与"直连写法"反例对比
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 模型-视图-表现器模式（MVP）演示 ==========");

        // 1. 组装三件套：模型、视图（模拟输入 1、2、99 三次查询）、表现器
        //    演示特征：表现器构造时把自身注入视图——视图与表现器互相绑定，
        //    模型则完全不知道前两位的存在（三者只通过表现器发生联系）
        UserModel model = new UserModel();
        ConsoleUserView view = new ConsoleUserView(new int[]{1, 2, 99});
        UserPresenter presenter = new UserPresenter(model, view);
        System.out.println("已组装：模型（数据+业务）、控制台视图（被动渲染）、表现器（唯一桥梁）\n");

        // 2. 第一次"点击查询"：视图把事件交给表现器 → 表现器协调模型与视图
        //    演示特征：完整 MVP 流程——视图只上报事件，表现器依次完成
        //    "取输入 → 调模型 → 算业务 → 推视图"，视图和模型全程互不接触
        System.out.println("--- 第 2 步：模拟用户查询 id=1（青年用户） ---");
        view.simulateUserQuery();
        System.out.println();

        // 3. 第二次"点击查询"：同一套流程处理不同输入，无需任何新代码
        //    演示特征：表现器流程固定，输入不同结果自然不同——中年用户算出黄金等级，
        //    说明业务规则（等级）在模型层，表现器只是"调用"而不是"实现"
        System.out.println("--- 第 3 步：模拟用户查询 id=2（中年用户，等级不同） ---");
        view.simulateUserQuery();
        System.out.println();

        // 4. 第三次"点击查询"：查不存在的 id=99，演示异常分支
        //    演示特征："怎么提示"由表现器决定（调用 showNotFound），"显示什么"由视图执行——
        //    分支逻辑不散落在界面代码里，这是可测试性的来源
        System.out.println("--- 第 4 步：模拟用户查询 id=99（不存在，异常分支） ---");
        view.simulateUserQuery();
        System.out.println();

        // 5. 变体对比：没有表现器的传统直连写法（反例，仅演示痛点）
        //    演示特征：取数、算业务、格式化、输出四个动作全挤在调用方一处——
        //    每增加一个界面都要复制一遍这套流程，业务规则改了要到处同步修改；
        //    MVP 把这套流程收敛到表现器一个方法里，界面只管"上报事件、接收渲染"
        System.out.println("--- 第 5 步：变体对比——没有表现器的直连写法（反例） ---");
        User directUser = model.findUserById(3);
        if (directUser != null) {
            System.out.println("  [直连写法] 姓名：" + directUser.getName() + "，年龄：" + directUser.getAge()
                    + "，等级：" + model.levelOf(directUser.getAge()) + "（取数+业务+格式化全挤在客户端，界面一多就重复）");
        }
        System.out.println();

        // 6. 与 MVC 对比（仅注释讲解）：
        //    MVC 的控制器主要管"流程"（请求→改模型→选视图刷新）；MVP 的表现器还管"视图逻辑"
        //    （从视图取什么输入、结果格式化成什么样再推给视图）；
        //    MVP 的视图比 MVC 更"哑"（被动视图），表现器面向接口编程，配合假视图可单元测试。
        //    Android 开发里 Activity 容易变成"上帝对象"（什么都干的类），MVP 正是用来治这个病的。
        System.out.println("--- 第 6 步：对比 MVC —— 控制器管流程，表现器管视图逻辑；Android MVP 即此架构 ---");

        System.out.println("==================================================");
    }
}
