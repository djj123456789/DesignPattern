package com.example.designpattern.metadatamapping;

import java.util.Map;

/**
 * 【元数据映射模式】(Metadata Mapping,PoEAA 架构类)——演示客户端:一个通用映射器服务 User/Product 两个实体
 * 角色:客户端(Client)——组装映射器、实体与模拟库,走完"实体→行→库→行→实体"的完整往返。
 * 类结构:创建 MetadataMapper(通用映射器)与 MockDatabase(模拟库),依次演示:User 转行、
 *         保存落库、查回还原、Product 复用同一映射器、手写映射器变体对比、真实框架对照总结。
 * 设计思路:演示围绕一条主线——映射规则放元数据(注解/配置),映射逻辑通用化;
 *         用两个字段结构完全不同的实体证明映射器"零改动复用",再用手写映射器对照出元数据方案的红利。
 * 适用场景:教学演示,直观观察"字段名与列名不一致"时注解如何驱动自动映射。
 * 运行方式:java com.example.designpattern.metadatamapping.MetadataMappingDemo
 * 通俗理解:自动挡汽车——驾驶员(映射器)不需要知道每个挡位(字段)细节,看挡位表(元数据)自动换挡(映射),
 *         换车(新实体)贴好标签也能开。
 */
public class MetadataMappingDemo {

    /**
     * 程序入口:分 6 步演示元数据驱动的实体-行双向映射与两种实现变体
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 元数据映射模式（Metadata Mapping）演示 ==========");
        System.out.println("场景:自动档汽车——驾驶员(映射器)看挡位表(元数据)自动换挡(映射),换车(新实体)也能开\n");

        // 1. 准备通用映射器与模拟库
        //    演示特征:映射器只 new 一次,后续 User/Product 全靠它——"映射逻辑通用化"的前提
        MetadataMapper mapper = new MetadataMapper();
        MockDatabase db = new MockDatabase();

        // 2. User 实体 → 行数据:字段名(name)与列名(user_name)不一致,靠注解自动对照
        //    演示特征:映射规则来自字段上的 @ColumnMapping 注解(元数据),映射器里没有任何 User 专属代码
        System.out.println("[1. User 实体转行数据(toRow)]");
        User user = new User(1, "张三", 30, "爱吃辣");
        Map<String, Object> userRow = mapper.toRow(user);
        System.out.println("  实体字段 id/name/age/remark → 行数据(列名→值):" + userRow);
        System.out.println("  注意列名 user_id/user_name/user_age 与字段名不同,remark 无注解兜底用字段名");

        // 3. 保存到模拟库:INSERT 语句用的就是映射后的列名
        //    演示特征:列名对照在入库时自动生效,业务代码不用手拼 SQL 列名
        System.out.println("\n[2. 保存 User 到模拟库]");
        db.insert(userRow);

        // 4. 查回行并还原实体:fromRow 按同一套元数据反向映射,拿到与原来等价的 User
        //    演示特征:实体 → 行 → 实体 往返无损,双向转换共用同一份元数据(注解)
        System.out.println("\n[3. 从库查回并还原成 User 实体(fromRow)]");
        User restored = mapper.fromRow(User.class, db.findLast());
        System.out.println("  还原出的实体:" + restored);
        System.out.println("  往返映射字段值一致?" + user.toString().equals(restored.toString()));

        // 5. 第二个实体 Product 复用同一映射器:映射器一行不改,贴好注解即可用
        //    演示特征:开闭原则(对扩展开放、对修改关闭)——新增实体只加注解,通用映射逻辑零改动
        System.out.println("\n[4. Product 实体复用同一映射器(零改动)]");
        Product product = new Product(10086L, "机械键盘", 399.0);
        Map<String, Object> productRow = mapper.toRow(product);
        db.insert(productRow);
        Product restoredProduct = mapper.fromRow(Product.class, db.findLast());
        System.out.println("  Product 行数据:" + productRow);
        System.out.println("  还原出的 Product:" + restoredProduct);
        System.out.println("  对照:字段类型 long/double 与 User 的 int 不同,同一映射器照样正确处理");

        // 6. 变体对比:手写映射器 ManualUserMapper——映射规则硬编码在代码里
        //    演示特征:同样能完成 User 映射,但对照规则写死在逐行代码里;
        //    每新增一个实体(如 Product)就要整套重写,实体一多就是复制粘贴地狱
        System.out.println("\n[5. 变体对比:手写映射器(硬编码对照)]");
        ManualUserMapper manual = new ManualUserMapper();
        Map<String, Object> manualRow = manual.toRow(user);
        System.out.println("  手写映射器结果:" + manualRow + "(与元数据映射器结果一致)");
        System.out.println("  差别:手写版改列名要改代码,元数据版改注解即可;");
        System.out.println("        新增实体时手写版要整套重写,元数据版零改动");

        // 7. 总结与真实框架对照
        //    演示特征:收束全篇——映射规则放元数据(注解/配置),映射逻辑通用化
        System.out.println("\n[6. 总结]");
        System.out.println("  元数据映射把'字段-列'对照规则放进注解/XML(元数据),映射逻辑通用化;");
        System.out.println("  真实框架对照:Hibernate @Column(name=\"user_name\") 正是本演示注解的原型;");
        System.out.println("              MyBatis 的 XML resultMap/注解 @Results 同样以元数据描述字段与列的对照;");
        System.out.println("              Jackson 的 @JsonProperty(JSON 字段改名)也是同一思想。");
        System.out.println("\n==================================================");
    }
}
