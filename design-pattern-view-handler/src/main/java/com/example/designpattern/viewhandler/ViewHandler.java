package com.example.designpattern.viewhandler;

import java.util.HashMap;
import java.util.Map;

/**
 * 【视图处理器模式】（View Handler，架构类）——视图处理器：统一管理所有视图的打开、切换、关闭，并维护"当前视图"状态
 * <p>
 * 意图：把"视图"（界面窗口/页面）的打开、切换、关闭等生命周期管理集中到一个处理器身上，
 *      视图自身只负责"展示内容"，管不管、何时管由处理器统一安排，避免视图逻辑散落各处。
 * 角色：视图处理器（View Handler）——模式的核心枢纽，视图生命周期的唯一调度者。
 * 类结构：持有"视图名 → 视图"注册表 views 与"当前视图"引用 current；
 *         提供 open()/switchTo()/refresh()/close() 四个管理动作；
 *         被演示客户端 ViewHandlerDemo 调用。
 * 设计思路：所有编排逻辑（注册、找视图、记当前、切后台、关当前）集中在本类，
 *         每个动作都先打操作日志再干活——操作轨迹一目了然；
 *         视图彼此不直接通信，切换时"旧视图退到后台、新视图打开"的次序由处理器统一安排。
 * 适用场景：多窗口/多页面应用的统一窗口管理。
 * Android 对照：Android 的 Activity 栈（任务栈）就是本类角色的工业实现——
 *         打开压栈、切换时旧页面 onPause 退到后台、关闭出栈，全部由系统统一调度；
 *         Swing 的 CardLayout（一摞卡片一次只显示一张）也遵循同样的集中切换思想。
 * 通俗理解：手机多任务窗口的"系统调度中心"——开哪个窗口、把谁切到前台、把谁收到底层、
 *         关哪个窗口，全都由它说了算；窗口自己只负责显示内容。
 */
public class ViewHandler {

    /** 视图注册表：视图名 → 视图实例（处理器按名管理所有视图） */
    private final Map<String, View> views = new HashMap<String, View>();

    /** 当前视图：处于前台的视图（同一时刻只有一个） */
    private View current;

    /**
     * 打开视图：注册到视图表 → 调用其 open() → 设为当前视图
     * 职责说明：打开是"注册 + 展示 + 记当前"三步一体的编排，视图自己只做了"展示"那一步
     * @param view 要打开的视图
     */
    public void open(View view) {
        System.out.println("  [处理器] 打开视图：" + view.getName());
        views.put(view.getName(), view);
        view.open();
        current = view;
    }

    /**
     * 切换视图：旧视图退到后台 → 新视图打开并设为当前
     * 职责说明：切换的次序（先旧后新）由处理器统一编排，旧视图"收到底层"的状态也记在处理器
     * @param viewName 目标视图名
     */
    public void switchTo(String viewName) {
        View target = views.get(viewName);
        if (target == null) {
            System.out.println("  [处理器] 切换失败：视图「" + viewName + "」未注册（请先 open）");
            return;
        }
        if (current == target) {
            System.out.println("  [处理器] 视图「" + viewName + "」已在前台，无需切换");
            return;
        }
        System.out.println("  [处理器] 切换视图：" + (current == null ? "无" : current.getName())
                + " → " + target.getName());
        // 第 1 步：旧视图退到后台（打印日志记录状态迁移，真实框架里这里是 onPause 之类回调）
        if (current != null) {
            System.out.println("      [" + current.getName() + "] 退到后台（不再接收交互）");
        }
        // 第 2 步：新视图打开并设为当前
        target.open();
        current = target;
    }

    /**
     * 刷新视图：按名找到视图并调用其 refresh()
     * @param viewName 要刷新的视图名
     */
    public void refresh(String viewName) {
        View target = views.get(viewName);
        if (target == null) {
            System.out.println("  [处理器] 刷新失败：视图「" + viewName + "」未注册");
            return;
        }
        System.out.println("  [处理器] 刷新视图：" + viewName);
        target.refresh();
    }

    /**
     * 关闭视图：调用其 close() → 从注册表移除 → 若关的是当前视图则前台置空
     * 职责说明：关闭是"释放 + 注销 + 清当前"三步编排，注销之后该视图再也不能被切换/刷新
     * @param viewName 要关闭的视图名
     */
    public void close(String viewName) {
        View target = views.get(viewName);
        if (target == null) {
            System.out.println("  [处理器] 关闭失败：视图「" + viewName + "」未注册");
            return;
        }
        System.out.println("  [处理器] 关闭视图：" + viewName);
        target.close();
        views.remove(viewName);
        if (current == target) {
            current = null;
            System.out.println("  [处理器] 当前视图已关闭，前台置空");
        }
    }

    /**
     * 获取当前前台视图名
     * @return 当前视图名；前台为空时返回 "无"
     */
    public String currentViewName() {
        return current == null ? "无" : current.getName();
    }
}
