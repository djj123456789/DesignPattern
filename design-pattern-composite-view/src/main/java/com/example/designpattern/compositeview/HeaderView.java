package com.example.designpattern.compositeview;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）——页头视图：只负责渲染页头片段的叶子子视图
 * <p>
 * 职责：渲染门户页面的页头部分（标题横幅），别的区域一概不管——每个子视图职责单一。
 * <p>
 * 角色：叶子子视图（Leaf View）——模式的叶子角色之一。
 * <p>
 * 类结构：实现 PageComponent 接口，render 返回固定格式的页头片段；被 CompositePage 聚合进整页。
 * <p>
 * 设计思路：页头、导航、内容、页脚各自独立成类，可单独开发、单独修改、单独复用——
 * 改页头样式只动 HeaderView，其他子视图与页面拼装逻辑完全不受影响。
 * <p>
 * 适用场景：对照 JSP 里的 header.jsp 被各页面 include 复用；前端项目里的 Header 组件。
 * <p>
 * 通俗理解：报纸的"报头"版块——由专人负责排版，改报头不惊动"时事版""副刊版"的任何编辑。
 */
public class HeaderView implements PageComponent {

    /**
     * 渲染页头片段
     * @return 页头文字片段
     */
    @Override
    public String render() {
        return "===== 页头：欢迎来到 XX 门户网站 =====";
    }
}
