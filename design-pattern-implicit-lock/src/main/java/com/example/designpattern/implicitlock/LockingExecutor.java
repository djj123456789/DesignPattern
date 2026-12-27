package com.example.designpattern.implicitlock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 【隐式锁模式】（Implicit Lock，PoEAA 架构模式；白话：锁由框架/容器统一施加，
 * 业务代码一行锁都不用写，像银行柜台的防弹玻璃自动保护里面的柜员）——锁框架层：按 key 提供隐式锁的执行器
 * <p>
 * 职责：扮演"银行"角色——业务代码把要保护的操作连同 key（锁的名字）交给本类执行，
 * 本类负责从锁池（按 key 存放锁对象的 Map）取出该 key 专属的锁并加锁，
 * 保证同一 key 的操作串行（一个接一个）执行；业务代码全程零锁代码。
 * <p>
 * 角色：隐式锁框架层（Framework Layer）——模式的绝对主角，锁的施加完全由它完成。
 * <p>
 * 类结构：锁池 lockPool（Map&lt;String, Object&gt;，key → 锁对象）+ execute(String key, Runnable) +
 * getLockCount()；本模块中由 AccountService 的业务操作通过本类执行，
 * ImplicitLockDemo 演示并发转账与"裸奔"对照实验。
 * <p>
 * 设计思路：把"锁"从业务里剥离、上移到框架——synchronized 只出现在本类一处；
 * 业务开发者不用记"哪里该加锁、锁对象用哪个"，从根上减少忘锁/错锁（加错对象导致锁失效）；
 * 同一 key 共享同一把锁（锁池保证），不同 key 互不阻塞（并行）。
 * <p>
 * 适用场景：事务框架、缓存读写保护、按资源（订单号/账号）串行化等；
 * 对照 Spring @Transactional（业务代码不写事务代码，框架 AOP 统一开/关事务）、
 * 数据库行锁（UPDATE 语句执行时数据库自动锁行，SQL 里不出现 lock 字样）。
 * <p>
 * 通俗理解：银行柜台的防弹玻璃——顾客（业务代码）递单子（任务）进来办业务，
 * 银行（框架）自动落锁开门，办完放行；顾客从来不用自己扛着锁去柜台。
 * 同一窗口（key）排队的单子一张一张办，不同窗口（不同 key）互不干扰。
 */
public class LockingExecutor {

    /** 锁池：key → 该 key 专属的锁对象；同一 key 永远取到同一把锁（ConcurrentHashMap 保证并发取用安全） */
    private final Map<String, Object> lockPool = new ConcurrentHashMap<String, Object>();

    /**
     * 在隐式锁保护下执行任务：按 key 取出（不存在则创建）专属锁，加锁后执行
     * 为什么业务安全：同一 key 的任务共用一把锁、串行执行；锁的获取与释放由本框架全权负责，
     * 任务体（Runnable）里可以一行锁代码都不写。
     *
     * @param key 锁的标识（如账号、订单号）；相同 key 的任务互斥（同一时间只能有一个在跑）
     * @param task 要保护的业务操作
     */
    public void execute(String key, Runnable task) {
        // computeIfAbsent：锁池里没有该 key 的锁就先创建一把（并发安全），有就直接取用——锁按 key 隔离
        Object lock = lockPool.computeIfAbsent(key, new java.util.function.Function<String, Object>() {
            /**
             * 匿名函数实现：为新的 key 创建一把专属锁对象
             * 说明：该匿名类是 Function 函数式接口的匿名实现，只在锁池缺该 key 的锁时被调用一次，
             * 之后该 key 永远复用这把锁，保证同一 key 的任务共用一把锁互斥执行。
             *
             * @param k 锁的标识（与 execute 的 key 相同）
             * @return 新建的锁对象（普通的 Object 实例即可充当锁）
             */
            @Override
            public Object apply(String k) {
                return new Object();
            }
        });
        // 框架层统一加锁：同一 key 的任务在此排队串行执行，task 内部无需任何锁代码
        synchronized (lock) {
            task.run();
        }
    }

    /**
     * 查看锁池中锁的数量（供演示打印，说明"锁按 key 隔离、按需创建"）
     * @return 已创建的锁数量
     */
    public int getLockCount() {
        return lockPool.size();
    }
}
