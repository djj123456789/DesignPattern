package com.example.designpattern.futurepromise;

import java.util.concurrent.Callable;

/**
 * 【承诺模式】(Future Promise，并发模式)——慢任务工厂（SlowTaskFactory）：批量生产"磨蹭任务"
 * 职责：提供若干模拟耗时任务的静态工厂方法（成功任务 / 失败任务），
 *      专供 AsyncExecutor 拿去异步执行，好让演示看到"提交与取结果之间有时间差"。
 * 角色：任务工厂（TaskFactory）——只负责"生产任务"，不管任务交给谁、何时执行（与执行解耦）。
 * 类结构：两个静态工厂方法——queryUserTask(用户名) 返回一个 sleep 800ms 后带回 User 的查询任务；
 *      failingTask() 返回一个 sleep 300ms 后故意抛异常的失败任务；返回类型统一为 Callable&lt;User&gt;。
 * 设计思路：Callable 与 Runnable 的区别正在"有返回值 + 允许抛受检异常"——承诺模式的凭证
 *      恰恰就是为了"把返回值/异常从别的线程递回来"，所以任务统一做成 Callable。
 * 适用场景：教学演示与单元测试：用可控 sleep 模拟慢查询、慢 IO，验证异步代码的正确性。
 * 通俗理解：外卖店的后厨师傅——做一道"宫保鸡丁"要 8 分钟（sleep 800ms），
 *      有的单子还会"锅烧糊了"（抛异常）；本类就是这位师傅，按单子认真磨时间。
 */
public final class SlowTaskFactory {

    /** 私有构造：工具类只提供静态方法，禁止 new（防止被误实例化） */
    private SlowTaskFactory() {
    }

    /**
     * 生产一个"查询用户信息"的成功任务：耗时 800ms 后返回 User
     *
     * @param name 要查询的用户名（任务完成后包装进 User 返回）
     * @return Callable 任务：执行线程调用 call() 时会打印进度并 sleep 800ms，然后返回 User
     */
    public static Callable<User> queryUserTask(final String name) {
        return new Callable<User>() {
            @Override
            public User call() throws Exception {
                System.out.println("    [" + Thread.currentThread().getName() + "] 开始查询用户「" + name + "」...（预计耗时 800ms）");
                Thread.sleep(800); // 模拟慢查询：假装数据库/远程接口很慢
                return new User(name, 28); // 查询成功，产出结果
            }
        };
    }

    /**
     * 生产一个"必然失败"的任务：耗时 300ms 后抛异常
     * 说明：专门演示"异常如何经凭证转交给调用方"——失败不可怕，凭证会把它原样带回来。
     *
     * @return Callable 任务：执行线程调用 call() 时 sleep 300ms 后抛出 IllegalStateException
     */
    public static Callable<User> failingTask() {
        return new Callable<User>() {
            @Override
            public User call() throws Exception {
                System.out.println("    [" + Thread.currentThread().getName() + "] 开始查询用户信息...（预计耗时 300ms）");
                Thread.sleep(300); // 模拟"查到一半"
                throw new IllegalStateException("数据库连接超时，查询用户信息失败"); // 任务失败：抛出异常
            }
        };
    }
}
