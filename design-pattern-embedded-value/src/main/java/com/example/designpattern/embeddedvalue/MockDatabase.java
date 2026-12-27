package com.example.designpattern.embeddedvalue;

import java.util.HashMap;
import java.util.Map;

/**
 * 【嵌入值模式】（Embedded Value，PoEAA 架构模式）——模拟数据库：只有一张 user 表
 * <p>
 * 职责：用内存 Map 模拟数据库的 user 表（主键 → 行），提供插入与按主键查询；
 * 刻意"没有 address 表"，以此演示嵌入值模式"一张表平铺字段"的存储形态。
 * <p>
 * 角色：存储层（Storage）——模式中的"数据库"替身，让演示不依赖真实数据库。
 * <p>
 * 类结构：userTable（主键→行）+ insert/selectById；本模块中由 EmbeddedValueDemo
 * 通过它完成保存与查询，与 UserMapper 配合演示"平铺落库、按行还原"。
 * <p>
 * 设计思路：模拟库只懂"行"（Map），完全不懂领域对象——真实数据库同样只认列与行，
 * 对象与行之间的转换责任在映射器，这也是嵌入值模式落地的真实分工。
 * <p>
 * 适用场景：教学演示与单元测试（避免依赖真实数据库）；真实项目中可替换为 MySQL/H2。
 * <p>
 * 通俗理解：仓库的货架——货架只认"格子"（行列），不管格子里装的是整箱还是散件，
 * 装箱拆箱是打包员（映射器）的事。
 */
public class MockDatabase {

    /** user 表：主键 id → 行数据（列名→值）；注意：没有 address 表 */
    private final Map<Integer, Map<String, Object>> userTable = new HashMap<Integer, Map<String, Object>>();

    /**
     * 插入一行（模拟 INSERT）
     * @param id 主键
     * @param row 行数据（列名→值）
     * @param String 行数据 Map 的键类型为 String（即列名都是字符串）
     */
    public void insert(int id, Map<String, Object> row) {
        userTable.put(id, row);
    }

    /**
     * 按主键查询一行（模拟 SELECT * FROM user WHERE id = ?）
     * @param id 主键
     * @return 行数据；不存在时返回 null
     */
    public Map<String, Object> selectById(int id) {
        return userTable.get(id);
    }
}
