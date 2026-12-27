package com.example.designpattern.recordset;

import java.util.List;

/**
 * 【记录集模式】（Record Set，PoEAA 架构模式）——变体：支持 previous() 回退的双向游标记录集
 * <p>
 * 职责：在单向记录集的基础上增加"往回翻"能力——previous() 让游标后退一行，
 * last() 直接跳到末行，从而支持倒序遍历；其余取数行为与父类完全一致。
 * <p>
 * 角色：记录集变体（Record Set Variant）——与父类 RecordSet 形成"单向游标 vs 双向游标"的变体对比。
 * <p>
 * 类结构：继承 RecordSet 复用列名/行/游标与 getString/getInt/isFirst/isLast 等全部能力，
 * 只新增 previous()/last() 两个方法（依赖父类暴露的 protected 游标字段）；
 * 本模块中由 RecordSetDemo 演示"前进到中间再回退"与"倒序遍历"。
 * <p>
 * 设计思路：通过继承实现变体（在父类基础上扩展，而非复制粘贴），体现"单向游标是双向游标的子集"；
 * 对照 JDBC ResultSet 的 TYPE_SCROLL_INSENSITIVE（可前后滚动的结果集类型）——
 * 双向游标能力更强，但底层实现代价更高（通常需要缓存全部行）。
 * <p>
 * 适用场景：需要随意前后翻页浏览结果（如分页控件、表格 UI 翻页）的场景。
 * <p>
 * 通俗理解：单向记录集是只能"往后翻"的菜单夹板，双向记录集是活页本——
 * 不仅能往后翻，还能往回翻、直接翻到最后一页。
 */
public class BidirectionalRecordSet extends RecordSet {

    /**
     * 构造双向游标记录集
     * @param columnNames 列名列表
     * @param rows 行列表
     */
    public BidirectionalRecordSet(List<String> columnNames, List<Row> rows) {
        super(columnNames, rows);
    }

    /**
     * 游标后退一行（与 next() 方向相反）
     * 语义与 JDBC ResultSet.previous() 一致：后退后位于有效行上才返回 true。
     *
     * @return true=后退成功且当前行有效；false=已位于第一行之前，无法再后退
     */
    public boolean previous() {
        if (cursorIndex > 0) {
            cursorIndex--;
            return true;
        }
        return false;
    }

    /**
     * 游标直接跳到末行（配合 previous() 可实现倒序遍历）
     * @return true=跳转成功；false=结果集为空，无末行可跳
     */
    public boolean last() {
        if (getRowCount() == 0) {
            return false;
        }
        cursorIndex = getRowCount() - 1;
        return true;
    }
}
