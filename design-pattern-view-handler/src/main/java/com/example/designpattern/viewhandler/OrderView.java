package com.example.designpattern.viewhandler;

/**
 * 【视图处理器模式】（View Handler，架构类）——订单视图：具体视图，展示订单列表内容，与用户视图并列的另一类页面
 * <p>
 * 意图：把"视图"（界面窗口/页面）的打开、切换、关闭等生命周期管理集中到一个处理器身上，
 *      视图自身只负责"展示内容"，管不管、何时管由处理器统一安排，避免视图逻辑散落各处。
 * 角色：具体视图（Concrete View）——订单页面的具体实现。
 * 类结构：实现抽象视图 View 接口；与用户视图 UserView 并列，被同一个视图处理器
 *         ViewHandler 注册并统一管理，证明"新加一类视图"只需新增一个实现类。
 * 设计思路：与 UserView 完全对称——同样的契约、同样的"不感知处理器"；
 *         任何数量的视图都遵循同一套生命周期，处理器可以一视同仁地管理它们
 *         （这就是开闭原则：对扩展开放、对修改关闭）。
 * 适用场景：多窗口/多页面应用中的某一类页面。
 * Android 对照：Android 应用里的"订单列表 Activity"就是本类角色的工业实现——
 *         与用户列表页面并行存在，进出栈同样由系统统一调度。
 * 通俗理解：手机多任务里的"订单页面窗口"——打开就显示订单列表，
 *         和用户窗口是同一套规矩管出来的不同窗口。
 */
public class OrderView implements View {

    /**
     * 获取视图名
     * @return 视图名 "订单视图"
     */
    @Override
    public String getName() {
        return "订单视图";
    }

    /**
     * 打开视图：展示订单列表内容
     */
    @Override
    public void open() {
        System.out.println("      [订单视图] 已打开：展示订单列表（1001 / 1002 / 1003）");
    }

    /**
     * 刷新视图：重新加载订单列表（模拟从服务端拉取最新数据）
     */
    @Override
    public void refresh() {
        System.out.println("      [订单视图] 已刷新：重新拉取订单列表（最新 5 笔）");
    }

    /**
     * 关闭视图：清空页面内容并释放资源
     */
    @Override
    public void close() {
        System.out.println("      [订单视图] 已关闭：页面内容清空，资源释放");
    }
}
