package com.example.designpattern.viewhandler;

/**
 * 【视图处理器模式】（View Handler，架构类）——演示客户端：处理器统一管理视图的打开、切换、刷新、关闭，
 * 并对比"集中管理"与"各自为政"两种组织方式
 * <p>
 * 意图：把"视图"（界面窗口/页面）的打开、切换、关闭等生命周期管理集中到一个处理器身上，
 *      视图自身只负责"展示内容"，管不管、何时管由处理器统一安排，避免视图逻辑散落各处。
 * 角色：客户端（Client）——模拟"系统调度中心"的外部调用方。
 * 类结构：装配视图处理器 ViewHandler 与两个具体视图 UserView/OrderView；
 *         通过处理器依次执行打开 → 切换 → 刷新 → 关闭的完整生命周期流程。
 * 设计思路：两个变体对比——变体一（集中管理）：一切生命周期动作都走处理器，
 *         打开/切换/关闭的次序与状态（当前视图是谁）有唯一权威；
 *         变体二（各自为政反例）：视图被散装直接调用，没有注册表、没有当前视图状态，
 *         "切换"退化成"谁被调用谁显示"，与变体一形成鲜明对比。
 * 适用场景：多窗口/多页面应用的窗口管理教学演示。
 * 通俗理解：手机多任务窗口——系统（处理器）统一管理所有窗口的打开、切换、关闭；
 *         反例就像没有系统调度、每个窗口自己乱开乱关的手机。
 * 运行方式：java com.example.designpattern.viewhandler.ViewHandlerDemo
 */
public class ViewHandlerDemo {

    /**
     * 程序入口：演示视图处理器模式——打开/切换/刷新/关闭全走处理器，并对比各自为政的反例
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 视图处理器模式（View Handler）演示 ==========");

        // 1. 装配：视图处理器 + 两个具体视图
        //    演示特征：视图不认识处理器，处理器按名管理视图——依赖单向、职责清晰
        ViewHandler handler = new ViewHandler();
        System.out.println("1. 处理器与两个具体视图就绪（视图不认识处理器）\n");

        // 2. 变体一：集中管理——打开用户视图
        //    演示特征：打开 = 注册 + 展示 + 记当前，三步编排全在处理器里
        System.out.println("--- 变体一：集中管理（打开 → 切换 → 刷新 → 关闭）---");
        handler.open(new UserView());
        System.out.println("    当前前台视图：" + handler.currentViewName());
        System.out.println();

        // 3. 切换到订单视图：旧视图退到后台、新视图打开并置为当前
        //    演示特征：切换次序由处理器统一编排，"谁在前台"只有处理器一个权威记录
        handler.open(new OrderView());
        handler.switchTo("用户视图");
        handler.switchTo("订单视图");
        System.out.println("    当前前台视图：" + handler.currentViewName());
        System.out.println();

        // 4. 刷新当前视图：统一刷新入口，视图自己不会"想刷就刷"
        //    演示特征：刷新也经过处理器，操作轨迹集中可查
        handler.refresh("订单视图");
        System.out.println();

        // 5. 关闭订单视图：释放 + 注销 + 清当前，处理器一站式完成
        //    演示特征：关闭后注册表里不再有它，再切换/刷新会得到统一提示
        handler.close("订单视图");
        System.out.println("    当前前台视图：" + handler.currentViewName());
        System.out.println();

        // 6. 变体二（反例）：各自为政——视图被散装直接调用，没有注册表、没有"当前视图"
        //    演示特征：切换逻辑无处安放，只能谁被调用谁显示；
        //    多个视图同时"前台"、状态无人维护——这就是视图逻辑散落各处的样子
        System.out.println("--- 变体二（反例）：各自为政——散装调用，无注册表、无当前视图状态 ---");
        UserView userView = new UserView();
        OrderView orderView = new OrderView();
        userView.open();
        orderView.open();
        System.out.println("    （两个视图都" + "直接打开" + "，没有处理器记录谁在前台、谁该退后台）");
        userView.refresh();
        orderView.close();

        System.out.println("==================================================");
        System.out.println("要点：视图的打开/切换/关闭集中管理，避免散落各处的视图逻辑");
    }
}
