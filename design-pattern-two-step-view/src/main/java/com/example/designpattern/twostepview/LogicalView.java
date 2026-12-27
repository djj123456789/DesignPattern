package com.example.designpattern.twostepview;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 【两步视图模式】（Two Step View，PoEAA 架构模式）——逻辑视图：第一步的产物，与输出格式无关的"稿件"
 * <p>
 * 职责：承载经过第一步整理后的中间数据——每个字段都已经过格式化（如生日统一成 yyyy-MM-dd 字符串）、
 * 结构化（标题 + 一张"列名→值"的行表），但还没有任何"外观"（没有 HTML 标签、没有页边距）。
 * <p>
 * 角色：中间逻辑视图（Logical View）——两步视图模式的"中转站"，上接第一步视图、下接各渲染器。
 * <p>
 * 类结构：title（标题）+ rows（行列表，每行是 LinkedHashMap&lt;String, String&gt;，
 * 保序以便第二步按"列名→值"读取）；提供 getTitle/getRows/getColumns。
 * <p>
 * 设计思路：把"数据整理"与"格式排版"这两件事之间的边界物化成一个对象（把抽象概念落成具体类）——
 * 第一步只负责把领域数据翻译成这个统一结构，第二步渲染器只认识这个结构，
 * 谁也不知道对方的存在，因此输出格式可以任意插拔（即插即用，随时更换）。
 * <p>
 * 适用场景：同一份数据要输出网页、邮件、报表、PDF 等多种格式的系统；
 * 对照 JSP 中把数据放 request attribute、由不同自定义标签（tag）各自渲染的用法。
 * <p>
 * 通俗理解：报纸付印前的那份"定稿稿件"——文字内容已定稿（数据都整理好了），但还没排版；
 * 排成晚报版式还是早报版式，都由排字工（渲染器）对着这份稿件来做。
 */
public class LogicalView {

    /** 标题：稿件名称（渲染器把它做成网页标题或报表抬头） */
    private final String title;

    /** 行列表：每行是"列名→值"的映射（值全部是字符串，格式化已在第一步完成） */
    private final List<Map<String, String>> rows;

    /**
     * 构造逻辑视图（由第一步视图创建，渲染器只读）
     * @param title 标题
     * @param rows 行列表（每行是"列名→值"的映射）
     */
    public LogicalView(String title, List<Map<String, String>> rows) {
        this.title = title;
        this.rows = new ArrayList<Map<String, String>>(rows);
    }

    /**
     * 获取标题
     * @return 标题
     */
    public String getTitle() {
        return title;
    }

    /**
     * 获取行列表
     * @return 行列表副本（每行是"列名→值"的映射）
     */
    public List<Map<String, String>> getRows() {
        return rows;
    }

    /**
     * 获取列名列表（取第一行的键作为列名——逻辑视图约定每行列名一致）
     * @return 列名列表；无数据行时返回空列表
     */
    public List<String> getColumns() {
        List<String> columns = new ArrayList<String>();
        if (!rows.isEmpty()) {
            columns.addAll(rows.get(0).keySet());
        }
        return columns;
    }
}
