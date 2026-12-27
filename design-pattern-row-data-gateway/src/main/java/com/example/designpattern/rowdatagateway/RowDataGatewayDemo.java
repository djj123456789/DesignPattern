package com.example.designpattern.rowdatagateway;

/**
 * 【行数据网关模式】(Row Data Gateway,数据访问类)——演示客户端:每行一对象存取,并与 Active Record 变体对比
 * 角色:客户端(Client)——使用行对象完成存取,业务判断放在网关之外
 * 类结构:用 User(行数据网关)演示新增/读取/修改回写/删除;展示"业务逻辑写在网关外";
 *         再用 ActiveRecordUser(Active Record 变体)对比存取与业务混装的做法。
 * 设计思路:验收行数据网关的三个核心特性——(1) 每个实例对应一行,对象字段即列;
 *         (2) 对象自带存取(save/delete/findById);(3) 网关里没有业务逻辑——
 *         与 Active Record 对比(AR 把业务塞进实体),与 Table Data Gateway 对比
 *         (前者每表一网关返回行数据,后者每行一对象)。
 * 适用场景:教学演示;真实对照 MyBatis 生成的基础 mapper 实体。
 * 通俗理解:演示就是"拿着记录卡片去柜台办事"——每张卡片(行对象)自带存取服务,
 *         但卡片上没有任何业务条款;业务规则由外部部门(服务层)说了算。
 */
public class RowDataGatewayDemo {

    /**
     * 程序入口:演示行对象存取、无业务逻辑特性与 Active Record 对比
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 行数据网关模式(Row Data Gateway)演示 ==========");

        // 1. 每行数据一个对象:create 新增行并返回行对象
        //    演示特征:每个实例对应 user 表一行,对象字段(id/name/age)即行里的列
        System.out.println("--- 第 1 步:每行数据一个对象——create 新增行并返回行对象 ---");
        User zhang = User.create("张三", 20);
        User li = User.create("李四", 16);
        User wang = User.create("王五", 30);
        System.out.println("  " + zhang);
        System.out.println("  " + li);
        System.out.println("  " + wang);
        System.out.println();

        // 2. findById 取行对象,改字段后 save() 写回
        //    演示特征:对象自带存取——字段修改在内存里进行,save() 一步写回表中对应行
        System.out.println("--- 第 2 步:findById 取行对象,改字段后 save() 写回 ---");
        User loaded = User.findById(2);
        loaded.setName("李四(改名)");
        loaded.setAge(17);
        boolean saved = loaded.save();
        System.out.println("  save 结果: " + saved + ",再读 id=2: " + User.findById(2) + "(对象自带存取)");
        System.out.println();

        // 3. delete() 删除行
        //    演示特征:对象自带删除;行删除后再 save 写不回去
        System.out.println("--- 第 3 步:delete() 删除行 ---");
        boolean deleted = wang.delete();
        System.out.println("  删除 id=3 结果: " + deleted + ",再读 id=3: " + User.findById(3));
        System.out.println("  对已删除的行对象再 save(): " + wang.save() + "(行已不存在,写不回去)");
        System.out.println();

        // 4. 行数据网关只有存取,没有业务逻辑
        //    演示特征:业务判断(是否成年)写在网关外部(服务层),网关本身不含任何业务规则
        System.out.println("--- 第 4 步:行数据网关只有存取,没有业务逻辑 ---");
        System.out.println("  " + loaded.getName() + " 是否成年? " + (loaded.getAge() >= 18) + " ← 业务判断写在网关外部(服务层)");
        System.out.println("  网关只提供 id/name/age 字段与 create/save/delete/findById,不含任何业务规则");
        System.out.println();

        // 5. 变体二(Active Record):存取与业务逻辑混在同一个类里
        //    演示特征:AR 把 isAdult/greet 业务方法塞进实体类——方便但职责纠缠
        System.out.println("--- 第 5 步:变体二(Active Record)——存取与业务逻辑混在同一个类里 ---");
        ActiveRecordUser arUser = ActiveRecordUser.create("赵六", 25);
        System.out.println("  " + arUser + ",是否成年? " + arUser.isAdult() + ",称呼: " + arUser.greet() + "(业务逻辑内嵌在实体类里)");
        arUser.setAge(12);
        arUser.save();
        System.out.println("  改小年龄后: " + ActiveRecordUser.findById(1) + ",称呼: " + arUser.greet());
        System.out.println("  对比: AR 小项目方便(一个类搞定),大项目业务与存取纠缠、难维护难测试;");
        System.out.println("  行数据网关把业务留给服务层,存取对象保持纯净");
        System.out.println();

        // 6. 三方案总结与真实框架对照
        //    演示特征:模式价值一句话——与 Active Record 对比:行数据网关只有存取没有业务逻辑;
        //    与 Table Data Gateway 对比:前者每表一网关返回行数据,后者每行一对象
        System.out.println("--- 第 6 步:三方案总结与真实框架对照 ---");
        System.out.println("  Table Data Gateway: 每表一个网关,返回行数据(Map)——SQL 集中管理");
        System.out.println("  Row Data Gateway:   每行一个对象,对象自带存取——字段有类型、有 getter/setter");
        System.out.println("  Active Record:      每行一个对象,存取+业务逻辑混装——快而乱");
        System.out.println("  MyBatis 生成的基础 mapper 实体(只有字段+getter/setter,业务在 Service 层)");
        System.out.println("  就是'行数据网关 + 业务分离'的分层实践");

        System.out.println("==================================================");
    }
}
