package com.example.designpattern.metadatamapping;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——列映射注解:把"实体字段名 → 数据库列名"的对照规则贴在字段上
 * 角色:映射元数据(Metadata)——本模式三大角色之一;它不干活,只声明规则,真正干活的是读它的映射器。
 * 类结构:@Target(ElementType.FIELD) 限定只能标在字段上;@Retention(RetentionPolicy.RUNTIME)
 *         保证运行期仍可被读取(反射,白话:程序运行中动态读取类结构的能力,需要它才能看见注解);
 *         value() 返回该字段对应的数据库列名;被 User/Product 实体的字段标注。
 * 设计思路:把"映射规则"从代码里搬进元数据(注解/XML/配置表,白话:描述"数据怎么对应数据"的规则数据)——
 *         映射器不再为每个实体各写一套 if-else 硬编码,而是读元数据通用处理;
 *         新增实体只需贴标签,映射器一行不改(开闭原则:对扩展开放、对修改关闭)。
 * 适用场景:正是 Hibernate 的 @Column(name="user_name")、MyBatis 注解 @Results/@Result(column=...) 的原理;
 *         JPA 的 @Table/@Id、Jackson 的 @JsonProperty 都是"元数据驱动映射"的同类。
 * 通俗理解:自动挡汽车挡位表——驾驶员(映射器)不需要背下每个挡位(字段)的细节,
 *         看挡位表(元数据)就知道怎么自动换挡(映射);换一辆车(新实体),表上贴好标签照样能开。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ColumnMapping {

    /**
     * 该字段对应的数据库列名(元数据的核心内容)
     * @return 数据库列名,如 "user_name"
     */
    String value();
}
