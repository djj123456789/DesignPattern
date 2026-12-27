package com.example.designpattern.compositeview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）——导航视图：负责渲染导航栏、且可独立修改导航项的叶子子视图
 * <p>
 * 职责：渲染门户页面的导航栏（首页/产品中心/...），并支持独立替换导航项——
 * 演示"改导航只改一个子视图，页面其他部分纹丝不动"。
 * <p>
 * 角色：叶子子视图（Leaf View）——模式的叶子角色之一。
 * <p>
 * 类结构：持有导航项列表 items；实现 PageComponent 接口，render 把导航项用竖线连接成一行；
 * 提供 setItems 替换全部导航项（只影响本视图）。
 * <p>
 * 设计思路：导航项做成可变数据，证明"子视图可独立修改"——页面拼装逻辑（CompositePage）与
 * 其他子视图都不依赖导航的内部结构，改导航零牵连。
 * <p>
 * 适用场景：对照 JSP 里的 nav.jsp（改导航只改这一个文件）、前端项目里的 Navbar 组件。
 * <p>
 * 通俗理解：报纸的"栏目导航条"——新增一个栏目，只找导航条排版员改一行，
 * 报头、正文、页脚各版块照旧印刷。
 */
public class NavigationView implements PageComponent {

    /** 导航项列表：可独立修改（改导航只改这一个子视图） */
    private final List<String> items;

    /**
     * 构造导航视图：使用默认导航项
     */
    public NavigationView() {
        this.items = new ArrayList<String>(Arrays.asList("首页", "产品中心", "关于我们", "联系我们"));
    }

    /**
     * 替换全部导航项：演示"改导航只改一个子视图"——其他子视图与页面拼装逻辑都不用动
     * @param items 新的导航项列表
     */
    public void setItems(List<String> items) {
        this.items.clear();
        this.items.addAll(items);
    }

    /**
     * 渲染导航片段：把导航项用竖线连接成一行
     * @return 导航栏文字片段
     */
    @Override
    public String render() {
        StringBuilder builder = new StringBuilder("导航栏：");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(" | ");
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }
}
