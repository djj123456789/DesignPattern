package com.example.designpattern.copyonwrite;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;

/**
 * 【写时复制模式】(Copy-On-Write，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 CopyOnWriteList（写时复制列表——读零阻塞、写整表复制替换）、ReaderTask（慢读者——始终读旧快照）、WriterTask（写者——趁读者读到一半时整表替换）等模式角色组装起来跑一遍
 * 类结构：CopyOnWriteDemo 扮演编排者：挂出 3 人名单 → 启动慢读者（发令枪控制节奏）→
 *      读者读到一半时让写者动手换名单 → 观察"读者读旧快照、写者整表替换"互不干扰；
 *      再用普通 ArrayList 的 ConcurrentModificationException 与 JDK CopyOnWriteArrayList
 *      做一正一反两个对照。
 * 设计思路：发令枪（CountDownLatch）把"读者读到一半才写入"变成确定性编排，
 *      不靠猜时间——读者念完第一个名字就扣枪，主线程收到枪响才放写者上场。
 *      慢读者（每个名字 400ms）刻意制造"写者动手时读者还在读"的重叠窗口。
 * 适用场景：教学演示，直观展示写时复制的"读零阻塞、写整表替换"特性。
 * 运行方式：java com.example.designpattern.copyonwrite.CopyOnWriteDemo
 * 通俗理解：看一场"公告栏换名单"的实况——家长正对着公告栏慢慢念名字，
 *      老师趁他念到一半换上新名单；家长念的始终是自己刚抬头看到的那份，
 *      念得完整、不串行；要是老师直接在旧公告上涂改（普通 ArrayList），
 *      家长立刻念不下去了（抛出 ConcurrentModificationException）。
 */
public class CopyOnWriteDemo {

    /**
     * 程序入口：五步演示写时复制的读稳定、写复制，以及正反两个对照
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 await/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 写时复制模式(Copy-On-Write)演示 ==========");
        System.out.println("读操作无锁直读；写操作复制整表 + 追加 + 一步替换引用；读者永远看到稳定快照\n");

        // ---- 第一步：建立班级名单 ----
        // 演示特征：初始名单挂上公告栏（add 内部就是第一次"写时复制"）
        System.out.println("【第一步】班级名单公告栏挂出初始名单");
        CopyOnWriteList<String> list = new CopyOnWriteList<String>();
        list.add("张三");
        list.add("李四");
        list.add("王五");
        System.out.println("    初始名单：" + list + "\n");

        // ---- 第二步：慢读者开始逐个念名字 ----
        // 演示特征：读者 get/snapshot 完全无锁，拿一次快照后慢慢读；
        //          发令枪在读者念完第一个名字后扣响，通知主线程"读到一半了"——
        //          用发令枪而非猜时间，保证演示先后顺序确定可读
        System.out.println("【第二步】慢读者开始逐个念名字（每个名字读 400ms）");
        CountDownLatch firstReadDone = new CountDownLatch(1);
        Thread reader = new Thread(new ReaderTask(list, firstReadDone), "读名单的家长");
        reader.start();
        firstReadDone.await(); // 等枪响：读者念完第一个名字，主线程再放写者上场

        // ---- 第三步：写者趁读者读到一半时换名单 ----
        // 演示特征：add 加锁后复制整表（旧名单原样不动）+ 在副本上追加 + 一步替换
        //          volatile 引用；读者手里是换名单前拿到的旧快照，迭代过程不被破坏
        System.out.println("\n【第三步】写者趁读者读到一半时换名单（写时复制）");
        Thread writer = new Thread(new WriterTask(list), "换名单的老师");
        writer.start();
        writer.join();
        reader.join();
        System.out.println("\n最终名单：" + list + "（写者加了 2 人，读者全程只读到抬头的 3 人旧快照）\n");

        // ---- 第四步：对照1 普通 ArrayList 边迭代边修改 ----
        // 演示特征：普通集合是"原址涂改"，迭代途中修改会触发 fail-fast（快速失败）异常——
        //          这正是写时复制要解决的问题
        System.out.println("【第四步】对照1：普通 ArrayList 边迭代边修改");
        List<String> plainList = new ArrayList<String>(Arrays.asList("张三", "李四", "王五"));
        try {
            for (String name : plainList) {
                if ("李四".equals(name)) {
                    plainList.add("赵六"); // 迭代途中修改：下一次 next() 立刻抛异常
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("    抛出了 ConcurrentModificationException（快速失败）："
                    + "普通集合不允许边读边写");
        }

        // ---- 第五步：对照2 JDK 的 CopyOnWriteArrayList，行为与手写版一致 ----
        // 演示特征：JDK 现成实现——迭代途中 add 不抛异常，迭代器看到的是迭代开始时的旧快照
        System.out.println("\n【第五步】对照2：JDK 的 CopyOnWriteArrayList（手写版行为与它一致）");
        CopyOnWriteArrayList<String> jdkList = new CopyOnWriteArrayList<String>(
                Arrays.asList("张三", "李四", "王五"));
        for (String name : jdkList) {
            System.out.println("    迭代读到：" + name);
            if ("李四".equals(name)) {
                jdkList.add("赵六"); // 写时复制：迭代不受影响，也不抛异常
            }
        }
        System.out.println("    迭代结束不抛异常，最终名单：" + jdkList
                + "（迭代期间看到的始终是 3 人旧快照）");

        System.out.println("\n==================================================");
        System.out.println("总结：写时复制 = 读零阻塞 + 写整表复制，适合配置列表、事件监听器列表等读多写少场景");
        System.out.println("（JDK 的 CopyOnWriteArrayList、Spring 的事件监听器集合都是这个思想）");
    }
}
