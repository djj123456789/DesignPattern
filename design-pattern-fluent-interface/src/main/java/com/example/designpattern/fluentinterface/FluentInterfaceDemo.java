package com.example.designpattern.fluentinterface;

/**
 * 【流式接口模式】（Fluent Interface，架构/API 风格常用模式）模式演示：
 * 用链式调用（一条语句里连续点出多个方法调用）拼装 SQL 查询与订单，展示"方法返回 this"带来的流畅代码。
 * <p>
 * 职责：作为程序入口，演示流式接口"完整一条链、链中途按需追加、流式构造对象、对比旧写法"四种用法。
 * <p>
 * 角色：客户端（Client）——本演示类扮演使用流式 API 的调用方角色。
 * <p>
 * 类结构：本类用链式语句驱动 SqlQuery 与 OrderBuilder，
 * 中间不出现任何临时变量（除"按需追加"场景外），
 * 直观展示流式接口"一条语句走完整个配置过程"的写法。
 * <p>
 * 设计思路：先演示"完整一条链"的标准写法；
 * 再演示"链条中途停下、按运行时条件追加"的进阶玩法；
 * 随后演示同一技巧在"订单构造器"场景的用法；
 * 最后与"不用流式接口"的旧写法（逐个 set 的多行样板）对比，突出可读性优势。
 * <p>
 * 适用场景：理解 jOOQ/QueryDSL、Lombok @Builder、AssertJ 等流式 API 的入门演示。
 * <p>
 * 通俗理解：现场点餐——一条龙点完直接下单（完整链）；
 * 或者先点一份基础套餐，看心情决定要不要加料（链中途按需追加）；
 * 最后对比以前"每点一样菜就换一张纸写一行"的笨办法（旧写法）。
 * <p>
 * 运行方式：java com.example.designpattern.fluentinterface.FluentInterfaceDemo
 */
public class FluentInterfaceDemo {

    /**
     * 程序入口：分四步演示流式接口的完整链、链中途按需追加、流式构造订单与旧写法对比。
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 流式接口（Fluent Interface）演示 ==========");

        // 1. 完整一条链：演示"配置方法返回 this"的核心技巧——select/from/where/orderBy/build 一路点下去，
        //    中途没有任何临时变量，整条语句读起来像一句话
        System.out.println("[1. 一条链拼出完整 SQL]");
        String sql = new SqlQuery()
                .select("id", "name")
                .from("users")
                .where("age > 18")
                .where("city = '北京'")
                .orderBy("id DESC")
                .build();
        System.out.println("  " + sql);

        // 2. 链中途按需追加：演示流式中间状态可"按运行时条件继续拼"的特性——
        //    先拼好公共部分，再根据运行时开关（如登录用户权限）决定是否追加过滤条件
        System.out.println("[2. 链中途按需追加（先拼公共部分，再按条件追加）]");
        boolean onlyAdult = true;                                // 模拟运行时开关：是否只查成年人
        SqlQuery query = new SqlQuery().select("id", "name").from("users");
        if (onlyAdult) {
            query.where("age >= 18");                            // 条件成立才追加过滤条件
        }
        System.out.println("  " + query.build());

        // 3. 流式构造订单：演示同一技巧在"订单构造器"场景的用法——一次链式调用完成四个配置项
        System.out.println("[3. 链式构造一份订单]");
        Order order = new OrderBuilder()
                .item("T 恤")
                .quantity(2)
                .address("上海市浦东新区")
                .remark("加急")
                .build();
        System.out.println("  " + order);

        // 4. 对比旧写法：演示流式接口相比"逐个 set 的样板代码"在可读性上的优势——
        //    结果完全一样，但旧写法多了 4 行赋值语句和 1 个不必要的方法名变量
        System.out.println("[4. 对比：旧写法（逐个 set）]");
        OrderBuilder oldStyle = new OrderBuilder();
        oldStyle.item("T 恤");
        oldStyle.quantity(2);
        oldStyle.address("上海市浦东新区");
        oldStyle.remark("加急");
        Order orderOldStyle = oldStyle.build();
        System.out.println("  旧写法结果（一样但多 4 行赋值样板）：" + orderOldStyle);

        System.out.println("==================================================");
    }
}
