package com.example.designpattern.datamapper;

import java.util.HashMap;
import java.util.Map;

/**
 * 【数据映射器】（Data Mapper，架构类）——变体二：列名与字段名一致、类型一致的映射实现
 * 角色：具体映射器（ConcreteMapper），数据映射器模式三主角之一。
 * 类结构：实现 UserMapper 接口，存储列名直接用实体字段名（id/name/age）、
 *         类型也保持原生（Integer 直接存取），映射退化为"简单搬运"。
 * 设计思路：作为对照变体说明一个关键结论——存储结构（列名、类型）怎么变，
 *         只需要换一个映射器实现；实体 User 与存储 MockDatabase 一行不改。
 *         若映射规则复杂（如变体一），就写复杂映射器；若两边天然一致（如本类），
 *         映射器可以很薄——但"翻译层"这个位置永远保留，这是解耦的支点。
 * 适用场景：表列名与实体字段名一致时，MyBatis 甚至可以省略 resultMap 自动映射；
 *         本变体即演示这种"最省事"的映射情形。
 * 通俗理解：就像"同声传译遇上同语言会议"——两边说的一样（列名=字段名），
 *         翻译（映射器）只需要原样转述；但翻译席（映射层）还在，
 *         哪天来了一拨说外语的（列名变了），换个懂外语的翻译坐上去即可。
 */
public class DirectUserMapper implements UserMapper {

    /**
     * 实体 → 存储行：列名与字段名一致、类型一致，直接搬运即可
     * @param user 业务实体
     * @return 存储行：{id=1, name=张三, age=25}
     */
    @Override
    public Map<String, Object> toRow(User user) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("id", user.getId());
        row.put("name", user.getName());
        row.put("age", user.getAge());
        return row;
    }

    /**
     * 存储行 → 实体：列名与字段名一致，直接取值还原
     * @param row 存储行：{id=1, name=张三, age=25}
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串,如 "id"/"name"/"age")
     * @return 还原出的业务实体
     */
    @Override
    public User toEntity(Map<String, Object> row) {
        int id = (Integer) row.get("id");
        String name = (String) row.get("name");
        int age = (Integer) row.get("age");
        return new User(id, name, age);
    }
}
