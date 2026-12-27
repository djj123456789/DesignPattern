package com.example.designpattern.viewhandler;

/**
 * 【视图处理器模式】（View Handler，架构类）——用户视图：具体视图，展示用户列表内容，只实现生命周期动作、不关心何时被调度
 * <p>
 * 意图：把"视图"（界面窗口/页面）的打开、切换、关闭等生命周期管理集中到一个处理器身上，
 *      视图自身只负责"展示内容"，管不管、何时管由处理器统一安排，避免视图逻辑散落各处。
 * 角色：具体视图（Concrete View）——用户页面的具体实现。
 * 类结构：实现抽象视图 View 接口；被视图处理器 ViewHandler 注册并统一调用
 *         open()/refresh()/close()；自身不认识处理器（单向依赖：处理器认识视图，视图不认识处理器）。
 * 设计思路：视图内只有"打开时打印用户列表、刷新时重新拉数据、关闭时清空"这类展示细节，
 *         完全不含"切换到哪个视图、当前视图是谁"的编排逻辑——这正是"逻辑不散落"的关键。
 * 适用场景：多窗口/多页面应用中的某一类页面。
 * Android 对照：Android 应用里的"用户列表 Activity"就是本类角色的工业实现——
 *         页面只实现 onCreate 等生命周期回调，进出栈由系统管理。
 * 通俗理解：手机多任务里的"用户页面窗口"——打开就显示用户列表，系统让刷新就刷新，
 *         让关闭就关闭；它不知道也不管自己是不是最前台那个。
 */
public class UserView implements View {

    /**
     * 获取视图名
     * @return 视图名 "用户视图"
     */
    @Override
    public String getName() {
        return "用户视图";
    }

    /**
     * 打开视图：展示用户列表内容
     */
    @Override
    public void open() {
        System.out.println("      [用户视图] 已打开：展示用户列表（张三 / 李四 / 王五）");
    }

    /**
     * 刷新视图：重新加载用户列表（模拟从服务端拉取最新数据）
     */
    @Override
    public void refresh() {
        System.out.println("      [用户视图] 已刷新：重新拉取用户列表（最新 4 人）");
    }

    /**
     * 关闭视图：清空页面内容并释放资源
     */
    @Override
    public void close() {
        System.out.println("      [用户视图] 已关闭：页面内容清空，资源释放");
    }
}
