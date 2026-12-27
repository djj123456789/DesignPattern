package com.example.designpattern.bulkhead;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【舱壁隔离模式】(Bulkhead，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Bulkhead（舱壁——按业务分组的独立小线程池）、OrderService（订单舱慢任务——800ms）、UserService（用户舱快任务——100ms）等模式角色组装起来跑一遍
 * 类结构：BulkheadDemo 扮演编排者：创建两舱室（订单舱/用户舱各 2 线程）→
 *      订单舱先被 6 个 800ms 慢任务塞满 → 紧接着投 3 个 100ms 用户快任务，
 *      观察用户任务在订单舱塞车时依然 ~100ms 办完（隔离生效）；
 *      最后用无隔离的单一 4 线程公共池复演同样 6 慢 + 3 快，
 *      观察用户任务被拖到 ~800ms 才开工（级联故障）。
 * 设计思路：同样的任务、同样的数量，只改变"有无舱壁"这一个变量，
 *      用相对时间戳对比两组用户任务的响应速度——隔离的价值一目了然；
 *      所有 sleep 时长固定，输出确定可读。
 * 适用场景：教学演示，直观展示资源隔离防止级联故障的效果。
 * 运行方式：java com.example.designpattern.bulkhead.BulkheadDemo
 * 通俗理解：对比两条船——有隔水舱的船：订单舱进水（慢任务排长队），
 *      用户舱照常干活；没有隔水舱的船：一个舱进水，全船进水
 *      （慢任务占满公共线程池，快任务跟着遭殃）。
 */
public class BulkheadDemo {

    /**
     * 程序入口：五步演示舱壁隔离的"一舱进水、他舱无恙"与无隔离的级联故障对照
     *
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 主线程 sleep/awaitTermination 被中断
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 舱壁隔离模式(Bulkhead)演示 ==========");
        System.out.println("船舱隔水：订单舱进水（慢任务占满），用户舱不受影响\n");

        // ---- 第一步：创建两舱室 ----
        // 演示特征：订单舱与用户舱各 2 个线程，线程资源按业务分组私有化——
        //          每个舱室就是一个独立小线程池
        System.out.println("【第一步】创建舱壁：订单舱（2 线程）+ 用户舱（2 线程）");
        Bulkhead bulkhead = new Bulkhead();
        bulkhead.addCabin("订单舱", 2).addCabin("用户舱", 2);
        long t0 = System.currentTimeMillis();

        // ---- 第二步：订单舱先被 6 个慢任务塞满 ----
        // 演示特征：订单舱只有 2 个线程，6 个 800ms 慢任务只能 2 个在办、4 个排队，
        //          订单舱立刻"进水"——但这只堵住订单舱自己
        System.out.println("\n【第二步】向订单舱投 6 个慢任务（每个 800ms），订单舱被占满");
        for (int i = 1; i <= 6; i++) {
            bulkhead.submit("订单舱", new OrderService(i, t0));
        }

        // ---- 第三步：订单舱塞车的同时，向用户舱投 3 个快任务 ----
        // 演示特征：订单舱已排长队，但用户舱的 3 个快任务（每个 100ms）几乎立即开工、
        //          约 100ms 就全部办完——资源隔离：一个舱进水，别的舱不受影响
        Thread.sleep(200); // 让订单舱先转起来，场景更真实
        System.out.println("\n【第三步】订单舱塞车的同时，向用户舱投 3 个快任务（每个 100ms）");
        for (int i = 1; i <= 3; i++) {
            bulkhead.submit("用户舱", new UserService(i, t0));
        }

        // ---- 第四步：收尾统计 ----
        // 演示特征：观察相对时间戳——用户任务在约 200~400ms 处办完；
        //          订单任务要排到约 2400ms 才全部办完——两组互不干扰
        boolean done = bulkhead.shutdown(15000);
        System.out.println("\n【第四步】全部收工（" + (done ? "正常关闭" : "超时")
                + "），舱壁版总耗时 " + (System.currentTimeMillis() - t0)
                + "ms：用户舱在订单舱塞车期间照样 ~100ms 快速响应");

        // ---- 第五步：对照 无隔离的单一公共线程池 ----
        // 演示特征：同样的 6 慢 + 3 快丢进一个 4 线程公共池：4 个慢任务先占满全部线程，
        //          3 个快任务只能排在慢任务后面，约 800ms 后才开工——级联故障：
        //          一个模块变慢，拖垮整条链路
        System.out.println("\n【第五步】对照：无隔离的单一公共线程池（4 线程）办同样 6 慢 + 3 快");
        long t1 = System.currentTimeMillis();
        ExecutorService sharedPool = Executors.newFixedThreadPool(4);
        for (int i = 1; i <= 6; i++) {
            sharedPool.execute(new OrderService(i, t1));
        }
        for (int i = 1; i <= 3; i++) {
            sharedPool.execute(new UserService(i, t1));
        }
        sharedPool.shutdown();
        sharedPool.awaitTermination(15, TimeUnit.SECONDS);
        System.out.println("\n    公共池总耗时 " + (System.currentTimeMillis() - t1)
                + "ms：用户任务被迫排在慢任务后面（约 800ms 后才开工），响应被拖垮");

        System.out.println("\n==================================================");
        System.out.println("总结：舱壁 = 按业务分组的独立线程池，资源隔离防止级联故障（一个舱进水，船不沉）；");
        System.out.println("生产对照：Resilience4j Bulkhead、Hystrix 线程池隔离（每个下游依赖一个独立线程池）。");
    }
}
