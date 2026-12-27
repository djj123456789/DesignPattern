package com.example.designpattern.compositeview;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）——页脚视图：只负责渲染页脚片段的叶子子视图
 * <p>
 * 职责：渲染门户页面的页脚部分（版权信息），别的区域一概不管。
 * <p>
 * 角色：叶子子视图（Leaf View）——模式的叶子角色之一。
 * <p>
 * 类结构：实现 PageComponent 接口，render 返回页脚片段；被 CompositePage 聚合进整页。
 * <p>
 * 设计思路：版权、备案号这类信息集中在页脚——独立成类后一处修改全局生效，
 * 所有用到该页脚的页面自动更新（子视图复用的直接收益）。
 * <p>
 * 适用场景：对照 JSP 里的 footer.jsp（全站页面 include 同一个页脚）、前端项目里的 Footer 组件。
 * <p>
 * 通俗理解：报纸的"页脚"——印刷厂地址和刊号变了，只改页脚模板，整份报纸每一页自动更新。
 */
public class FooterView implements PageComponent {

    /**
     * 渲染页脚片段
     * @return 页脚文字片段
     */
    @Override
    public String render() {
        return "===== 页脚：版权所有 XX 科技有限公司 =====";
    }
}
