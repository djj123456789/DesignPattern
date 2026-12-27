package com.example.designpattern.twostepview;

import java.util.List;
import java.util.Map;

/**
 * 【两步视图模式】（Two Step View，PoEAA 架构模式）——第二步渲染器（变体二）：把逻辑视图渲染成"打印版式"文本
 * <p>
 * 职责：与 WebRenderer 对等的第二种渲染器——读入同一份逻辑视图，输出模拟报表/PDF 的
 * 打印版式文本（页眉、分隔线、按列宽对齐的文字栏），同样不认识 User、不参与数据整理。
 * <p>
 * 角色：具体渲染器（Concrete Renderer，变体二）——两步视图模式的第二阶段实现之二。
 * <p>
 * 类结构：实现 render(LogicalView) 返回 String（打印版式文本），含三个私有辅助方法
 * displayWidth（计算显示宽度，中文按 2 个字符位）/padRight（补空格对齐）/repeat（生成分隔线）；
 * 本模块中与 WebRenderer 消费同一份 LogicalView 做"一稿两排"对比。
 * <p>
 * 设计思路：渲染规则与 WebRenderer 完全不同——它关心"对齐、分隔线、页眉页脚"，
 * WebRenderer 关心"标签、边框"，但两者输入完全一致，证明第二步是自由可换的；
 * 列宽按"表头与该列所有值中最宽者"动态计算，换数据也能自动对齐。
 * <p>
 * 适用场景：报表、对账单、打印凭条等版式输出；对照报表引擎把同一数据源套不同模板输出 PDF/Excel 的用法。
 * <p>
 * 通俗理解：报社的"印刷排字工"——对着同一份定稿稿件，排出带栏线、对齐工整的报纸版；
 * 他与网页排字工（WebRenderer）各干各的，谁也不碰采访素材。
 */
public class PdfRenderer {

    /**
     * 第二步（变体二）：把逻辑视图渲染成"打印版式"文本（模拟报表/PDF 排版）
     * 渲染规则：页眉分隔线 + 居中标题 + 按列宽对齐的表头与数据行 + 页脚分隔线。
     *
     * @param view 第一步产出的逻辑视图
     * @return 打印版式文本（对齐的纯文本表格）
     */
    public String render(LogicalView view) {
        List<String> columns = view.getColumns();
        List<Map<String, String>> rows = view.getRows();

        // 第 1 步：动态计算每列显示宽度（取表头与该列所有值中最宽者，再加 2 个空格间距）
        int[] widths = new int[columns.size()];
        int totalWidth = 0;
        for (int c = 0; c < columns.size(); c++) {
            int max = displayWidth(columns.get(c));
            for (Map<String, String> row : rows) {
                String value = row.get(columns.get(c));
                max = Math.max(max, displayWidth(value == null ? "" : value));
            }
            widths[c] = max + 2;
            totalWidth += widths[c];
        }

        StringBuilder out = new StringBuilder();
        // 页眉：标题居中 + 上下分隔线（打印版式的"页眉"元素）
        String border = repeat('=', totalWidth);
        String title = view.getTitle() + "（打印版式）";
        int leftPadding = (totalWidth - displayWidth(title)) / 2;
        out.append(border).append('\n');
        out.append(repeat(' ', leftPadding)).append(title).append('\n');
        out.append(border).append('\n');

        // 表头：按各列宽度左对齐输出列名
        for (int c = 0; c < columns.size(); c++) {
            out.append(padRight(columns.get(c), widths[c]));
        }
        out.append('\n');

        // 栏目线：表头与数据之间的分隔虚线
        for (int c = 0; c < columns.size(); c++) {
            out.append(padRight(repeat('-', widths[c] - 2), widths[c]));
        }
        out.append('\n');

        // 数据行：逐行逐列按宽度对齐输出
        for (Map<String, String> row : rows) {
            for (int c = 0; c < columns.size(); c++) {
                String value = row.get(columns.get(c));
                out.append(padRight(value == null ? "" : value, widths[c]));
            }
            out.append('\n');
        }
        out.append(border); // 页脚分隔线
        return out.toString();
    }

    /**
     * 计算字符串的"显示宽度"：中文等全角字符按 2 个字符位计算，保证分隔线与内容对齐
     * @param text 待计算文本
     * @return 显示宽度（字符位个数）
     */
    private static int displayWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += text.charAt(i) > 0x2E7F ? 2 : 1;
        }
        return width;
    }

    /**
     * 把文本右补空格到指定显示宽度（本演示统一左对齐）
     * @param text 原文本
     * @param width 目标显示宽度
     * @return 补齐空格后的文本
     */
    private static String padRight(String text, int width) {
        StringBuilder builder = new StringBuilder(text);
        int need = width - displayWidth(text);
        for (int i = 0; i < need; i++) {
            builder.append(' ');
        }
        return builder.toString();
    }

    /**
     * 生成指定长度的重复字符行（用于分隔线）
     * 为什么手写循环：项目约束 JDK 8 语法+API，String.repeat 是 JDK 11 才有的 API，不能用。
     * @param ch 要重复的字符
     * @param count 重复次数
     * @return 重复字符组成的字符串
     */
    private static String repeat(char ch, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(ch);
        }
        return builder.toString();
    }
}
