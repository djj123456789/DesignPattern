package com.example.designpattern.compositeview;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）模式演示：
 * 四个子视图各自独立渲染，复合视图把它们聚合拼成整页；
 * 改导航只改一个子视图；再用"嵌套复合视图"变体演示树形拼装，并与组合模式对比分工。
 * <p>
 * 职责：作为程序入口，演示复合视图"子视图独立可复用、聚合拼装成整页"的完整机制。
 * <p>
 * 角色：客户端（Client）——扮演页面组装者（相当于前端/后端负责拼页面的开发者）。
 * <p>
 * 类结构：本类先让四个叶子子视图各自渲染，再用 CompositePage 拼整页；
 * 修改导航项后重渲染验证"只动一个子视图"；最后用嵌套复合视图（页头区）演示树形拼装变体。
 * <p>
 * 设计思路：演示按"独立渲染 → 聚合拼装 → 局部修改 → 嵌套变体 → 与组合模式对比"五步走，
 * 核心结论：页面 = 可复用小视图按树形结构拼装而成，改哪块只动哪块。
 * <p>
 * 适用场景：理解 JSP include、Apache Tiles、前端组件化（页面组件树）的入门演示。
 * <p>
 * 通俗理解：先让四个版块编辑各交各的样张（独立渲染），总版面（复合视图）按顺序摆进版面框
 * 拼出整份报纸；导航栏要加个栏目，只找导航条编辑改（局部修改）；
 * 想更精细，还可以先拼一个"页头小版面"再整体塞进总版面（嵌套）。
 * <p>
 * 运行方式：java com.example.designpattern.compositeview.CompositeViewDemo
 */
public class CompositeViewDemo {

    /**
     * 程序入口：演示子视图独立渲染、聚合拼装、局部修改、嵌套树形拼装
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 复合视图（Composite View）演示 ==========");

        // 1. 四个子视图各自独立渲染：演示"视图职责单一"——每个子视图只管自己那一块，可独立开发与复用
        System.out.println("[1. 四个子视图各自独立渲染]");
        HeaderView headerView = new HeaderView();
        NavigationView navigationView = new NavigationView();
        ContentView contentView = new ContentView();
        FooterView footerView = new FooterView();
        System.out.println("  " + headerView.render());
        System.out.println("  " + navigationView.render());
        System.out.println("  " + contentView.render());
        System.out.println("  " + footerView.render());

        // 2. 复合视图聚合拼装整页：演示"复合视图核心特性"——把独立片段按顺序聚合输出成一整页
        System.out.println("[2. 复合视图聚合拼装完整页面]");
        CompositePage page = new CompositePage("门户首页");
        page.add(headerView);
        page.add(navigationView);
        page.add(contentView);
        page.add(footerView);
        System.out.println(page.render());

        // 3. 修改导航项后重新渲染：演示"改导航只改一个子视图"——页头/内容/页脚与拼装逻辑一行不动
        System.out.println("[3. 修改导航项（只改导航这一个子视图）]");
        navigationView.setItems(new ArrayList<String>(Arrays.asList("首页", "产品中心", "招聘信息", "关于我们", "联系我们")));
        System.out.println(page.render());

        // 4. 变体对比：嵌套复合视图——"页头区"由页头+导航组成，再作为子视图嵌进页面，拼成树形结构
        System.out.println("[4. 变体对比：嵌套复合视图（树形拼装）]");
        CompositePage headerArea = new CompositePage("页头区");
        headerArea.add(headerView);
        headerArea.add(navigationView);
        CompositePage nestedPage = new CompositePage("门户首页（嵌套版）");
        nestedPage.add(headerArea);
        nestedPage.add(contentView);
        nestedPage.add(footerView);
        System.out.println(nestedPage.render());

        // 5. 与组合模式对比小结：同是"叶子+容器"树形结构，但分工不同
        System.out.println("[5. 与组合模式对比小结]");
        System.out.println("  相同点：都用统一接口把叶子与容器组织成树（本模块 PageComponent 与组合模式的 Component 同构）；");
        System.out.println("  不同点：组合模式管理通用对象树（如文件目录的增删查改），复合视图专管页面片段拼装（render 聚合输出）；");
        System.out.println("  真实对照：JSP include / Apache Tiles / 前端组件化——页面 = 可复用小视图拼装而成。");

        System.out.println("==================================================");
    }
}
