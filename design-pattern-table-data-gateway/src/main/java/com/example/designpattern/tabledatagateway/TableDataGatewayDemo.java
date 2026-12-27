package com.example.designpattern.tabledatagateway;

import java.util.HashMap;
import java.util.Map;

/**
 * 【表数据网关模式】(Table Data Gateway,数据访问类)——演示客户端:全 CRUD 走网关,并与 Data Mapper 变体对比
 * 角色:客户端(Client)——只与网关/映射器打交道,不见任何"SQL"
 * 类结构:用 UserTableGateway 演示插入/查询/更新/删除(行数据 = Map);
 *         再用 UserMapper(Data Mapper 变体)演示行数据翻译成类型化实体。
 * 设计思路:验收表数据网关的三个核心特性——(1) 每表一个网关,SQL 集中管理;
 *         (2) 行数据用 Map 表达,网关不映射实体;(3) 与 Data Mapper 对比:网关轻量无类型,
 *         Mapper 多一层映射但类型安全;与 Active Record 对比:网关让 Domain 层独立。
 * 适用场景:教学演示;真实对照 Spring JdbcTemplate 的每表 DAO。
 * 通俗理解:演示就是"去银行的专用服务窗口办事"——存钱、查单、改信息、销户全在窗口办,
 *         拿到手的是单据(Map);换个有翻译员的窗口,还能把单据誊成打印表格(实体)。
 */
public class TableDataGatewayDemo {

    /**
     * 程序入口:演示网关全 CRUD 与 Data Mapper 对比
     * @param args 命令行参数(本演示不使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 表数据网关模式(Table Data Gateway)演示 ==========");

        // 1. 全 CRUD 走网关:插入三行,业务代码不见 SQL,只见窗口
        //    演示特征:SQL 全部封装在网关里,调用方只传行数据(Map),存取细节被集中管理
        System.out.println("--- 第 1 步:全 CRUD 都走网关——业务代码不见 SQL,只见窗口 ---");
        UserTableGateway gateway = new UserTableGateway();
        Map<String, Object> row1 = new HashMap<String, Object>();
        row1.put(UserTableGateway.COL_NAME, "张三");
        row1.put(UserTableGateway.COL_AGE, 20);
        Map<String, Object> row2 = new HashMap<String, Object>();
        row2.put(UserTableGateway.COL_NAME, "李四");
        row2.put(UserTableGateway.COL_AGE, 30);
        Map<String, Object> row3 = new HashMap<String, Object>();
        row3.put(UserTableGateway.COL_NAME, "王五");
        row3.put(UserTableGateway.COL_AGE, 40);
        System.out.println("  插入 3 行: " + gateway.insert(row1));
        System.out.println("            " + gateway.insert(row2));
        System.out.println("            " + gateway.insert(row3));
        System.out.println();

        // 2. findAll 查全表:行数据 = Map<String,Object>
        //    演示特征:网关层用行数据表达,不映射实体——与 Data Mapper 的核心区别
        System.out.println("--- 第 2 步:findAll 查全表(行数据 = Map<String,Object>) ---");
        for (Map<String, Object> row : gateway.findAll()) {
            System.out.println("  " + row);
        }
        System.out.println();

        // 3. findById 查一行,并演示裸 Map 行数据的类型不安全性
        //    演示特征:Map 取值要强转、列名写错编译期发现不了——这正是 Data Mapper 要解决的问题
        System.out.println("--- 第 3 步:findById 查一行,并演示裸 Map 行数据的类型不安全性 ---");
        Map<String, Object> liSi = gateway.findById(2);
        System.out.println("  id=2 的行: " + liSi);
        System.out.println("  行数据取值要强转: 年龄 = " + (Integer) liSi.get(UserTableGateway.COL_AGE));
        System.out.println("  列名写错成 \"naem\" 会怎样? 取到 null: " + liSi.get("naem") + "(编译期发现不了,运行期才踩坑)");
        System.out.println();

        // 4. update 改一行
        //    演示特征:更新也只走网关,SQL 细节对外不可见
        System.out.println("--- 第 4 步:update 改一行 ---");
        Map<String, Object> updateRow = new HashMap<String, Object>();
        updateRow.put(UserTableGateway.COL_ID, 2);
        updateRow.put(UserTableGateway.COL_AGE, 31);
        gateway.update(updateRow);
        System.out.println("  改后 id=2 的行: " + gateway.findById(2));
        System.out.println();

        // 5. delete 删一行
        //    演示特征:删除同样封装在网关窗口里
        System.out.println("--- 第 5 步:delete 删一行 ---");
        gateway.delete(3);
        System.out.println("  删 id=3 后全表剩 " + gateway.findAll().size() + " 行: " + gateway.findAll());
        System.out.println();

        // 6. 变体二(Data Mapper):把行数据翻译成类型化实体
        //    演示特征:Mapper 复用网关取行、负责翻译;实体字段有类型、有 getter——类型安全
        System.out.println("--- 第 6 步:变体二(Data Mapper)——把行数据翻译成类型化实体 ---");
        UserMapper mapper = new UserMapper(gateway);
        UserEntity entity = mapper.findEntityById(1);
        System.out.println("  实体对象: " + entity);
        System.out.println("  实体字段有类型: entity.getId()=" + entity.getId() + ", entity.getAge()=" + entity.getAge());
        System.out.println("  对比: 网关返回裸 Map(轻量、无类型),Mapper 返回实体(类型安全、多一层映射)");
        System.out.println();

        // 7. 总结与真实框架对照
        //    演示特征:模式价值一句话——每表一个网关,SQL 集中管理;网关不映射实体,Domain 层独立
        System.out.println("--- 第 7 步:总结与真实框架对照 ---");
        System.out.println("  表数据网关 = 每表一个'专用服务窗口',SQL 集中管理,Domain 层独立(不映射实体)");
        System.out.println("  与 Data Mapper 对比: 网关返回行数据,Mapper 多一层翻译返回实体对象");
        System.out.println("  与 Active Record 对比: AR 把存取塞进实体类,网关则让实体与表结构解耦");
        System.out.println("  Spring JdbcTemplate 的每表 DAO(每个 DAO 管一张表的 SQL)就是表数据网关实践");

        System.out.println("==================================================");
    }
}
