package com.example.designpattern.repository;

import java.util.List;

/**
 * 【仓储模式】（Repository，架构/持久层常用模式）模式演示：
 * 客户端像使用集合一样，通过仓储接口完成增、查、删全流程。
 * <p>
 * 职责：作为程序入口，演示仓储模式"像集合一样的接口 + 查询逻辑内部封装"的完整数据操作流程。
 * <p>
 * 角色：客户端（Client）——本演示类扮演只面向仓储接口的业务层角色。
 * <p>
 * 类结构：本类仅以 UserRepository 接口类型引用 InMemoryUserRepository，
 * 对"数据实际存在 ArrayList 里"完全无感知，与具体存储实现解耦。
 * <p>
 * 设计思路：按"增 → 查全部 → 按 id 查 → 按名字查 → 按条件查 → 删 → 再查全部"的流程，
 * 全程只面向接口调用，直观证明客户端只面对"像集合一样的接口"，
 * 遍历、比较、过滤等查询逻辑全被封装在仓储内部。
 * <p>
 * 适用场景：对应实际开发中 Service 层注入 Repository/Mapper 接口进行数据操作的写法；
 * 类似 Spring Data JPA 中 @Autowired 注入 UserRepository、MyBatis 中注入 UserMapper。
 * <p>
 * 通俗理解：顾客点菜的一条龙体验——你从头到尾只跟服务员（接口）说话，
 * 不问后厨是谁、食材放哪；点菜、查菜、退菜全部走完，
 * 最后再确认一眼桌上菜对不对（查全部验证结果）。
 * <p>
 * 运行方式：java com.example.designpattern.repository.RepositoryDemo
 */
public class RepositoryDemo {

    /**
     * 程序入口：按步骤演示仓储模式"像集合一样"的完整数据操作流程。
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 仓储（Repository）演示 ==========");

        // 1. 创建仓储并新增数据：客户端只用接口类型（面向抽象），不关心内部是 ArrayList 还是数据库——
        //    演示仓储模式"接口隔离存储细节"的特性
        System.out.println("[1. 新增 4 个用户]");
        UserRepository repository = new InMemoryUserRepository();
        repository.add(new User(1, "张三", 30));
        repository.add(new User(2, "李四", 17));
        repository.add(new User(3, "王五", 42));
        repository.add(new User(4, "张三", 25));

        // 2. 查全部：演示"像集合一样遍历"的特性——客户端拿到的就是一个列表，不感知底层结构
        System.out.println("[2. 查询全部用户]");
        printAll(repository);

        // 3. 按 id 查：演示"像拿着钥匙直接取"的按主键查询——查找逻辑在仓储内部，客户端只需给 id
        System.out.println("[3. 按 id=3 查询]");
        System.out.println("  " + repository.findById(3));

        // 4. 按名字查：演示普通字段查询的特性——两个"张三"都被找出来（客户端不写任何 for 循环）
        System.out.println("[4. 按姓名 张三 查询]");
        for (User user : repository.findByName("张三")) {
            System.out.println("  " + user);
        }

        // 5. 按条件查：演示"带条件的查询"特性——"年龄大于 18"这种比较逻辑也封装在仓储里
        System.out.println("[5. 查询年龄大于 18 的用户]");
        for (User user : repository.findByAgeGreaterThan(18)) {
            System.out.println("  " + user);
        }

        // 6. 删除 + 再查全部：演示"像集合一样删"的特性——remove 返回是否成功，最后验证删除生效
        System.out.println("[6. 删除 id=2，再查全部]");
        boolean removed = repository.remove(2);
        System.out.println("  删除 id=2 结果：" + removed);
        System.out.println("  删除不存在的 id=99 结果：" + repository.remove(99));
        printAll(repository);

        System.out.println("==================================================");
    }

    /**
     * 打印全部用户：演示客户端视角——客户端只调用仓储接口，完全看不到内部集合
     * @param repository 用户仓储接口（具体实现对客户端透明）
     */
    private static void printAll(UserRepository repository) {
        List<User> all = repository.findAll();
        for (User user : all) {
            System.out.println("  " + user);
        }
    }
}
