package com.example.designpattern.twostepview;

import java.util.List;
import java.util.Map;

/**
 * 【两步视图模式】（Two Step View，PoEAA 架构模式）——第二步渲染器（变体一）：把逻辑视图渲染成 HTML 网页文本
 * <p>
 * 职责：只做"格式排版"这一件事——读入逻辑视图（中间"稿件"），输出一段 HTML 网页文本，
 * 不认识 User 对象、不参与任何数据整理。
 * <p>
 * 角色：具体渲染器（Concrete Renderer，变体一）——两步视图模式的第二阶段实现之一。
 * <p>
 * 类结构：实现 render(LogicalView) 返回 String（HTML 文本）；与 PdfRenderer 地位对等、
 * 可以互相替换；本模块中由 TwoStepViewDemo 分别调用两者渲染同一份逻辑视图做对比。
 * <p>
 * 设计思路：渲染器与第一步视图通过 LogicalView 解耦——本类假设输入永远是一份
 * "列名→值"的字符串行表，因此第一步改日期格式、加字段都不用动本类；
 * 输出 HTML 时按列名顺序生成 &lt;th&gt;/&lt;td&gt;（HTML 表格的表头/普通单元格标签）。
 * <p>
 * 适用场景：后台管理系统"同一份数据出网页、出报表"的需求；
 * 对照 JSP 自定义标签（tag）只负责把数据渲染成 HTML、数据由 Controller/第一步视图准备的用法。
 * <p>
 * 通俗理解：报社的"网页排字工"——只懂网页排版，对着定稿稿件（逻辑视图）排出网页版；
 * 换一个懂印刷的排字工（PdfRenderer），同一份稿件就能排出报纸版。
 */
public class WebRenderer {

    /**
     * 第二步（变体一）：把逻辑视图渲染成 HTML 网页文本
     * 渲染规则：标题做成 &lt;h2&gt; 二级标题，列名做成表头 &lt;th&gt;，每行值做成单元格 &lt;td&gt;。
     *
     * @param view 第一步产出的逻辑视图
     * @return 完整的 HTML 网页文本（含表格标签）
     */
    public String render(LogicalView view) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>\n");
        html.append("  <h2>").append(view.getTitle()).append("（网页版）</h2>\n");
        html.append("  <table border=\"1\">\n");

        // 表头：把逻辑视图的列名翻译成 <th> 表头单元格
        List<String> columns = view.getColumns();
        html.append("    <tr>");
        for (String column : columns) {
            html.append("<th>").append(column).append("</th>");
        }
        html.append("</tr>\n");

        // 数据行：逐行逐列把值填进 <td> 普通单元格
        for (Map<String, String> row : view.getRows()) {
            html.append("    <tr>");
            for (String column : columns) {
                html.append("<td>").append(row.get(column)).append("</td>");
            }
            html.append("</tr>\n");
        }

        html.append("  </table>\n</body></html>");
        return html.toString();
    }
}
