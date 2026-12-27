package com.example.designpattern.datamapper;

import java.util.HashMap;
import java.util.Map;

/**
 * 【数据映射器】（Data Mapper，架构类）——变体一：列名不同 + 类型不同的映射实现
 * 角色：具体映射器（ConcreteMapper），数据映射器模式三主角之一。
 * 类结构：实现 UserMapper 接口，负责实体字段(id/name/age)与存储列
 *         (user_id/user_name/user_age) 的字段名映射，
 *         以及年龄 int ↔ String 的类型转换（模拟数据库中年龄以文本列存储）。
 * 设计思路：真实项目里"实体字段名"与"表列名"常常不一致（Java 驼峰式 vs 数据库下划线式），
 *         类型也可能不一致（如数据库 VARCHAR 存数字）——映射器就是干这个的：
 *         把两边的差异全部吸收在自己肚子里，实体与表结构谁也不用迁就谁。
 * 适用场景：MyBatis 的 resultMap 中 column="user_name" property="name" 的配置
 *         就是本类 toEntity 的配置化版本；字段类型转换对应 ORM 的类型处理器（TypeHandler）。
 * 通俗理解：就像"懂双语的资深翻译"——不仅知道"姓名"要译成"user_name"（字段名映射），
 *         还知道中国填的"25"要写成外国的文本格式"25"（类型转换），两边差异全由翻译消化。
 */
public class UserMapperImpl implements UserMapper {

    /**
     * 实体 → 存储行：做字段名映射（id→user_id 等）与类型转换（age 的 int→String）
     * @param user 业务实体
     * @return 存储行：{user_id=1, user_name=张三, user_age=25(文本)}
     */
    @Override
    public Map<String, Object> toRow(User user) {
        Map<String, Object> row = new HashMap<String, Object>();
        // 字段名映射：实体字段 id → 存储列 user_id
        row.put("user_id", user.getId());
        // 字段名映射：实体字段 name → 存储列 user_name
        row.put("user_name", user.getName());
        // 字段名映射 + 类型转换：实体字段 age(int) → 存储列 user_age(String 文本)
        row.put("user_age", String.valueOf(user.getAge()));
        return row;
    }

    /**
     * 存储行 → 实体：做反向字段名映射与类型转换（String → int）
     * @param row 存储行：{user_id=1, user_name=张三, user_age=25(文本)}
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串)
     * @return 还原出的业务实体
     */
    @Override
    public User toEntity(Map<String, Object> row) {
        // 类型转换 + 字段名映射：存储列 user_id → 实体字段 id(int)
        int id = Integer.parseInt(String.valueOf(row.get("user_id")));
        // 字段名映射：存储列 user_name → 实体字段 name
        String name = String.valueOf(row.get("user_name"));
        // 类型转换 + 字段名映射：存储列 user_age(String) → 实体字段 age(int)
        int age = Integer.parseInt(String.valueOf(row.get("user_age")));
        return new User(id, name, age);
    }
}
