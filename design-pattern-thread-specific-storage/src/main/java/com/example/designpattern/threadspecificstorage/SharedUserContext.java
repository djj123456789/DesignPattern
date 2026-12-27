package com.example.designpattern.threadspecificstorage;

/**
 * 【线程特有存储模式】(Thread-Specific Storage，并发模式)——共享静态字段（SharedUserContext）：串号反例
 * 职责：专门演示"不用 ThreadLocal、直接用静态普通字段存当前用户"会闹出什么乱子——
 *      所有线程共用同一个柜子，后来的人把先来的人的东西挤掉了（串号）。
 * 角色：反例对照（Counterexample）——不是模式角色，而是模式的"靶子"：
 *      让学习者亲眼看到串号现场，再对比 UserContext（ThreadLocal 正解）的互不干扰。
 * 类结构：一个 static User 字段 + set/get 两个静态方法，与 UserContext 外形一模一样；
 *      差别只在内部：这里是一个公共柜子，UserContext 是每人一格。
 * 设计思路：static 字段属于类、不属于任何线程——所有线程读写的都是同一份内存，
 *      线程 A 刚放进去的值，线程 B 一写就覆盖；A 再取，拿到的已经是 B 的，数据串号（串线）。
 *      要避免，要么加锁（性能差、易死锁），要么学 UserContext 用 ThreadLocal（各存各的，不用锁）。
 * 适用场景：只在教学演示中作为反例出现；生产代码中存"跟线程走的数据"请直接用 ThreadLocal。
 * 通俗理解：公司只有一个公共衣帽架（静态字段）——张三把外套挂上去，李四也挂上去（覆盖），
 *      张三下班去取，拿到的却是李四的外套——串号了；这正是没有"每人一格储物柜"的后果。
 */
public final class SharedUserContext {

    /** 公共衣帽架：所有线程共享的普通静态字段（串号之源） */
    private static User currentUser;

    /** 私有构造：工具类只提供静态方法 */
    private SharedUserContext() {
    }

    /**
     * 把用户挂到公共衣帽架上（谁挂都会覆盖前一个人挂的）
     *
     * @param user 要挂上去的用户
     */
    public static void setCurrentUser(User user) {
        currentUser = user; // 无锁写入公共字段：后写覆盖先写
    }

    /**
     * 从公共衣帽架取用户（取到的可能是别人刚挂上去的）
     *
     * @return 当前公共字段里的用户（不知道是谁的！）
     */
    public static User getCurrentUser() {
        return currentUser;
    }
}
