package com.example.designpattern.identitymap;

/**
 * 【身份映射】（Identity Map，架构类）——演示：同一 id 查两次只查一次库、且两次拿到同一个实例
 * 角色：客户端（Client），身份映射模式的演示入口。
 * 类结构：先以带缓存的 UserFinder 演示"查两次只查一次库、实例同一（hashCode 相同）"，
 *         再以对照变体 NaiveUserFinder 演示"无缓存时查两次库、实例不同"，
 *         正反对比凸显身份映射的两大价值。
 * 设计思路：用"数据库查询计数"证明性能收益（少查库），
 *         用"== 引用比较与 hashCode 比对"证明身份收益（同一实例）；
 *         两种证据分开打印，让初学者一眼看懂"身份映射到底解决了什么"。
 * 适用场景：对照 Hibernate 一级缓存——同一 Session 内 get 同一 id 两次，
 *         第二次不发 SQL 且返回同一实例，正是本演示的行为。
 * 通俗理解：就像"公司前台第二次接待同一位访客"——有登记本（身份映射）的前台
 *         翻本就知道这人来过（不查库、同一人）；没登记本的前台只能重新打电话核实
 *         （查库），还每次复印一份新简历（新实例），费时又费纸。
 * 运行方式：java com.example.designpattern.identitymap.IdentityMapDemo
 */
public class IdentityMapDemo {

    /**
     * 程序入口：演示身份映射"少查库 + 保身份"两大价值
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 身份映射（Identity Map）演示 ==========");
        System.out.println("核心问题：同一 id 查两次，能否只查一次库、且两次拿到同一个对象实例？\n");

        // ================= 带身份映射的查找器 =================
        System.out.println("--- 带身份映射的查找器 UserFinder ---");
        // 第 1 步：创建带身份映射的查找器（内部持有缓存 + 模拟数据库）
        MockDatabase database = new MockDatabase();
        UserFinder finder = new UserFinder(database);

        // 第 2 步：第一次查 id=1——身份映射未命中，真实查库并回填
        System.out.println("  2. 第一次 findById(1)：");
        User first = finder.findById(1);
        System.out.println("     结果：" + first + "（hashCode=" + first.hashCode() + "，此时已发生 1 次真实查库）");

        // 第 3 步：第二次查同一 id——身份映射命中，不查库，返回同一个实例
        // 演示特征：保证会话内对象身份一致（同一个 id 永远对应同一个对象），避免重复加载
        System.out.println("  3. 第二次 findById(1)：");
        User second = finder.findById(1);
        System.out.println("     结果：" + second + "（hashCode=" + second.hashCode() + "）");
        System.out.println("     两次是同一实例？" + (first == second)
                + "（== 为 true、hashCode 相同：身份一致，且这次没有发生查库）");

        // 第 4 步：换一个 id 查询——缓存按主键区分，新 id 仍需真实查库
        System.out.println("  4. 查询另一个 id=2：");
        System.out.println("     结果：" + finder.findById(2) + "（不同 id 不受缓存影响，正常查库并回填）");

        // 第 5 步：数据库查询计数——两次查 id=1 只发生 1 次真实查库
        System.out.println("  5. 真实查库总次数：" + database.getQueryCount()
                + " 次（查了 id=1 两次、id=2 一次，但真实查库只有 2 次——重复查询被缓存挡下）");
        System.out.println("     缓存条目数：" + finder.getIdentityMap().size() + "（id=1、id=2 均已回填）\n");

        // ================= 对照变体：无身份映射的朴素查找器 =================
        // 演示特征：没有身份映射时，同一 id 查两次 → 两次查库 + 两个不同实例（身份不一致）
        System.out.println("--- 对照变体：无身份映射的朴素查找器 NaiveUserFinder ---");
        // 第 6 步：用全新数据库 + 朴素查找器，同一 id 连查两次
        MockDatabase naiveDatabase = new MockDatabase();
        NaiveUserFinder naiveFinder = new NaiveUserFinder(naiveDatabase);
        System.out.println("  6. 朴素查找器连查两次 id=1：");
        User naiveFirst = naiveFinder.findById(1);
        User naiveSecond = naiveFinder.findById(1);
        System.out.println("     两次是同一实例？" + (naiveFirst == naiveSecond)
                + "（hashCode: " + naiveFirst.hashCode() + " / " + naiveSecond.hashCode()
                + "——两次查库、两个新对象，身份不一致）");
        System.out.println("     真实查库总次数：" + naiveDatabase.getQueryCount() + " 次（每次查询都真实查库）\n");

        // ================= 小结 =================
        // 演示特征：身份映射以"主键 → 实例"的缓存同时解决两个问题——重复加载与身份分裂
        System.out.println("--- 小结 ---");
        System.out.println("  身份映射保证：会话内同一 id 只查一次库（性能），且永远拿到同一实例（身份一致）；");
        System.out.println("  Hibernate 的一级缓存（Session 缓存）正是这个模式的框架级实现。");
        System.out.println("==================================================");
    }
}
