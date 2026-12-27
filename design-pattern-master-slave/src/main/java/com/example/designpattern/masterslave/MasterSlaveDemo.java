package com.example.designpattern.masterslave;

import java.util.concurrent.ExecutionException;

/**
 * 【主从模式】(Master/Slave，架构模式)——演示客户端：把 1..100000 求和的大任务拆成块，
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Master（主节点）、Slave（从节点）等模式角色组装起来跑一遍
 * 先看主节点顺序分派（变体一），再看线程池并行分派（变体二），最后演示从节点水平扩展。
 * 类结构：MasterSlaveDemo 扮演编排者：创建主节点 Master（内置从节点 Slave 列表），
 *         调 splitTask 拆任务、dispatchSequentially/dispatchParallel 分派、collect 汇总，
 *         与高斯求和公式比对验证正确性。
 * 设计思路：分五步演示——(1) 主节点把 1..100000 拆成 4 块；(2) 变体一顺序分派看"主调度、从执行"；
 *         (3) 变体二并行分派并与顺序版对比耗时；(4) collect 汇总并与数学公式互验；
 *         (5) 换 8 个从节点拆 8 块再并行——主从代码零修改即完成水平扩展。
 * 适用场景：教学演示，直观对比顺序与并行两种分派方式，验证"拆、派、收"分工。
 * 运行方式：java com.example.designpattern.masterslave.MasterSlaveDemo
 * 通俗理解：看包工头接了个"1 加到 10 万"的大工程——先把活儿切成 4 块（拆），
 *         先自己一块一块派给 4 个工人轮流干（顺序），再改成 4 个工人同时干（并行），
 *         最后把 4 人报上来的数一加（汇总）交差；嫌慢就雇 8 个工人切 8 块，流程照旧。
 */
public class MasterSlaveDemo {

    /**
     * 程序入口：演示主从模式——主拆任务、主派任务、从执行、主汇总，并对比顺序/并行与水平扩展
     * @param args 命令行参数（本演示不使用）
     * @throws InterruptedException 并行分派等待线程池时被中断
     * @throws ExecutionException   从节点计算任务抛出异常
     */
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("========== 主从模式（Master/Slave）演示 ==========");
        System.out.println("玩法：包工头把「1 加到 10 万」拆成块派给工人算，算完汇总——拆、派、收\n");

        // 1. 主节点拆分大任务：把 1..100000 切成 4 块
        //    演示特征：主负责拆任务——主节点自己不计算，只做拆分/派发/汇总三件事
        System.out.println("【第一步】主节点（包工头）把 1..100000 拆成 4 块");
        Master master = new Master(4);
        int[][] chunks = master.splitTask(1, 100000, 4);
        for (int i = 0; i < chunks.length; i++) {
            System.out.println("  第 " + (i + 1) + " 块：[" + chunks[i][0] + " .. "
                    + chunks[i][chunks[i].length - 1] + "]（" + chunks[i].length + " 个数）");
        }
        System.out.println();

        // 2. 变体一：顺序分派——主节点一块一块派，同一时刻只有一个从节点在干活
        //    演示特征：主负责调度、从负责执行——主只派活不干活；从节点干完一块再领下一块
        System.out.println("【第二步】变体一：顺序分派（同一时刻只有一个从节点干活）");
        long seqStart = System.currentTimeMillis();
        long[] seqPartials = master.dispatchSequentially(chunks);
        long seqCost = System.currentTimeMillis() - seqStart;
        System.out.println("  >> 顺序分派耗时：" + seqCost + " 毫秒\n");

        // 3. 变体二：并行分派——线程池开 4 个线程，4 个从节点同时各算一块
        //    演示特征：从节点并行执行——每块任务跑在独立线程上，发挥多核并行能力
        System.out.println("【第三步】变体二：并行分派（4 个从节点同时干活）");
        long parStart = System.currentTimeMillis();
        long[] parPartials = master.dispatchParallel(chunks);
        long parCost = System.currentTimeMillis() - parStart;
        System.out.println("  >> 并行分派耗时：" + parCost + " 毫秒");
        System.out.println("  >> 对比：顺序 " + seqCost + " 毫秒 vs 并行 " + parCost + " 毫秒");
        System.out.println("  >> 说明：本演示任务量很小，线程创建开销可能让并行反而略慢——"
                + "主从并行的收益在大任务、多从节点时才显著\n");

        // 4. 汇总结果：主节点统一收口，并与数学公式互验
        //    演示特征：主负责汇总——各从节点只交部分和，最终结果由主节点 collect 统一算出
        System.out.println("【第四步】主节点汇总结果，并与高斯求和公式互验");
        long total = master.collect(parPartials);
        long expected = 100000L * (100000L + 1L) / 2L;
        System.out.println("  4 个从节点部分和汇总：" + total);
        System.out.println("  数学公式 n(n+1)/2 结果：" + expected);
        System.out.println("  >> 两者一致：" + (total == expected) + "（验证从节点算得对、主节点汇得对）\n");

        // 5. 水平扩展：从 4 个从节点拆 4 块，换成 8 个从节点拆 8 块
        //    演示特征：从节点可水平扩展——只改变"从节点数量与拆块数"两个参数，
        //    主从代码（splitTask/dispatch/collect）一行不改，并行度翻倍
        System.out.println("【第五步】水平扩展：换成 8 个从节点、拆 8 块并行");
        Master bigMaster = new Master(8);
        int[][] bigChunks = bigMaster.splitTask(1, 100000, 8);
        long[] bigPartials = bigMaster.dispatchParallel(bigChunks);
        long bigTotal = bigMaster.collect(bigPartials);
        System.out.println("  >> 8 从节点汇总结果：" + bigTotal + "（与 4 从节点一致："
                + (bigTotal == expected) + "）——加从节点不改主从代码，扩容即改参数\n");

        // 6. 对照真实世界
        //    演示特征：模式在真实系统中的落地——"主调度、从执行、主汇总"随处可见
        System.out.println("【第六步】对照真实世界");
        System.out.println("  - MapReduce：Master 调度任务分片，多台 Worker（从节点）并行计算，最后 Reduce 汇总");
        System.out.println("  - MySQL 主从复制：主库负责写并下发变更，从库复制/分担读——主从各司其职");
        System.out.println("  - 本模块设计：Master=拆+派+收，Slave=算，从节点数量=并行度，可水平扩展");

        System.out.println("\n==================================================");
        System.out.println("总结：主从模式=主节点只调度不干活（拆、派、收），从节点只干活不操心（算），从节点可水平扩展");
    }
}
