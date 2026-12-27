package com.example.designpattern.forkjoin;

import java.util.concurrent.ForkJoinPool;

/**
 * 【分而治之模式】(Fork/Join，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 ForkJoinPool（分治线程池——自动管理线程数）、SumTask（递归求和任务——超过阈值拆两半、fork 并行、join 汇总）等模式角色组装起来跑一遍
 * 类结构：ForkJoinDemo 扮演编排者：求 1 + 2 + ... + 5 亿的和，
 *      依次用普通 for 循环（串行基准）、ForkJoinPool 粗粒度拆分、细粒度拆分
 *      三种算法各算一遍，比对耗时与结果。
 * 设计思路：数学公式 (N*(N+1)/2) 作为标准答案，三种算法结果必须与之一致——
 *      这是分治正确性的验收标准；阈值一粗一细两次拆分，
 *      演示"拆分粒度"这个分治关键参数对性能的影响。
 * 适用场景：教学演示，直观展示 ForkJoinPool 拆分-并行-汇总的完整过程。
 * 运行方式：java com.example.designpattern.forkjoin.ForkJoinDemo
 * 通俗理解：同样搬 5 亿块砖——方案一是请一个人从头搬到尾（for 循环）；
 *      方案二是把砖堆掰成 10 份请人分头搬（粗阈值）；
 *      方案三是掰成 100 份分头搬（细阈值）；
 *      最后核对三种方案的砖数都一样，才算搬对。
 */
public class ForkJoinDemo {

    /**
     * 程序入口：四种计算方式（含公式标准答案）求和对比，验证结果一致
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 分而治之模式(Fork/Join)演示 ==========");
        final int N = 500000000;              // 题目规模：1 到 5 亿求和
        final int COARSE_THRESHOLD = 50000000; // 粗粒度阈值：拆成约 10 个子任务
        final int FINE_THRESHOLD = 5000000;    // 细粒度阈值：拆成约 100 个子任务
        long expected = (long) N * (N + 1) / 2; // 高斯求和公式：标准答案
        System.out.println("题目：求 1 + 2 + ... + " + N + " 的和，数学公式标准答案 = " + expected + "\n");

        // ---- 第一步：普通 for 循环串行求和（基准） ----
        // 演示特征：单线程从头加到尾，只有 1 个 CPU 核心在忙、其余核心闲着——
        //          这正是分而治之要解决的"人多活少分配不均"问题
        long t0 = System.currentTimeMillis();
        long serialSum = 0;
        for (int i = 1; i <= N; i++) {
            serialSum += i;
        }
        long serialMillis = System.currentTimeMillis() - t0;
        System.out.println("【第一步】普通 for 循环串行求和：结果 = " + serialSum
                + "，耗时 " + serialMillis + "ms\n");

        ForkJoinPool pool = new ForkJoinPool(); // JDK 分治线程池：线程数自动管理
        try {
            // ---- 第二步：ForkJoinPool 粗粒度拆分 ----
            // 演示特征：大任务超过阈值就拆两半，左半边 fork 出去并行算、右半边自己算，
            //          最后 join 汇总（分而治之：拆到足够小再串行执行，线程数由池自动管理）
            System.out.println("【第二步】ForkJoinPool 粗粒度拆分（阈值 " + COARSE_THRESHOLD + "，约 10 个子任务）：");
            long t1 = System.currentTimeMillis();
            long forkJoinSum = pool.invoke(new SumTask(1, N + 1, COARSE_THRESHOLD, true));
            long forkJoinMillis = System.currentTimeMillis() - t1;
            System.out.println("    结果 = " + forkJoinSum + "，耗时 " + forkJoinMillis + "ms\n");

            // ---- 第三步：细粒度拆分对比 ----
            // 演示特征：阈值调小 → 拆得更碎、子任务更多；并行度上升但拆分/调度开销也上升，
            //          演示"阈值大小影响性能"这个分治关键参数（本步关闭细节打印避免刷屏）
            System.out.println("【第三步】细粒度拆分（阈值 " + FINE_THRESHOLD + "，约 100 个子任务，不打印拆分细节）：");
            long t2 = System.currentTimeMillis();
            long fineSum = pool.invoke(new SumTask(1, N + 1, FINE_THRESHOLD, false));
            long fineMillis = System.currentTimeMillis() - t2;
            System.out.println("    结果 = " + fineSum + "，耗时 " + fineMillis + "ms\n");

            // ---- 第四步：结果一致性验证 ----
            // 演示特征：无论拆多拆少、并行还是串行，结果必须与数学公式一致——
            //          这是分治正确性的验收标准
            boolean allEqual = (serialSum == forkJoinSum)
                    && (serialSum == fineSum)
                    && (serialSum == expected);
            System.out.println("【第四步】一致性验证：串行 / 粗拆分 / 细拆分 / 公式答案 四种结果全部一致？" + allEqual);
        } finally {
            pool.shutdown(); // 用完关闭池（池内是守护线程，不关程序也会退出，但好习惯要关）
        }

        System.out.println("\n==================================================");
        System.out.println("总结：JDK 的 ForkJoinPool 就是 parallelStream（并行流）的底层引擎；");
        System.out.println("它用工作窃取（白话：干完自己活的线程去偷别人队列里的活）自动均衡负载，线程数自动管理。");
    }
}
