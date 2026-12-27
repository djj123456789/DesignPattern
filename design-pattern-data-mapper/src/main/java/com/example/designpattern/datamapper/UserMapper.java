package com.example.designpattern.datamapper;

import java.util.Map;

/**
 * 【数据映射器】（Data Mapper，架构类）——映射器接口：定义实体与存储行之间的双向翻译契约
 * 角色：映射器（Mapper），数据映射器模式三主角之一（实体/映射器/存储）。
 * 类结构：声明两个方向的方法——toRow（实体 → 存储行，写入方向）、
 *         toEntity（存储行 → 实体，读取方向）；被 UserMapperImpl 与 DirectUserMapper 两个变体实现。
 * 设计思路：映射器是实体与存储之间的"翻译官"——两边语言不通（字段名不同、类型不同），
 *         全靠它在中间翻译；翻译规则集中在一个类里，两边都可以自由变化，
 *         这正是"存储结构与实体解耦"的落地点。
 * 适用场景：MyBatis 的 resultMap 本质上就是配置化的数据映射器
 *         （把表列 user_name 翻译成实体字段 name）；
 *         ORM（对象关系映射，把关系数据库的表与 Java 对象对应起来的技术）框架
 *         Hibernate 的映射元数据同理。
 * 通俗理解：就像"中英翻译"——中国旅客（实体）说中文，国外酒店（存储）只认英文，
 *         翻译（映射器）负责把"姓名/年龄"（字段）逐项译成"NAME/AGE"（列名），
 *         旅客和酒店各自不用学对方的语言。
 */
public interface UserMapper {

    /**
     * 实体 → 存储行：把实体字段翻译成存储行（写入方向）
     * @param user 业务实体
     * @return 存储行（key 为列名、value 为列值的 Map）
     */
    Map<String, Object> toRow(User user);

    /**
     * 存储行 → 实体：把存储行翻译回业务实体（读取方向）
     * @param row 存储行（key 为列名、value 为列值的 Map）
     * @return 还原出的业务实体
     */
    User toEntity(Map<String, Object> row);
}
