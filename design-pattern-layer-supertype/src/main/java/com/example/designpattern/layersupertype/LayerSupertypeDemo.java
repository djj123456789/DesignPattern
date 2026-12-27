package com.example.designpattern.layersupertype;

import java.util.HashSet;
import java.util.Set;

/**
 * 【层超类型模式】（Layer Supertype，PoEAA 架构模式）模式演示：
 * 创建 User/Order 各两个实体，观察编号自动分配、toString/equals/hashCode 公共行为全部来自层超类型；
 * 与"每个类各写一份公共代码"的旧做法做对比。
 * <p>
 * 职责：作为程序入口，演示层超类型"同一层对象公共代码上提到超类型、消除重复"的核心机制。
 * <p>
 * 角色：客户端（Client）——扮演"使用实体层"的业务程序。
 * <p>
 * 类结构：本类创建 User/Order 实体并打印/比对，验证 BaseEntity 提供的四类公共能力
 * （自增编号、toString 前缀、equals、hashCode），并放入 HashSet 验证 equals/hashCode 协同工作。
 * <p>
 * 设计思路：两个不同实体同层共用一个超类型——编号连号（共用同一序列）、打印前缀同构、
 * 相等性契约一致，这些都是"公共代码只写一遍"的直观证据。
 * <p>
 * 适用场景：理解框架/项目里各种 Base* 基类设计动机的入门演示；
 * 对照 Spring 各层基类、MyBatis-Plus 的 BaseMapper/BaseEntity。
 * <p>
 * 通俗理解：公司发工牌——新员工（实体）入职即领到统一模板的工牌（继承 BaseEntity），
 * 工号（编号）由公司统一编排（自增），牌面格式统一（toString），
 * 员工只填自己的姓名部门（自有字段）。
 * <p>
 * 运行方式：java com.example.designpattern.layersupertype.LayerSupertypeDemo
 */
public class LayerSupertypeDemo {

    /**
     * 程序入口：演示编号自动分配、统一 toString、equals/hashCode 契约、无超类型对比、模式总结五个环节
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 层超类型（Layer Supertype）演示 ==========");

        // 1. 创建实体：编号自动分配
        //    演示特征：公共字段 id + 自增编号生成全部来自层超类型——
        //    User/Order 的构造代码里没有任何编号逻辑，却能拿到不重号的编号
        System.out.println("[1. 创建实体（编号由层超类型自动分配）]");
        User user1 = new User("张三", 25);
        User user2 = new User("李四", 30);
        Order order1 = new Order("SO-20260823-001", 199.5);
        Order order2 = new Order("SO-20260823-002", 88.0);
        System.out.println("  创建了 User/Order 各 2 个实体，编号如下（同一层共用同一编号序列）：");
        System.out.println("    " + user1.getId() + "、" + user2.getId() + "、"
                + order1.getId() + "、" + order2.getId());

        // 2. 统一 toString：子类复用超类型前缀
        //    演示特征：公共打印格式（"类名{编号=..."）只写在 BaseEntity 一处，
        //    子类调 super.toString() 续写自有字段——消除每个类各写一份 toString 的重复
        System.out.println("\n[2. 统一 toString（子类复用超类型前缀）]");
        System.out.println("  " + user1);
        System.out.println("  " + user2);
        System.out.println("  " + order1);
        System.out.println("  " + order2);

        // 3. equals/hashCode：公共相等性契约来自超类型
        //    演示特征：equals 按"同类型 + 同编号"判断、hashCode 按编号生成，全部继承自 BaseEntity，
        //    子类一行相等性代码都没写
        System.out.println("\n[3. equals/hashCode（公共契约来自超类型）]");
        System.out.println("  同一实体自身相等？" + user1.equals(user1) + "（同一引用，恒为 true）");
        System.out.println("  不同实体相等？" + user1.equals(user2) + "（编号不同，false）");
        System.out.println("  User 与 Order 相等？" + user1.equals(order1)
                + "（getClass() 严格类型校验：不同类型永不相等）");
        System.out.println("  hashCode 稳定一致？" + (user1.hashCode() == user1.hashCode())
                + "（同一对象多次计算相同，可安全放入 HashMap/HashSet）");

        // 4. equals + hashCode 协同工作：重复放入 HashSet 自动去重
        //    演示特征：equals 与 hashCode 都继承自超类型且配套正确，实体可直接用于集合去重——
        //    这也是"公共行为上提"带来的免配置收益
        System.out.println("\n[4. equals + hashCode 协同：HashSet 去重]");
        Set<User> users = new HashSet<User>();
        users.add(user1);
        users.add(user1);
        System.out.println("  user1 重复放入 HashSet 后集合大小 = " + users.size() + "（应为 1，相等对象自动去重）");

        // 5. 对比：如果没有层超类型
        //    演示特征：没有 BaseEntity 时，User 和 Order 都要各自重复编写 id 字段、自增逻辑、
        //    equals、hashCode、toString——N 个实体重复 N 份，改一处公共逻辑要改 N 处
        System.out.println("\n[5. 对比：没有层超类型会怎样（推演）]");
        System.out.println("  每个实体都要重复写：id 字段、自增编号逻辑、equals、hashCode、toString 共 5 段公共代码；");
        System.out.println("  本模块只有 2 个实体，重复 2 份；真实项目几十个实体，重复几十份，且修改公共逻辑时极易漏改；");
        System.out.println("  层超类型的价值：公共代码上提一处，新增实体只写特有字段，天然不重不漏。");

        // 6. 总结
        //    演示特征：同一层对象把公共代码上提到超类型，消除重复——这就是层超类型模式
        System.out.println("\n[6. 总结]");
        System.out.println("  层超类型 = 同层对象的公共字段与公共行为只写一遍（本模块：id/equals/hashCode/toString/自增编号）；");
        System.out.println("  对照现实框架：Spring 各层基类（Controller/Service 基类统一异常处理、日志）、");
        System.out.println("  MyBatis-Plus 的 BaseMapper（通用 CRUD）与 BaseEntity（公共字段 id/创建时间）。");

        System.out.println("==================================================");
    }
}
