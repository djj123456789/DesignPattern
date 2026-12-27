package com.example.designpattern.metadatamapping;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——手写用户映射器:把"字段-列"对照硬编码在代码里的对比变体
 * 角色:映射器(Mapper)的"手写实现变体"——与 MetadataMapper 形成"硬编码 vs 元数据驱动"的对比。
 * 类结构:toRow/fromRow 里逐字段手写 user_id→setId、user_name→setName……每一条对照都是一行代码。
 * 设计思路:实体少时手写最快,但每新增一个实体(如 Product)就要整套重写 get/set 对照,
 *         实体一多就陷入"复制粘贴→改列名"的泥潭;元数据映射把这部分规则搬进注解,
 *         换来"新增实体零映射代码"(开闭原则:对扩展开放、对修改关闭)。
 * 适用场景:项目早期原型、只此一个实体的工具脚本;一旦实体变多,应迁移到元数据映射
 *         (真实框架都选择元数据驱动:Hibernate @Column、MyBatis resultMap)。
 * 通俗理解:只会开一辆车的司机——油门、刹车、挡位全靠肌肉记忆(硬编码),换辆车就抓瞎;
 *         而看挡位表的司机(元数据映射器)换什么车都能开。
 */
public class ManualUserMapper {

    /**
     * User → 行:逐字段手写对照(列名写死在代码里)
     * @param user 用户实体
     * @return 行数据(列名 → 值)
     */
    public Map<String, Object> toRow(User user) {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("user_id", user.getId());   // 硬编码:字段与列名的对照就写在这一行里
        row.put("user_name", user.getName());
        row.put("user_age", user.getAge());
        row.put("remark", user.getRemark());
        return row;
    }

    /**
     * 行 → User:同样逐字段手写(与 MetadataMapper.fromRow 的反射读注解形成对比)
     * @param row 数据库行(列名 → 值)
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串)
     * @return 还原出的用户实体
     */
    public User fromRow(Map<String, Object> row) {
        User user = new User();
        user.setId((Integer) row.get("user_id")); // 手写强转:每个字段都要写一遍,实体一多就是重复劳动
        user.setName((String) row.get("user_name"));
        user.setAge((Integer) row.get("user_age"));
        user.setRemark((String) row.get("remark"));
        return user;
    }
}
