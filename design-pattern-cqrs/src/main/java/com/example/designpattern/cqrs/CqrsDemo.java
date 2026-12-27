package com.example.designpattern.cqrs;

import java.util.List;

/**
 * 【命令查询职责分离模式】（CQRS，架构类）——演示客户端：写走命令侧、读走查询侧，两侧模型结构不同
 * 类结构：CqrsDemo 扮演客户端（Client）角色，组装写/读仓库与命令/查询服务；
 *         全程不直接接触仓库，写操作一律走命令服务、读操作一律走查询服务。
 * 设计思路：验收 CQRS 的三个核心特性——(1) 命令与查询职责分离（改数据的入口和查数据的入口分开）；
 *         (2) 读写两侧模型结构不同（写侧存年龄、读侧存年龄段）；
 *         (3) 命令成功后读侧投影同步刷新（演示用同步，真实系统事件异步）。
 * 适用场景：教学演示，直观对比"改数据"与"查数据"两条通道的模型差异。
 * 运行方式：java com.example.designpattern.cqrs.CqrsDemo
 * 通俗理解：演示就是仓库的一天——入库管理员（命令服务）收了两件货并挂好展示牌，
 *         顾客（查询服务）从展示区按"老年人专区"找货，一眼命中；
 *         管理员改了一件货的档案（改年龄），展示牌（投影）也跟着换区摆放。
 */
public class CqrsDemo {

    /**
     * 程序入口：演示命令与查询分离、读写模型不同、投影同步刷新
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 命令查询职责分离模式（CQRS）演示 ==========");

        // 1. 组装：写仓库、读仓库分别创建，再注入命令服务与查询服务
        //    演示特征：写库与读库是两个独立存储（真实系统里可能是 MySQL 与 Elasticsearch），
        //    改数据与查数据从入口上就分道扬镳
        UserWriteRepository writeRepository = new UserWriteRepository();
        UserReadRepository readRepository = new UserReadRepository();
        UserCommandService commandService = new UserCommandService(writeRepository, readRepository);
        UserQueryService queryService = new UserQueryService(readRepository);
        System.out.println("已组装：命令服务（写库）与查询服务（读库）各自独立\n");

        // 2. 命令侧创建用户：写操作一律走命令服务
        //    演示特征：客户端想"改数据"，唯一入口是命令服务——命令与查询各走各的门
        System.out.println("--- 第 2 步：命令侧创建两个用户（写走命令服务） ---");
        commandService.createUser(1, "张三", 25);
        commandService.createUser(2, "王大爷", 65);
        System.out.println("已通过命令服务创建用户 id=1（25 岁）、id=2（65 岁）\n");

        // 3. 对比两侧模型：写库的 User 存原始年龄，读库的 UserView 存年龄段
        //    演示特征：读写模型结构不同——同一个用户，写侧字段是 int age（25），
        //    读侧字段是 String ageGroup（"青年"）；读侧把计算前置，查询时无需现算
        System.out.println("--- 第 3 步：对比写侧模型与读侧模型（结构不同） ---");
        User writeUser = writeRepository.findById(1);
        UserView readUser = queryService.findViewById(1);
        System.out.println("写库模型 User    ：id=" + writeUser.getId() + "，姓名=" + writeUser.getName()
                + "，年龄=" + writeUser.getAge() + "（原始数据）");
        System.out.println("读库模型 UserView：id=" + readUser.getId() + "，姓名=" + readUser.getName()
                + "，年龄段=" + readUser.getAgeGroup() + "（为查询预加工）\n");

        // 4. 查询侧按年龄段筛选：读操作一律走查询服务
        //    演示特征：读库按查询需要存储（带年龄段），按"老年"筛选直接命中，无需遍历写库现算
        System.out.println("--- 第 4 步：查询侧按年龄段查询（读走查询服务） ---");
        List<UserView> elders = queryService.queryByAgeGroup("老年");
        printViews("年龄段=老年的用户", elders);
        System.out.println();

        // 5. 命令侧修改年龄：写库更新 + 读库投影自动重算
        //    演示特征：命令成功后读侧投影同步刷新——张三 25 岁改 65 岁，
        //    读侧年龄段从"青年"自动变成"老年"，两侧始终保持一致
        System.out.println("--- 第 5 步：命令侧修改年龄，读侧投影自动重算 ---");
        commandService.updateUserAge(1, 65);
        UserView refreshed = queryService.findViewById(1);
        System.out.println("张三改年龄为 65 后，读侧视图：年龄段=" + refreshed.getAgeGroup()
                + "（从'青年'自动重算为'老年'）\n");

        // 6. 查询不存在的用户：返回 null，查询侧绝不修改数据
        //    演示特征：查询侧纯只读、无副作用——查不到就是 null，不会偷偷建数据
        System.out.println("--- 第 6 步：查询不存在的用户（查询侧只读无副作用） ---");
        UserView missing = queryService.findViewById(99);
        System.out.println("查询 id=99 的结果：" + (missing == null ? "null（没有这个人，写库读库都没被改动）" : missing.getName()) + "\n");

        // 7. 真实框架对照（仅注释讲解）：
        //    Axon Framework：命令走 CommandGateway、查询走 QueryGateway，投影由事件处理器异步重建；
        //    Spring 微服务：写服务落主库并发送 MQ 事件，读服务消费事件维护 Elasticsearch 索引；
        //    本演示为教学简单化，用同步调用模拟了"命令后刷新投影"，真实系统走异步事件同步。
        System.out.println("--- 第 7 步：框架对照 —— Axon 事件驱动 CQRS，微服务写读分离 ---");

        System.out.println("==================================================");
    }

    /**
     * 打印用户视图列表（教学演示用的统一输出格式）
     * @param title 结果标题
     * @param views 用户视图列表
     */
    private static void printViews(String title, List<UserView> views) {
        System.out.println("  " + title + "（共 " + views.size() + " 人）：");
        for (UserView view : views) {
            System.out.println("    id=" + view.getId() + "，姓名=" + view.getName() + "，年龄段=" + view.getAgeGroup());
        }
    }
}
