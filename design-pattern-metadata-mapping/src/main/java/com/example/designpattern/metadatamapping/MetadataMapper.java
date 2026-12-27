package com.example.designpattern.metadatamapping;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——通用元数据映射器:读注解完成"实体 ↔ 行数据"双向转换
 * 角色:映射器(Mapper)——本模式核心角色;元数据(ColumnMapping)只声明规则,本类负责执行规则。
 * 类结构:toRow(Object entity) 实体→行(列名取注解 value,无注解兜底用字段名);
 *         fromRow(Class, Map) 行→实体(按同样规则把值写回字段);全程只依赖反射,不认识任何具体实体类。
 * 设计思路:映射规则(哪个字段对应哪列)放进元数据,映射逻辑(怎么读注解、怎么赋值)通用化——
 *         新增实体只需贴标签,与手写映射器 ManualUserMapper 形成对比:硬编码 vs 元数据驱动。
 *         无注解字段兜底用字段名当列名,与 Hibernate 默认命名策略(白话:不写 @Column 时自动把 name 映射成 name 列)一致。
 * 适用场景:Hibernate 读到 @Column 注解后生成 SQL 列名、MyBatis 按 XML resultMap 填字段值,
 *         都是"元数据驱动映射"的工程实现;Jackson 序列化时读 @JsonProperty 同理。
 * 通俗理解:自动挡换挡逻辑本身——不管什么车,司机都是"看挡位表 → 挂对应挡"同一套动作;
 *         挡位表(元数据)可以换,换挡动作(映射逻辑)永远不变。
 */
public class MetadataMapper {

    /**
     * 实体 → 行数据:把实体每个字段的值放进 Map,键=映射后的数据库列名
     * 说明:用 LinkedHashMap 保持字段声明顺序,演示输出稳定可读
     * @param entity 任意标注了 @ColumnMapping 的实体对象
     * @return 行数据(列名 → 值),可直接交给 MockDatabase 保存
     */
    public Map<String, Object> toRow(Object entity) {
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        Field[] fields = entity.getClass().getDeclaredFields(); // 反射:拿到实体声明的全部字段(含 private)
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue; // static 字段属于类、不属于"这一行数据",跳过
            }
            String columnName = columnNameOf(field); // 核心:列名来自元数据(注解),而不是写死的对照表
            Object value = readFieldValue(field, entity);
            row.put(columnName, value);
        }
        return row;
    }

    /**
     * 行数据 → 实体:按列名把行里的值写回实体字段(与 toRow 互为逆操作)
     * @param clazz 目标实体类
     * @param row 数据库行(列名 → 值)
     * @param String 行数据 Map 的键类型为 String(即列名都是字符串)
     * @param <T> 实体类型
     * @return 填充好字段值的新实体实例
     */
    public <T> T fromRow(Class<T> clazz, Map<String, Object> row) {
        try {
            T entity = clazz.newInstance(); // 反射创建实例(无参构造,白话:不传参数就能 new 出来的构造器)
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                String columnName = columnNameOf(field);
                if (row.containsKey(columnName)) { // 行里没有该列时跳过,字段保持默认值(真实框架一般报错或给默认)
                    writeFieldValue(field, entity, row.get(columnName));
                }
            }
            return entity;
        } catch (InstantiationException e) {
            throw new IllegalArgumentException("实体类 " + clazz.getName() + " 需要无参构造器才能反射创建", e);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("无法访问实体字段(构造器/字段不可访问)", e);
        }
    }

    /**
     * 读字段上的列名元数据:有 @ColumnMapping 注解取 value(),没有则兜底用字段名本身
     * 职责:这是"元数据驱动"的落地点——映射规则不在代码里,在注解上
     * @param field 实体字段
     * @return 该字段对应的数据库列名
     */
    private String columnNameOf(Field field) {
        ColumnMapping mapping = field.getAnnotation(ColumnMapping.class);
        if (mapping != null) {
            return mapping.value(); // 注解存在:列名以元数据为准
        }
        return field.getName(); // 兜底规则:无注解的字段,字段名即列名(对照 Hibernate 默认命名策略)
    }

    /**
     * 读字段值:反射读 private 字段需要先放开访问权限
     * @param field 要读的字段
     * @param entity 实体对象
     * @return 字段当前值
     */
    private Object readFieldValue(Field field, Object entity) {
        try {
            field.setAccessible(true); // 放开 private 访问限制(白话:拿到读私有字段的钥匙),框架反射映射的标准动作
            return field.get(entity);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("无法读取字段 " + field.getName(), e);
        }
    }

    /**
     * 写字段值:反射写 private 字段,同样需要先放开访问权限
     * 说明:Field.set 自动处理基本类型拆箱(Integer → int),教学演示可直接依赖;
     *      真实框架还需处理 ResultSet 到目标类型的显式转换
     * @param field 要写入的字段
     * @param entity 实体对象
     * @param value 要写入的值(来自行数据)
     */
    private void writeFieldValue(Field field, Object entity, Object value) {
        try {
            field.setAccessible(true);
            field.set(entity, value);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("无法写入字段 " + field.getName(), e);
        }
    }
}
