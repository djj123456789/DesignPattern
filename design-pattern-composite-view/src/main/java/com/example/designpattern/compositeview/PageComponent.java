package com.example.designpattern.compositeview;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）——页面组件契约：统一"渲染"动作，叶子与复合一视同仁
 * <p>
 * 职责：声明页面组件的统一契约 render()（渲染：把自己那一块内容拼成一段文字/HTML 返回）；
 * 单个子视图（叶子）与整页复合视图（容器）都实现它，调用方不需要区分。
 * <p>
 * 角色：组件（Component）——模式的统一抽象，与组合模式的 Component 角色同构（同构：结构一样）。
 * <p>
 * 类结构：被叶子视图 HeaderView/NavigationView/ContentView/FooterView 与复合视图 CompositePage 实现。
 * <p>
 * 设计思路：把"叶子"和"容器"抽象成同一个接口，复合视图才能把任意子视图（甚至另一个复合视图）
 * 无差别地装进自己体内——这是复合视图能嵌套成树、页面能自由拼装的前提。
 * <p>
 * 适用场景：门户首页、后台管理页面等"一块块拼出来"的页面；
 * 对照 JSP include（include 进来的片段各自渲染）、Apache Tiles（布局 + 片段组装）、
 * 前端组件化（React/Vue 组件树）。
 * <p>
 * 通俗理解：本接口就是"一个格子"的统一规格——不管是放一幅小画（叶子视图）
 * 还是放一个装满小格子的收纳盒（复合视图），都占一个标准格子位，可以随意拼。
 */
public interface PageComponent {

    /**
     * 渲染自己：返回本组件的页面片段（叶子返回自己的内容，复合返回所有子视图拼接的结果）
     * @return 渲染出的页面片段
     */
    String render();
}
