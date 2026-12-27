package com.example.designpattern.fluentinterface;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 【流式接口模式】（Fluent Interface，架构/API 风格常用模式）——SQL 查询构造器：链式调用拼装查询语句
 * <p>
 * 职责：把"拼装 SQL 字符串"的过程设计成可连续点调用的流畅 API，最终由 build 产出完整 SQL 语句。
 * <p>
 * 角色：构造器（Builder 风格的流式对象）——本模式的核心角色。
 * <p>
 * 类结构：内部以普通字段 + 列表暂存"选了哪些列、从哪张表、哪些条件、按什么排序"四个中间状态；
 * select / from / where / orderBy 四个配置方法都返回 this（本对象自身），
 * 因此可以像流水线一样连续点下去：
 * new SqlQuery().select(...).from(...).where(...).orderBy(...).build()。
 * <p>
 * 设计思路：核心技巧只有一个——"每个配置方法返回 this"。
 * 这样调用者就无需为每个中间状态起变量名、写一行行赋值语句，拼装过程读起来像一句话；
 * 同时中间状态可以随时停下来复用（先把公共部分拼好，再按需追加条件）。
 * 代价是"方法返回自己"牺牲了返回值语义，且对象是有状态的（配置会累积），不适用于所有 API。
 * <p>
 * 适用场景：配置项多、希望调用代码可读性强的 API；
 * 对应 jOOQ/QueryDSL 的 SQL 构建、Lombok 的 @Builder、JUnit 的 AssertJ 断言链等。
 * <p>
 * 通俗理解：快餐店的点餐流水线——你说"我要一个汉堡"（select），
 * 服务员接话"好的"并把单子递回给你继续点（返回 this），
 * 你接着说"再加薯条"（where）、"最后来杯可乐"（orderBy），
 * 一口气点完，最后说"就这些"（build）才真正下单。
 */
public class SqlQuery {

    /** 待查询的列名列表：对应 SQL 的 SELECT 部分 */
    private List<String> columns = new ArrayList<String>();

    /** 数据表名：对应 SQL 的 FROM 部分 */
    private String table;

    /** 过滤条件列表：对应 SQL 的 WHERE 部分（多个条件以 AND 连接） */
    private List<String> conditions = new ArrayList<String>();

    /** 排序规则：对应 SQL 的 ORDER BY 部分 */
    private String orderBy;

    /**
     * 指定要查询的列：可一次传多列，返回 this 以支持链式调用（流式接口的核心技巧）
     * @param columns 一个或多个列名，如 "id"、"name"
     * @return 当前构造器自身（this），供继续链式调用
     */
    public SqlQuery select(String... columns) {
        this.columns.addAll(Arrays.asList(columns));
        return this;
    }

    /**
     * 指定数据表：返回 this 以支持链式调用
     * @param table 表名
     * @return 当前构造器自身（this），供继续链式调用
     */
    public SqlQuery from(String table) {
        this.table = table;
        return this;
    }

    /**
     * 追加一个过滤条件：可多次调用叠加多个条件（拼接时以 AND 连接），返回 this 以支持链式调用
     * @param condition 过滤条件字符串，如 "age &gt; 18"
     * @return 当前构造器自身（this），供继续链式调用
     */
    public SqlQuery where(String condition) {
        this.conditions.add(condition);
        return this;
    }

    /**
     * 指定排序规则：返回 this 以支持链式调用
     * @param orderBy 排序规则字符串，如 "id DESC"
     * @return 当前构造器自身（this），供继续链式调用
     */
    public SqlQuery orderBy(String orderBy) {
        this.orderBy = orderBy;
        return this;
    }

    /**
     * 构建最终 SQL：把链式调用过程中累积的中间状态拼装成完整语句（流式调用的终点）
     * @return 拼装完成的 SQL 语句字符串
     */
    public String build() {
        StringBuilder sql = new StringBuilder("SELECT ");
        if (columns.isEmpty()) {
            sql.append("*");                       // 未指定列时默认查全部列
        } else {
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(columns.get(i));
            }
        }
        sql.append(" FROM ").append(table);
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ");
            for (int i = 0; i < conditions.size(); i++) {
                if (i > 0) {
                    sql.append(" AND ");
                }
                sql.append(conditions.get(i));
            }
        }
        if (orderBy != null) {
            sql.append(" ORDER BY ").append(orderBy);
        }
        return sql.toString();
    }
}
