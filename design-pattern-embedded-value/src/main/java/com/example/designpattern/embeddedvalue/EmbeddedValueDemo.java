package com.example.designpattern.embeddedvalue;

import java.util.Map;

/**
 * 【嵌入值模式】（Embedded Value，PoEAA 架构模式）模式演示：
 * 领域层创建带 Address 对象的 User → 保存时映射器把 Address 平铺成几列落库 →
 * 查询时映射器把几列折起还原成 Address 对象，验证领域对象与存储行两种形态往返一致。
 * <p>
 * 职责：作为程序入口，演示嵌入值"领域层是对象、存储层是平铺字段、映射器负责折起/展开"的核心机制。
 * <p>
 * 角色：客户端（Client）——扮演"保存/查询用户"的业务程序。
 * <p>
 * 类结构：本类创建 User/Address → 调 UserMapper.toRow 平铺 → MockDatabase 入库 →
 * selectById 取行 → UserMapper.fromRow 还原 → 比对地址是否按值相等。
 * <p>
 * 设计思路：演示走完"对象 → 行 → 库 → 行 → 对象"的完整往返（round-trip），
 * 每一步都打印中间形态，让读者亲眼看到 Address 对象在存储边界被展开、在领域边界被折起。
 * <p>
 * 适用场景：理解 ORM 嵌入映射的入门演示；对照 Hibernate @Embeddable、JSON 嵌套对象落库。
 * <p>
 * 通俗理解：寄快递的完整流程——你交给快递员一个"地址"（对象），他拆成省/市/街道填单（平铺落库），
 * 收件时对方再把三栏拼回地址找路（折起还原），拆拼规则都出自同一位打包员（映射器）。
 * <p>
 * 运行方式：java com.example.designpattern.embeddedvalue.EmbeddedValueDemo
 */
public class EmbeddedValueDemo {

    /**
     * 程序入口：演示领域对象创建、平铺落库、折起还原、往返一致性验证四个环节
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 嵌入值（Embedded Value）演示 ==========");

        // 1. 领域层创建实体：User 组合 Address 对象
        //    演示特征：领域视角下地址是一个完整的对象（省/市/街道是对象的属性，不是三个散字段）
        System.out.println("[1. 领域层创建实体（地址是一个对象）]");
        User user = new User(101, "张三", new Address("广东省", "深圳市", "科技园路 1 号"));
        System.out.println("  领域对象：" + user);

        // 2. 保存：toRow 把 Address 平铺成几列
        //    演示特征：映射器把 Address 对象"展开"成 province/city/street 三列——
        //    存储层只有一张 user 表，没有独立的 address 表
        System.out.println("\n[2. 保存：toRow 把 Address 平铺成数据库行]");
        UserMapper mapper = new UserMapper();
        Map<String, Object> row = mapper.toRow(user);
        System.out.println("  平铺后的行（一张表 5 列，无独立地址表）：");
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            System.out.println("    " + entry.getKey() + " = " + entry.getValue());
        }

        // 3. 入库
        //    演示特征：存储层只认"行"，落库的就是第 2 步平铺出来的字段——对象形态在存储边界消失
        System.out.println("\n[3. 保存到模拟数据库（只有 user 表）]");
        MockDatabase database = new MockDatabase();
        database.insert(101, row);
        System.out.println("  已 INSERT 到 user 表，主键 id = 101");

        // 4. 查询：fromRow 把几列折起还原 Address
        //    演示特征：查询取回的是"行"，映射器把三列"折起"回一个 Address 对象——
        //    领域层拿到的又是一个整体地址，无需自己拼字符串
        System.out.println("\n[4. 查询：取出行并折起还原 Address 对象]");
        Map<String, Object> loadedRow = database.selectById(101);
        User restored = mapper.fromRow(loadedRow);
        System.out.println("  还原后的领域对象：" + restored);

        // 5. 验证往返一致：还原出的 Address 与原 Address 按值相等
        //    演示特征：值对象按"值"比较——省市区全对得上即视为同一地址，证明展开/折起无损
        System.out.println("\n[5. 验证往返一致（按值比较地址）]");
        System.out.println("  地址还原一致？" + user.getAddress().equals(restored.getAddress()));

        // 6. 总结
        //    演示特征：领域层是对象、存储层是平铺字段，映射器负责折起/展开——
        //    两边模型解耦，转换规则集中一处
        System.out.println("\n[6. 总结]");
        System.out.println("  领域层：User 持有 Address 对象（整体概念）；存储层：user 表 5 列（平铺字段）；");
        System.out.println("  映射器：toRow 展开、fromRow 折起，转换规则只写一处；");
        System.out.println("  对照现实框架：Hibernate @Embeddable 嵌入映射、JSON 嵌套对象落库（Jackson 序列化）。");

        System.out.println("==================================================");
    }
}
