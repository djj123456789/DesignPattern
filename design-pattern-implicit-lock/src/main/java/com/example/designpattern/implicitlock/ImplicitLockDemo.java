package com.example.designpattern.implicitlock;

import java.util.ArrayList;
import java.util.List;

/**
 * 【隐式锁模式】（Implicit Lock，PoEAA 架构模式）模式演示：
 * 20 笔转账全部经 LockingExecutor 按 key 隐式加锁后并发执行，余额分毫不差；
 * 再用同一份业务代码做"不经框架裸奔"的对照实验，亲眼看到丢失更新（超扣/错账）。
 * <p>
 * 职责：作为程序入口，演示隐式锁"锁由框架统一施加、业务开发者不写锁代码"的核心机制。
 * <p>
 * 角色：客户端（Client）——扮演"发起 20 笔并发转账"的业务调用方。
 * <p>
 * 类结构：本类创建 AccountService 与 LockingExecutor，起线程并发转账并等待收齐后核账；
 * 对照实验直接裸调 AccountService.transfer（不经框架），对比两种结果的差异。
 * <p>
 * 设计思路：同一段业务代码跑两遍——一遍包在框架里（有隐式锁），一遍直接裸调（无任何锁），
 * 用余额数字的"对/错"对比证明隐式锁的价值；这是模式教学里最直观的对照实验。
 * <p>
 * 适用场景：理解 Spring @Transactional、数据库行锁等"框架代管并发"机制的入门演示。
 * <p>
 * 通俗理解：银行的防弹玻璃实验——有玻璃（隐式锁）时，20 位顾客（线程）挤在同一窗口
 * 也只能一个个办，账目分毫不差；把玻璃拆掉（裸奔），大伙同时伸手改账本，账就乱了。
 * <p>
 * 运行方式：java com.example.designpattern.implicitlock.ImplicitLockDemo
 */
public class ImplicitLockDemo {

    /**
     * 程序入口：演示隐式锁保护下的并发转账、核账正确、裸奔对照实验、模式总结四个环节
     * @param args 命令行参数（本演示未使用）
     * @throws InterruptedException 主线程等待子线程（join）被中断时抛出
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 隐式锁（Implicit Lock）演示 ==========");

        // 1. 开户：A 账户 1000 元、B 账户 0 元
        //    演示特征：业务对象先就位——AccountService.transfer 的方法体内没有任何锁代码（见其源码），
        //    线程安全问题尚未解决，将由框架在下一步统一处理
        System.out.println("[1. 开户：A=1000 元，B=0 元]");
        final AccountService service = new AccountService();
        service.openAccount("A", 1000);
        service.openAccount("B", 0);
        System.out.println("  开户完成（注意：AccountService.transfer 源码里没有任何 synchronized/锁代码）");

        // 2. 并发 20 笔转账：每笔 A→B 转 10 元，全部交给 LockingExecutor 按 key 隐式加锁
        //    演示特征：锁由框架统一施加——业务代码只写"转 10 元"这一件事，
        //    加锁、解锁全部发生在 LockingExecutor 内部，业务方完全不感知
        System.out.println("\n[2. 20 个线程并发转账，每笔经 LockingExecutor 隐式加锁]");
        final LockingExecutor executor = new LockingExecutor();
        List<Thread> threads = new ArrayList<Thread>();
        for (int i = 0; i < 20; i++) {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    // 业务代码视角：只关心"从 A 转 10 元到 B"，key（锁的名字）由框架约定，锁的施加完全无感
                    executor.execute("转账A→B", new Runnable() {
                        @Override
                        public void run() {
                            service.transfer("A", "B", 10);
                        }
                    });
                }
            });
            threads.add(thread);
            thread.start();
        }
        // 等待全部线程执行完毕再核账（join：等待线程结束）
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("  20 笔转账全部完成，锁池共 " + executor.getLockCount() + " 把锁（按 key 创建，按需增长）");

        // 3. 核账：隐式锁保证余额正确
        //    演示特征：同一 key（转账A→B）的 20 个任务被串行执行，
        //    "读取-判断-写入"不再被穿插，账目守恒——业务代码零锁，结果却线程安全
        System.out.println("\n[3. 核账（有隐式锁保护）]");
        int balanceA = service.getBalance("A");
        int balanceB = service.getBalance("B");
        System.out.println("  A = " + balanceA + " 元（应为 800），B = " + balanceB + " 元（应为 200）");
        System.out.println("  总额 = " + (balanceA + balanceB) + " 元（应为 1000），账目守恒："
                + ((balanceA + balanceB == 1000) ? "正确" : "错误"));

        // 4. 对照实验：同样的业务代码，不经框架"裸奔"并发执行
        //    演示特征：去掉隐式锁后，业务代码自身没有任何保护——丢失更新
        //    （两个线程同时读到旧余额，各自扣款后后写者覆盖先写者）必然发生，这正是隐式锁存在的意义
        System.out.println("\n[4. 对照实验：不经框架裸奔（同一份 transfer 代码）]");
        final AccountService naked = new AccountService();
        naked.openAccount("C", 2000);
        naked.openAccount("D", 0);
        List<Thread> nakedThreads = new ArrayList<Thread>();
        for (int i = 0; i < 200; i++) {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    naked.transfer("C", "D", 1); // 直接裸调，没有任何锁保护
                }
            });
            nakedThreads.add(thread);
            thread.start();
        }
        for (Thread thread : nakedThreads) {
            thread.join();
        }
        int balanceC = naked.getBalance("C");
        int balanceD = naked.getBalance("D");
        System.out.println("  C = " + balanceC + " 元（应为 1800），D = " + balanceD + " 元（应为 200）");
        System.out.println("  总额 = " + (balanceC + balanceD)
                + " 元（应为 2000）——发生丢失更新，账目对不上（若侥幸对上也仅属偶然）");

        // 5. 总结
        //    演示特征：锁由框架/容器统一施加，业务开发者不写锁代码、少犯错——这就是隐式锁模式
        System.out.println("\n[5. 总结]");
        System.out.println("  隐式锁：锁的获取/释放全部由框架完成，业务代码零锁代码，忘锁/错锁无从发生；");
        System.out.println("  对照现实框架：Spring @Transactional（方法体不写事务代码，AOP 统一开/关事务）、");
        System.out.println("  数据库行锁（UPDATE 语句执行时数据库自动锁行，SQL 里没有 lock 字样）。");

        System.out.println("==================================================");
    }
}
