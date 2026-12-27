package com.example.designpattern.copyonwrite;

import java.util.Arrays;

/**
 * 【写时复制模式】(Copy-On-Write，并发模式)——写时复制列表（CopyOnWriteList）：简化版 JDK CopyOnWriteArrayList
 * 职责：读操作完全不加锁、直接读当前数组引用；写操作（add）加锁后
 *      复制整个数组 + 追加元素 + 一步替换引用——读者永远看到一份稳定快照（白话：旧照片），
 *      写者的改动对读者"要么全见、要么全不见"，绝无中间状态。
 * 角色：共享容器（SharedContainer）——被多个读者、写者同时访问的数据结构本体。
 * 类结构：核心字段 volatile Object[] array（volatile 保证"换照片"动作对所有线程立即可见）；
 *      get/size/snapshot/toString 无锁直读；add 用 synchronized 锁住"复制 + 替换"两步。
 * 设计思路：读多写少的场景里，加读锁会让所有读者互相排队，白白损耗性能；
 *      写时复制的思路是"写作不涂改、重抄一份换上去"——读的成本降到最低（一次引用读取），
 *      写的成本升到最高（整表复制），用写的高代价换读的零阻塞，专为写少读多设计。
 * 适用场景：JDK CopyOnWriteArrayList / CopyOnWriteArraySet（配置列表、事件监听器列表、
 *      黑白名单等读多写少场景）；Spring 框架里的事件监听器集合、元数据缓存
 *      也常采用"发布新快照、不修改旧数据"的思想。
 * 通俗理解：班级名单公告栏——谁都能随时抬头看（无锁读）；
 *      老师要加新同学时，不直接在旧公告上涂改，而是抄一张新名单、写上新人、整张换上去
 *      （写时复制）；正在看的同学看的是自己抬头那一刻的旧名单，完整稳定，不会看花眼。
 */
public class CopyOnWriteList<E> {

    /** 底层数组：volatile 保证 add 替换引用后，所有读者立刻能看到新数组（换照片立即可见） */
    private volatile Object[] array;

    /**
     * 创建空列表（初始为空数组而不是 null，避免各处判空）
     */
    public CopyOnWriteList() {
        this.array = new Object[0];
    }

    /**
     * 读取下标 i 的元素：完全无锁，一次数组引用读取即可
     * 为什么安全：array 是 volatile，任何时刻读到的都是一个"完整组装好的"数组——
     *      写者复制完成后才替换引用，读者永远不会看到写了一半的数组。
     *
     * @param i 下标（从 0 开始）
     * @return 下标 i 处的元素
     */
    @SuppressWarnings("unchecked")
    public E get(int i) {
        return (E) array[i]; // 无锁直读：这正是写时复制"读零阻塞"的核心
    }

    /**
     * 当前元素个数（读操作，同样无锁）
     *
     * @return 元素个数
     */
    public int size() {
        return array.length;
    }

    /**
     * 追加元素：写时复制——锁内复制整表 + 追加 + 一步替换引用
     * 注意：锁只保护"复制与替换"这两个动作，读操作完全不受这把锁影响。
     *
     * @param e 要追加的元素
     */
    public synchronized void add(E e) {
        int len = array.length;
        Object[] newArray = Arrays.copyOf(array, len + 1); // 复制一份旧数组并留出空位（旧公告不动）
        newArray[len] = e;                                 // 在副本上写新元素（在抄件上写）
        array = newArray;                                  // 一步替换引用（新公告上墙）
    }

    /**
     * 获取当前数组快照：调用方拿到的引用不会变，迭代期间不受后续写操作影响
     * 为什么安全：add 从不修改旧数组，而是整体换新——旧数组在迭代期间保持"冻结"。
     *
     * @return 当前底层数组的快照（旧照片）
     */
    public Object[] snapshot() {
        return array; // 一次 volatile 读：拿到快照后即使写者立刻 add，手里的旧数组也永远稳定
    }

    /**
     * 转为可读字符串（模拟迭代输出用，读操作同样无锁）
     *
     * @return 形如"[张三, 李四, 王五]"的字符串
     */
    @Override
    public String toString() {
        return Arrays.toString(array);
    }
}
