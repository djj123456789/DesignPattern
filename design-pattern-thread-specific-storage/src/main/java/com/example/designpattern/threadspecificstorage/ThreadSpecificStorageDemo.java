package com.example.designpattern.threadspecificstorage;

/**
 * 【线程特有存储模式】(Thread-Specific Storage，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ClientThread（访问者线程——先存后取线程特有数据）、User（线程特有数据）、UserContext（ThreadLocal 容器——每线程一格的正解）、SharedUserContext（静态字段容器——反例）等模式角色组装起来跑一遍
 * 类结构：ThreadSpecificStorageDemo 扮演编排者：先用静态字段反例（SharedUserContext）演"串号现场"，
 *      再用 ThreadLocal 正解（UserContext + BusinessService）演"互不干扰"，同一时序、两相对比。
 * 设计思路：演示分两幕——第一幕"公共衣帽架"：张三线程先存、李四线程后存、张三再取，
 *      故意制造交错时序让公共静态字段串号暴露无遗；第二幕"每人一格储物柜"：完全相同的时序，
 *      结果两人各取各的——用同一个 ClientThread 类配不同柜子，差异只能归因于存储方案本身。
 * 适用场景：教学演示，直观对比"静态字段 vs ThreadLocal"在并发下的隔离性。
 * 运行方式：java com.example.designpattern.threadspecificstorage.ThreadSpecificStorageDemo
 * 通俗理解：更衣室储物实验——第一幕只有公共衣帽架，两个人错峰挂取外套，张三回来摸到了李四的；
 *      第二幕换成每人一格储物柜，同样的错峰存取，各摸各的——同样的动作，柜子不同，结果天壤之别。
 */
public class ThreadSpecificStorageDemo {

    /**
     * 程序入口：同一交错时序先后用"静态字段"与"ThreadLocal"各演一遍，对比串号与否
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/join 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 线程特有存储模式（Thread-Specific Storage）演示 ==========");
        System.out.println("时序设计：张三线程先存、忙 300ms 再取；李四线程 100ms 后存、忙 300ms 再取\n");

        // ================= 第一幕：静态字段反例 =================
        // 演示特征：公共静态字段只有一个"柜子"，李四一存就把张三的挤掉了；
        //          张三 300ms 后取出，拿到的是李四——串号现场
        System.out.println("【第一幕】反例：静态普通字段 SharedUserContext（所有线程共用一个柜子）");
        Thread t1 = new Thread(new ClientThread("张三线程", new User("张三", 28), 300, false), "张三线程");
        Thread t2 = new Thread(new ClientThread("李四线程", new User("李四", 32), 300, false), "李四线程");
        t1.start();
        Thread.sleep(100); // 等张三存完、李四再存：正好覆盖公共柜子里的张三
        t2.start();
        t1.join();
        t2.join();
        System.out.println("——第一幕结论：张三取出的是李四的用户，公共字段串号实锤——");

        // ================= 第二幕：ThreadLocal 正解 =================
        // 演示特征：完全相同的交错时序，但每人一格私有柜（ThreadLocal）；
        //          张三取出张三、李四取出李四，业务各自办理——线程特有存储的隔离性
        System.out.println("\n【第二幕】正解：ThreadLocal 私有储物柜 UserContext（每线程一格，互不干扰）");
        Thread t3 = new Thread(new ClientThread("张三线程", new User("张三", 28), 300, true), "张三线程");
        Thread t4 = new Thread(new ClientThread("李四线程", new User("李四", 32), 300, true), "李四线程");
        t3.start();
        Thread.sleep(100); // 同样的交错时序：李四在张三取出前也存了自己的用户
        t4.start();
        t3.join();
        t4.join();
        System.out.println("——第二幕结论：各取各的用户，业务办理各自独立，互不串号——");

        System.out.println("\n==================================================");
        System.out.println("总结：跟线程走的数据（当前用户/当前事务/请求上下文）用 ThreadLocal 存，"
                + "用完记得 remove；共用静态字段必串号");
    }
}
