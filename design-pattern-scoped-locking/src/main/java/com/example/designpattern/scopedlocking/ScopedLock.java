package com.example.designpattern.scopedlocking;

import java.util.concurrent.locks.Lock;

/**
 * 【域锁模式】(Scoped Locking，并发模式)——域锁对象：锁的持有范围严格绑定在 try 块的"域"（作用域）内
 * 意图：进入代码块自动加锁、离开代码块自动解锁——把"加锁/解锁"与代码块的
 *      生命周期绑死，从机制上杜绝"忘了解锁"造成的锁泄漏。
 * 角色：域锁（ScopedLock）——域锁模式的核心角色：包住一把底层锁，负责配对加解锁。
 * 类结构：持有 Lock 引用（可传入任意 JDK 锁实现）；构造时立即 lock()（进入作用域即加锁），
 *         实现 AutoCloseable 的 close() 中 unlock()（离开作用域即解锁）；
 *         必须配合 try-with-resources（JDK 7 语法）使用。
 * 设计思路：借 JDK 的 try-with-resources 机制——try 块正常走完、中途 return、
 *         甚至抛出异常，编译器都会保证调用 close()，从而保证 unlock() 一定执行；
 *         域（作用域）= try 块的花括号范围，锁的持有范围从此"看得见、摸得着"。
 *         对比手写 try-finally：lock/unlock 手动配对，一旦漏写 finally 里的 unlock，
 *         锁就永远留在某条线程手里（锁泄漏），其他线程永远进不了临界区（临界区：同一时刻只允许一个线程进入的代码块）。
 * 适用场景：任何需要"进块加锁、出块必解锁"的临界区保护，尤其是临界区内有多条 return、
 *         或可能抛异常的场景（这两种场景手写最容易漏 unlock）。
 * 框架对照：C++ 的 RAII（资源获取即初始化：构造拿资源、析构还资源）是域锁原型；
 *          JDK 的 synchronized 代码块本身就是域锁思想——进入块自动拿监视器锁（对象内置锁），
 *          离开块（含异常）自动释放；try-with-resources 则是 JDK 把"资源生命周期绑定作用域"
 *          通用化，本类只是把"资源"换成了"锁"。
 * 通俗理解：进房间自动锁门（构造 lock）、离开房间自动开锁（close unlock）——
 *         门锁跟"人在不在房间里"绑死，人一离开门必开，绝不可能忘了锁门或忘了开门；
 *         比"自己记得锁/记得开"（手写 try-finally）可靠一万倍。
 */
public class ScopedLock implements AutoCloseable {

    /** 被包住的底层锁：可以是 ReentrantLock（可重入锁：同一线程可重复加锁）等任意 Lock 实现 */
    private final Lock lock;

    /**
     * 构造域锁：立即对底层锁加锁（进入作用域的动作）
     * @param lock 要持有的底层锁
     */
    public ScopedLock(Lock lock) {
        this.lock = lock;
        // 构造即加锁：域锁对象诞生的瞬间，锁已被当前线程持有——
        // 因此必须放在 try-with-resources 的括号里使用，加锁范围即 try 块范围
        lock.lock();
    }

    /**
     * 关闭域锁：释放底层锁（离开作用域的动作，由 try-with-resources 保证必定调用）
     */
    @Override
    public void close() {
        // close 即解锁：try 块正常结束、return 提前退出、抛异常，close 都一定被调用——
        // 锁的释放与代码块生命周期绑死，绝无"忘了解锁"
        lock.unlock();
    }
}
