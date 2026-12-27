package com.example.designpattern.datamapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 【数据映射器】（Data Mapper，架构类）——模拟数据库：只认"存储行"，完全不认识实体类
 * 角色：存储层（Storage），数据映射器模式三主角之一（实体/映射器/存储）。
 * 类结构：内部用 List<Map> 保存若干存储行，提供 insertRow（存行）与
 *         findRowById（按 id 列查行）两个操作；被 DataMapperDemo 调用演示存取流程。
 * 设计思路：存储层刻意做成"不认识 User"——它只懂得行数据（Map）的存取，
 *         这恰好证明：实体与存储之间隔着映射器，两边可以独立变化；
 *         换真实项目就是换成 MySQL/Oracle，本类换成 JDBC 代码即可，实体与映射器不动。
 * 适用场景：对应真实项目中的数据库表；MyBatis 的 SqlSession.insert/select
 *         操作的入参与返回值正是这样的"行"结构。
 * 通俗理解：就像"酒店前台系统"——只认得房间登记表（存储行），
 *         旅客（实体）来了必须由翻译（映射器）先译成登记表才能入住（存库）。
 */
public class MockDatabase {

    /** 模拟数据表：若干存储行（每行是 key 为列名、value 为列值的 Map） */
    private final List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();

    /**
     * 插入一个存储行（模拟 INSERT 语句）
     * @param row 存储行（key 为列名、value 为列值）
     * @param String 存储行 Map 的键类型为 String（即列名都是字符串）
     */
    public void insertRow(Map<String, Object> row) {
        rows.add(row);
        System.out.println("  [模拟数据库] INSERT 一行 → " + row);
    }

    /**
     * 按 id 列查询存储行（模拟 SELECT 语句，id 列名由调用方传入）
     * @param idColumn 存储行中 id 列的列名（不同存储结构的 id 列名可能不同，如 user_id / id）
     * @param id       要查询的 id 值
     * @return 命中的存储行，未找到返回 null
     */
    public Map<String, Object> findRowById(String idColumn, int id) {
        for (Map<String, Object> row : rows) {
            Object value = row.get(idColumn);
            if (value != null && Integer.parseInt(String.valueOf(value)) == id) {
                System.out.println("  [模拟数据库] SELECT * FROM user WHERE " + idColumn + " = " + id + " → " + row);
                return row;
            }
        }
        System.out.println("  [模拟数据库] SELECT * FROM user WHERE " + idColumn + " = " + id + " → 未找到");
        return null;
    }
}
