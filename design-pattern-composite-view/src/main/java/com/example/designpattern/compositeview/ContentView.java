package com.example.designpattern.compositeview;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）——内容视图：只负责渲染正文内容的叶子子视图
 * <p>
 * 职责：渲染门户页面的正文内容区（今日推荐等），别的区域一概不管。
 * <p>
 * 角色：叶子子视图（Leaf View）——模式的叶子角色之一。
 * <p>
 * 类结构：实现 PageComponent 接口，render 返回内容区片段；被 CompositePage 聚合进整页。
 * <p>
 * 设计思路：内容区往往是页面中改动最频繁的部分——独立成类后，
 * 更新内容、换版式都只动 ContentView，页头导航页脚零牵连。
 * <p>
 * 适用场景：对照 JSP 里的 content.jsp（内容独立维护）、前端项目里的 Article 组件。
 * <p>
 * 通俗理解：报纸的"时事版"——记者只管交稿，排版、印刷、发行流程一概不用操心。
 */
public class ContentView implements PageComponent {

    /**
     * 渲染内容片段
     * @return 内容区文字片段
     */
    @Override
    public String render() {
        return "内容区：今日推荐文章《设计模式学习路线》";
    }
}
