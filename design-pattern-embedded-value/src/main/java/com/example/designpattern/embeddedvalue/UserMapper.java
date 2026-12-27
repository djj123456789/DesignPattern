package com.example.designpattern.embeddedvalue;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【嵌入值模式】（Embedded Value，PoEAA 架构模式）——映射器：在"对象形态"与"平铺行形态"之间折起/展开
 * <p>
 * 职责：承担两种形态的互转——toRow 保存时把 Address 对象"展开"成一行里的几列
 * （province/city/street），fromRow 查询时把几列"折起"回一个 Address 对象。
 * <p>
 * 角色：数据映射器（Data Mapper）——嵌入值模式的桥梁，领域层与存储层只见它、不见彼此。
 * <p>
 * 类结构：提供 toRow(User) 与 fromRow(Map) 两个方法；本模块中由
 * EmbeddedValueDemo 调用它完成"保存→平铺"与"查询→还原"的全流程。
 * <p>
 * 设计思路：平铺规则（展开成哪几列、列名叫什么）集中写在本类一处；
 * 领域对象不用学存储知识，存储行也不用懂领域概念——两边脏活都由映射器干，
 * 换字段名/加字段只改本类。
 * <p>
 * 适用场景：任何"对象↔数据库行/JSON 字段"的转换；对照 MyBatis 的 ResultMap、
 * JPA 的 @Embeddable 嵌入映射、Jackson 把嵌套 JSON 对象序列化成一串字段的用法。
 * <p>
 * 通俗理解：快递打包员——发件时把"地址"这个整体拆成省/市/街道三栏填在单子上（展开），
 * 收件时又把三栏拼回一个地址找路（折起），拆拼规则只有他一个人知道。
 */
public class UserMapper {

    /**
     * 保存方向：把领域对象"展开"成数据库行（Address 平铺成几列）
     * 为什么用 LinkedHashMap：保证列顺序稳定，打印输出与真实表的列序一致。
     *
     * @param user 领域层的用户实体（含 Address 对象）
     * @return 平铺后的行数据（列名→值）：一张表 5 列，没有独立的 address 表
     */
    public Map<String, Object> toRow(User user) {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("id", user.getId());
        row.put("name", user.getName());
        // 关键一步：Address 对象被"展开"成三列——存储层看不到对象，只有平铺字段
        Address address = user.getAddress();
        row.put("province", address.getProvince());
        row.put("city", address.getCity());
        row.put("street", address.getStreet());
        return row;
    }

    /**
     * 查询方向：把数据库行"折起"还原成领域对象（几列组装回 Address 对象）
     *
     * @param row 平铺的行数据（来自数据库）
     * @param String 行数据 Map 的键类型为 String（即列名都是字符串）
     * @return 还原后的用户实体（Address 重新成为一个整体对象）
     */
    public User fromRow(Map<String, Object> row) {
        int id = ((Number) row.get("id")).intValue();
        String name = String.valueOf(row.get("name"));
        // 关键一步：三列被"折起"回一个 Address 对象——领域层看不到列，只有对象
        Address address = new Address(
                String.valueOf(row.get("province")),
                String.valueOf(row.get("city")),
                String.valueOf(row.get("street")));
        return new User(id, name, address);
    }
}
