package com.example.designpattern.metadatamapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——模拟数据库:用内存 List 存"行数据",打印 SQL 让存取可见
 * 角色:数据库(Database)的模拟品——行数据最终的存放处;它只认"列名→值"的行,不认识任何实体类。
 * 类结构:内部 List&lt;Map&lt;String,Object&gt;&gt; 存行(模拟 t_user/t_product 表);insert(row) 保存并打印模拟 INSERT 语句,
 *         selectAll() 打印 SELECT 并返回全部行(副本),findLast() 取最近插入的一行,演示时取回行再交给映射器还原实体。
 * 设计思路:行数据的格式(Map:列名→值)是实体与数据库之间的"中间语言"——
 *         实体负责业务表达,行负责存储表达,映射器负责二者翻译,三者各司其职互不依赖。
 * 适用场景:真实框架里对应 JDBC 的 ResultSet(查询结果集)与 PreparedStatement(预编译语句)——
 *         它们同样只与列名/值打交道;Hibernate、MyBatis 内部都是先得到行数据再映射成实体。
 * 通俗理解:自动挡汽车的数据黑匣子——只按"挡位号→数值"的表格存数据(行),
 *         不关心司机是谁、车是什么牌子;映射器负责把司机的操作翻译成表格。
 */
public class MockDatabase {

    /** 模拟数据表:每一行都是 Map(列名 → 值) */
    private final List<Map<String, Object>> table = new ArrayList<Map<String, Object>>();

    /**
     * 保存一行数据(模拟 INSERT,打印语句展示"映射后的列名"真正生效)
     * @param row 行数据(列名 → 值)
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串)
     */
    public void insert(Map<String, Object> row) {
        table.add(new LinkedHashMap<String, Object>(row)); // 存副本,防止外部改动"库"里的行
        System.out.println("    【模拟 SQL】INSERT INTO 表 列名=" + row.keySet() + ",值=" + row.values());
    }

    /**
     * 查询全部行(模拟 SELECT,打印语句让查询动作可见)
     * @return 全部行数据的副本(列名 → 值)
     */
    public List<Map<String, Object>> selectAll() {
        System.out.println("    【模拟 SQL】SELECT * FROM 表(当前共 " + table.size() + " 行)");
        List<Map<String, Object>> copy = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> row : table) {
            copy.add(new LinkedHashMap<String, Object>(row));
        }
        return copy;
    }

    /**
     * 取最近插入的一行(演示"保存后查回"的闭环)
     * @return 最近插入的行数据(列名 → 值);空表时返回 null
     */
    public Map<String, Object> findLast() {
        if (table.isEmpty()) {
            return null;
        }
        return new LinkedHashMap<String, Object>(table.get(table.size() - 1));
    }
}
