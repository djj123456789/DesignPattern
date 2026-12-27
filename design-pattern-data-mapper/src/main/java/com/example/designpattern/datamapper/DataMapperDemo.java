package com.example.designpattern.datamapper;

import java.util.Map;

/**
 * 【数据映射器】（Data Mapper，架构类）——演示：实体 → 映射 → 存库 → 取库 → 映射 → 实体的完整往返
 * 角色：客户端（Client），数据映射器模式的演示入口。
 * 类结构：先以 UserMapperImpl（列名不同 + 类型转换）配合 MockDatabase 完成一次往返，
 *         再以 DirectUserMapper（列名一致）配合另一个 MockDatabase 完成第二次往返，
 *         两次往返使用同一个 User 实体类——证明实体与存储完全解耦。
 * 设计思路：演示的关键是"往返无损"——实体经两次翻译（实体→行、行→实体）后
 *         字段逐项相等，而实体类全程没有任何存储代码；
 *         第二次往返换掉存储结构（列名、类型全变），实体类一行不改，
 *         只换映射器实现——这正是数据映射器模式的核心价值。
 * 适用场景：对照 MyBatis 的 resultMap/ORM 原理——MyBatis 把本演示中的
 *         toRow/toEntity 配置化为 resultMap 与自动映射。
 * 通俗理解：就像"出国游往返"——旅客（实体）出国前由翻译译成酒店登记表（存储行）入住，
 *         回国时再由翻译把登记表译回旅客信息；去美国（变体一）和去法国（变体二）
 *         换不同的翻译（映射器），旅客始终是同一个人。
 * 运行方式：java com.example.designpattern.datamapper.DataMapperDemo
 */
public class DataMapperDemo {

    /**
     * 程序入口：按"实体→映射→存库→取库→映射→实体"演示数据映射器的往返流程
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 数据映射器（Data Mapper）演示 ==========");
        System.out.println("核心问题：实体对象怎么存进数据库，又不让实体知道数据库的存在？\n");

        // ================= 变体一：列名不同 + 类型转换 =================
        System.out.println("--- 变体一：列名不同、类型不同（UserMapperImpl 负责翻译） ---");
        // 第 1 步：新建纯实体——注意 User 里没有任何存储代码（纯 POJO，只装业务数据）
        User user = new User(1, "张三", 25);
        System.out.println("  1. 新建实体：" + user + "（实体对存储一无所知）");
        // 第 2 步：实体 → 映射 → 存储行——演示"字段名映射（id→user_id）+ 类型转换（age 的 int→String）"
        UserMapper mapper = new UserMapperImpl();
        Map<String, Object> row = mapper.toRow(user);
        System.out.println("  2. 实体经映射器翻译为存储行：" + row + "（列名已变、年龄已转成文本）");
        // 第 3 步：存储行入"库"——库里只存行数据，完全不认识 User 类
        MockDatabase database = new MockDatabase();
        database.insertRow(row);
        // 第 4 步：从"库"取回原始存储行——证明库里躺着的只是"行"，与实体毫无瓜葛
        System.out.println("  4. 从库中取出原始存储行：");
        Map<String, Object> rawRow = database.findRowById("user_id", 1);
        // 第 5 步：存储行 → 映射 → 实体——演示"反向字段名映射 + 类型转换（String→int）"
        User loaded = mapper.toEntity(rawRow);
        System.out.println("  5. 存储行经映射器翻译回实体：" + loaded);
        // 第 6 步：往返校验——字段逐项相等，证明实体与存储完全解耦且往返无损
        boolean roundTripOk = loaded.getId() == user.getId()
                && loaded.getName().equals(user.getName())
                && loaded.getAge() == user.getAge();
        System.out.println("  6. 往返校验（字段逐项相等）：" + roundTripOk + "（实体与存储完全解耦，往返无损）\n");

        // ================= 变体二：列名一致、类型一致 =================
        // 演示特征：存储结构（列名、类型）整个换掉，实体类一行不改，只换映射器实现
        System.out.println("--- 变体二：列名一致、类型一致（DirectUserMapper 简单搬运） ---");
        // 第 7 步：同一个实体，换一个映射器 + 换一个新"库"（存储结构变为 id/name/age 原生类型）
        UserMapper directMapper = new DirectUserMapper();
        MockDatabase directDatabase = new MockDatabase();
        // 第 8 步：重复"实体→行→入库→取行→实体"同一套流程——调用代码结构不变，实体类一行未改
        directDatabase.insertRow(directMapper.toRow(user));
        Map<String, Object> directRow = directDatabase.findRowById("id", 1);
        User directLoaded = directMapper.toEntity(directRow);
        boolean directRoundTripOk = directLoaded.getId() == user.getId()
                && directLoaded.getName().equals(user.getName())
                && directLoaded.getAge() == user.getAge();
        System.out.println("  8. 换存储结构后的往返校验：" + directRoundTripOk
                + "（实体 User 与数据库 MockDatabase 都一行未改，只换了映射器）\n");

        // ================= 小结 =================
        // 演示特征：映射器把"实体"与"存储"两边差异全部吸收，两边各自独立变化
        System.out.println("--- 小结 ---");
        System.out.println("  实体只管业务数据，存储只管行数据，映射器夹在中间做双向翻译；");
        System.out.println("  换数据库、换表结构，只改映射器即可——MyBatis 的 resultMap/ORM 原理正是如此。");
        System.out.println("==================================================");
    }
}
