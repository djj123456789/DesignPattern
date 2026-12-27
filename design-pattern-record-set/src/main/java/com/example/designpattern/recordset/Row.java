package com.example.designpattern.recordset;

import java.util.HashMap;
import java.util.Map;

/**
 * 【记录集模式】（Record Set，PoEAA 架构模式；白话：查询结果就是一张带游标的表格，
 * 程序按行按列取数）——行：记录集中的一行数据
 * <p>
 * 职责：承载一行数据的"列名 → 值"映射，本身不含任何游标（指向当前行位置的指针）概念——
 * 该取哪一行是 RecordSet 的事，本类只负责保管一行的值。
 * <p>
 * 角色：行（Row）——记录集表格中的一行。
 * <p>
 * 类结构：内部持有一个 Map&lt;String, Object&gt;；提供 put(列名, 值) 构建行、
 * get(列名) 取原始值、values() 返回整行只读视图；本模块中由 RecordSet 聚合多行并提供按列取值。
 * <p>
 * 设计思路：行数据用"列名 → Object"的松散结构承载，与 JDBC ResultSet 取出前不知道列类型的特性一致；
 * 类型转换（getString/getInt）放在 RecordSet 统一处理，行本身不做任何转换。
 * <p>
 * 适用场景：通用查询工具、报表导出、数据同步等需要"动态列"（列结构运行时才知道）的场景。
 * <p>
 * 通俗理解：Excel 表格里的一整行——每个格子都贴着"列名"标签，行本身只装东西，不负责移动。
 */
public class Row {

    /** 列名 → 值（用 Object 承载以兼容整数、字符串等各种列类型） */
    private final Map<String, Object> values = new HashMap<String, Object>();

    /**
     * 设置某一列的值（构建行时由调用方逐列填充）
     * @param columnName 列名
     * @param value 该列的值（可为任意类型）
     */
    public void put(String columnName, Object value) {
        values.put(columnName, value);
    }

    /**
     * 取某一列的原始值（不做类型转换）
     * @param columnName 列名
     * @return 该列的值；列不存在时返回 null
     */
    public Object get(String columnName) {
        return values.get(columnName);
    }

    /**
     * 返回整行数据（副本，供演示打印，防止外部直接改动内部 Map）
     * @return 列名→值的映射副本
     */
    public Map<String, Object> values() {
        return new HashMap<String, Object>(values);
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
