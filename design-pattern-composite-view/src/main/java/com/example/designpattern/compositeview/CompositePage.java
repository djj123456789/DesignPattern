package com.example.designpattern.compositeview;

import java.util.ArrayList;
import java.util.List;

/**
 * 【复合视图模式】（Composite View，J2EE 模式）——复合视图：把多个子视图片段聚合拼装成完整页面
 * <p>
 * 职责：作为"容器"持有任意多个子视图（叶子或另一个复合视图），
 * render 时按加入顺序把所有子视图的片段聚合输出，拼出一整页。
 * <p>
 * 角色：复合视图（Composite View）——模式的核心角色。
 * <p>
 * 类结构：持有 List&lt;PageComponent&gt; 子视图列表与视图名称；add 逐个加入子视图，
 * render 遍历子视图拼接片段并加上起止标记（嵌套时能直观看出树形结构）。
 * <p>
 * 设计思路：复合视图自己也实现 PageComponent——所以页面里可以再嵌"页头区"这样的子复合视图，
 * 拼装规则一致、可无限嵌套成树；与组合模式同构（结构一样）但分工不同：
 * 组合模式管理的是通用对象树（如文件目录的增删查改），复合视图专管"页面片段拼装"这一件事。
 * <p>
 * 适用场景：对照 JSP include / Apache Tiles（布局模板 + 片段插入）、前端组件化（页面 = 组件树）。
 * <p>
 * 通俗理解：就是报纸的总版面——把报头、导航、正文、页脚各版块的样张按顺序摆进版面框，
 * 一张完整报纸就出来了；版面里还能嵌"体育版块"这种小版面（子复合视图），规则完全相同。
 */
public class CompositePage implements PageComponent {

    /** 复合视图名称：用于输出时标识边界（嵌套时可看出层级） */
    private final String name;

    /** 子视图列表：叶子或另一个复合视图都能加入（统一 PageComponent 类型） */
    private final List<PageComponent> children = new ArrayList<PageComponent>();

    /**
     * 构造复合视图
     * @param name 视图名称（如"门户首页"）
     */
    public CompositePage(String name) {
        this.name = name;
    }

    /**
     * 加入一个子视图：叶子与复合视图一视同仁，按加入顺序参与拼装
     * @param component 要加入的子视图
     */
    public void add(PageComponent component) {
        children.add(component);
        System.out.println("  [复合视图 " + name + "] 加入子视图：" + component.getClass().getSimpleName());
    }

    /**
     * 渲染整页：按加入顺序聚合所有子视图的片段，加上起止标记后输出
     * @return 完整页面文字
     */
    @Override
    public String render() {
        StringBuilder builder = new StringBuilder();
        builder.append("【复合视图 ").append(name).append(" 开始】");
        for (PageComponent child : children) {
            // 每个子视图的片段占一行；把子视图片段内部的换行也加上同样缩进，嵌套时树形层次更清晰
            builder.append("\n    ").append(child.render().replace("\n", "\n    "));
        }
        builder.append("\n【复合视图 ").append(name).append(" 结束】");
        return builder.toString();
    }
}
