package com.example.designpattern.recordset;

import java.util.ArrayList;
import java.util.List;

/**
 * 【记录集模式】（Record Set，PoEAA 架构模式）——记录集：把查询结果抽象成一张带游标的表格
 * <p>
 * 职责：持有"列名列表 + 行列表 + 游标"，对外提供按列取值；调用方用 next() 移动游标逐行访问，
 * 完全不知道数据来自数据库、文件还是内存——这就是"记录集屏蔽底层存储"的含义。
 * <p>
 * 角色：记录集（Record Set）——模式核心角色，等价于 JDBC 的 ResultSet（结果集）。
 * <p>
 * 类结构：字段 columnNames（列名列表）/ rows（行列表）/ cursorIndex（游标，-1 表示"第一行之前"，
 * protected 是为了让双向游标变体可以向前移动）；
 * 提供 next/getString/getInt/isFirst/isLast/reset/getColumnNames/getRowCount；
 * 本模块中由 RecordSetDemo 构建并遍历，双向游标变体见 BidirectionalRecordSet。
 * <p>
 * 设计思路：游标初值 -1，next() 先移动再取数，与 JDBC ResultSet 语义一致
 * （每调一次 next() 前移一行，返回 false 表示已越过最后一行）；
 * 按"列名"而不是"列序号"取数，把列顺序变化对调用方透明。
 * <p>
 * 适用场景：数据库查询结果、CSV/Excel 解析、跨系统数据交换等"表格化结果集"场景；
 * 对照 JDBC 的 ResultSet（next/getString/getInt 的命名即来源于它）。
 * <p>
 * 通俗理解：餐厅里的"点菜单夹板"——后厨（数据库）做好的一桌菜按页放好，
 * 服务员（程序）翻一页（next）取一页的菜名（按列取值），翻页板就是游标，
 * 换一个后厨、换一张桌子，翻法完全一样。
 */
public class RecordSet {

    /** 列名列表（表格的表头，与行内值的语义对应） */
    private final List<String> columnNames;

    /** 行列表（表格的数据行） */
    private final List<Row> rows;

    /** 游标：当前行下标；-1 表示位于第一行之前（初始位置，尚未 next）；
     *  protected：供双向游标变体（BidirectionalRecordSet）向前移动使用 */
    protected int cursorIndex = -1;

    /**
     * 构造记录集（列名与行数据一次性传入，模拟一次查询的结果）
     * @param columnNames 列名列表
     * @param rows 行列表
     */
    public RecordSet(List<String> columnNames, List<Row> rows) {
        this.columnNames = new ArrayList<String>(columnNames);
        this.rows = new ArrayList<Row>(rows);
    }

    /**
     * 游标前移一行；越界返回 false
     * 语义与 JDBC ResultSet.next() 一致：先移动游标、再判断是否还有行。
     *
     * @return true=移动成功且当前行有效；false=已越过最后一行，无更多数据
     */
    public boolean next() {
        if (cursorIndex + 1 < rows.size()) {
            cursorIndex++;
            return true;
        }
        return false;
    }

    /**
     * 取当前行指定列的字符串值（自动把 Integer 等类型转成字符串）
     * @param columnName 列名
     * @return 当前行该列的字符串值；游标越界或列不存在时返回 null
     */
    public String getString(String columnName) {
        Object value = currentValue(columnName);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 取当前行指定列的整数值（把 Integer/字符串形式的数字转成 int）
     * @param columnName 列名
     * @return 当前行该列的 int 值
     * @throws IllegalStateException 游标不在有效行上、或列不存在/不是数字时抛出
     */
    public int getInt(String columnName) {
        Object value = currentValue(columnName);
        if (value == null) {
            throw new IllegalStateException("游标不在有效行上，或列不存在：" + columnName);
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    /**
     * 私有辅助：取当前行指定列的原始值（游标无效时返回 null）
     * @param columnName 列名
     * @return 原始值或 null
     */
    private Object currentValue(String columnName) {
        if (cursorIndex < 0 || cursorIndex >= rows.size()) {
            return null;
        }
        return rows.get(cursorIndex).get(columnName);
    }

    /**
     * 判断游标是否位于第一行
     * @return true=当前在第一行
     */
    public boolean isFirst() {
        return cursorIndex == 0;
    }

    /**
     * 判断游标是否位于最后一行
     * @return true=当前在最后一行
     */
    public boolean isLast() {
        return cursorIndex == rows.size() - 1;
    }

    /**
     * 游标复位：回到第一行之前，可重新从头遍历
     * 好处：同一份结果集可多次消费，不用重新"查库"——结果集本质是数据快照（某一时刻的数据副本）。
     */
    public void reset() {
        cursorIndex = -1;
    }

    /**
     * 获取列名列表（表头）
     * @return 列名列表副本
     */
    public List<String> getColumnNames() {
        return new ArrayList<String>(columnNames);
    }

    /**
     * 获取总行数
     * @return 行数
     */
    public int getRowCount() {
        return rows.size();
    }
}
