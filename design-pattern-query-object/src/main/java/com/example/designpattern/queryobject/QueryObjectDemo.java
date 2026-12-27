package com.example.designpattern.queryobject;

import java.util.List;

/**
 * 【查询对象模式】（Query Object，架构类）——演示客户端：组合条件查询、条件复用、与规格模式对比
 * 类结构：QueryObjectDemo 扮演客户端（Client）角色，先向 UserRepository 灌入演示数据，
 *         再分别用 QueryBuilder 流式构建与直接 new Query 两种方式组装条件发起查询。
 * 设计思路：验收查询对象模式的三个核心特性——(1) 条件与查询逻辑解耦；(2) 条件可组合、可选；
 *         (3) 同一个查询对象可复用、可传递、可自我描述。
 * 适用场景：教学演示，直观对比"组合条件查询"与"单条件查询"、流式构建与直接构造两种写法。
 * 运行方式：java com.example.designpattern.queryobject.QueryObjectDemo
 * 通俗理解：演示就像人事档案室的一次真实筛选——开一张组合条件单（姓名带张、年龄 20~40、北京），
 *         档案室照单挑人；之后同一张单子还能换个档案室（换数据）再用，
 *         或者换张简单的单子（只按城市）再挑一轮。
 */
public class QueryObjectDemo {

    /**
     * 程序入口：演示查询对象模式的组合条件、条件复用与两种组装变体
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 查询对象模式（Query Object）演示 ==========");

        // 1. 准备内存数据：向仓库灌入 6 个用户（模拟数据库里的用户表）
        //    演示特征：仓库只负责"存数据和按查询对象筛选"，数据与条件互不耦合
        UserRepository repository = new UserRepository();
        repository.add(new User(1, "张三", 25, "北京"));
        repository.add(new User(2, "李四", 45, "上海"));
        repository.add(new User(3, "张小三", 30, "北京"));
        repository.add(new User(4, "王五", 62, "广州"));
        repository.add(new User(5, "张飞", 35, "北京"));
        repository.add(new User(6, "赵六", 18, "上海"));
        System.out.println("仓库中共有 " + repository.findAll().size() + " 个用户\n");

        // 2. 流式构建组合条件：姓名包含"张" + 年龄 20~40 + 城市北京
        //    演示特征：构建器每个方法名"会说话"（whereNameContains/minAge/maxAge/inCity），
        //    链式调用（流式接口）读起来就是一句话，且条件想设几个设几个（可选）
        System.out.println("--- 第 2 步：流式构建组合条件查询 ---");
        Query query1 = new QueryBuilder()
                .whereNameContains("张")
                .minAge(20)
                .maxAge(40)
                .inCity("北京")
                .build();
        System.out.println("发起查询：" + query1.describe());
        printUsers("命中结果", repository.find(query1));
        System.out.println();

        // 3. 条件可复用：同一个查询对象换一批数据（新仓库）再查
        //    演示特征：查询对象封装的是"条件"本身，与"查谁的数据"无关——
        //    同一张条件单可以拿去任何一份数据上反复使用
        System.out.println("--- 第 3 步：同一个查询对象对第二份数据复用 ---");
        UserRepository anotherRepository = new UserRepository();
        anotherRepository.add(new User(7, "张亮", 28, "北京"));
        anotherRepository.add(new User(8, "刘洋", 33, "深圳"));
        System.out.println("复用同一个查询对象：" + query1.describe());
        printUsers("新仓库命中结果", anotherRepository.find(query1));
        System.out.println();

        // 4. 单条件查询：只按城市筛选（未设置的条件自动放行）
        //    演示特征：查询对象里没设置的条件一律不参与判断——同一个 matches 逻辑
        //    能同时支持"四个条件全上"和"只查一个条件"，不需要写两套筛选代码
        System.out.println("--- 第 4 步：只按单个条件查询（城市=上海） ---");
        Query query2 = new QueryBuilder().inCity("上海").build();
        System.out.println("发起查询：" + query2.describe());
        printUsers("命中结果", repository.find(query2));
        System.out.println();

        // 5. 变体对比：直接 new Query 构造（不用构建器）
        //    演示特征：两种组装方式产出的 Query 完全等价——构建器赢在"可读性与可选参数"，
        //    直接构造赢在"短"。这正是查询对象与构建器解耦的好处：条件对象的产生方式可以自由换
        System.out.println("--- 第 5 步：变体对比——直接构造 Query（不用构建器） ---");
        Query query3 = new Query(null, 45, -1, null); // 参数顺序：姓名包含、最小年龄、最大年龄、城市
        System.out.println("直接构造：" + query3.describe() + "（看得出 45 是哪个参数吗？这就是构建器存在的意义）");
        printUsers("命中结果", repository.find(query3));
        System.out.println();

        // 6. 与规格（Specification）模式对比（仅注释讲解）：
        //    查询对象 = 结构化条件：条件的"值"集中放在一个对象里，适合"表单筛选"式查询；
        //    规格模式 = 布尔组合：把"姓名是张三""价格小于 100"等小条件用 and/or/not 拼接，
        //    擅长表达复杂的逻辑组合；两者可以配合——查询对象的每个字段内部再用规格判断。
        System.out.println("--- 第 6 步：对比 Specification —— 查询对象管'条件值'，规格管'条件逻辑组合' ---");

        System.out.println("==================================================");
    }

    /**
     * 打印查询命中结果（教学演示用的统一输出格式）
     * @param title 结果标题（如"命中结果"）
     * @param users 命中的用户列表
     */
    private static void printUsers(String title, List<User> users) {
        System.out.println("  " + title + "（共 " + users.size() + " 人）：");
        for (User user : users) {
            System.out.println("    id=" + user.getId() + "，姓名=" + user.getName()
                    + "，年龄=" + user.getAge() + "，城市=" + user.getCity());
        }
    }
}
