package com.example.designpattern.masterslave;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * 【主从模式】(Master/Slave，架构模式)——主节点：拆任务、派任务、收结果三件事的调度中枢
 * 意图：主节点自己不算账，只负责"拆、派、收"——把大任务 splitTask 拆成小块，
 *      dispatch 分发给从节点执行，collect 把各从节点的部分结果汇总成最终结果。
 * 角色：主节点（Master）——主从模式中的调度者与汇总者。
 * 类结构：持有从节点列表 slaves；splitTask() 拆分任务、dispatchSequentially() 顺序分派（变体一）、
 *         dispatchParallel() 线程池并行分派（变体二）、collect() 汇总部分结果；
 *         被客户端（MasterSlaveDemo）调用，与 Slave 协作。
 * 设计思路：主从分离——主节点面向 Slave 列表调度，不亲自执行计算逻辑；
 *         变体一逐个调用从节点（同一时刻只有一个从在干活），变体二用线程池让
 *         每个从节点各领一块并行计算（真正发挥多核）。拆块数与从节点数解耦：
 *         块比节点多时按"轮询"方式分派（块号对节点数取模），从节点干完一块领下一块。
 *         部分结果收齐后由 collect 统一汇总——"各算各的、主统一收口"。
 * 适用场景：MapReduce（Master 调度 JobTracker/TaskTracker 分片计算）、并行求和/统计、
 *         分布式任务调度（主节点派单、从节点执行）。
 * 通俗理解：主节点就是"包工头"——接到大工程（大任务），先切块（splitTask），
 *         再派给手下的工人（从节点）各干各的（dispatch），最后把各人交上来的数一加（collect），
 *         工程就算完事。想干得更快，多雇几个工人（加从节点）就行，包工头的派活流程不用变。
 */
public class Master {

    /** 手下从节点列表：从节点数量即最大并行度（并行度：同一时刻最多有多少个从节点同时干活） */
    private final List<Slave> slaves;

    /**
     * 构造主节点，并组建指定数量的从节点
     * @param slaveCount 从节点数量
     */
    public Master(int slaveCount) {
        slaves = new ArrayList<Slave>();
        for (int i = 1; i <= slaveCount; i++) {
            slaves.add(new Slave("从节点" + i));
        }
    }

    /**
     * 拆分大任务：把 [start, end] 的连续数字序列切成 chunkCount 块（每块是一小段连续数字）
     * @param start      起始数字（含）
     * @param end        结束数字（含）
     * @param chunkCount 要切成的块数
     * @return 任务块数组，每块是一个 int 数组（一小段连续数字）
     */
    public int[][] splitTask(int start, int end, int chunkCount) {
        // 把总数按块数均分：前 remainder 块各多分 1 个数，保证所有数字恰好分完
        int total = end - start + 1;
        int baseSize = total / chunkCount;
        int remainder = total % chunkCount;
        int[][] chunks = new int[chunkCount][];
        int cursor = start;
        for (int i = 0; i < chunkCount; i++) {
            int size = baseSize + (i < remainder ? 1 : 0);
            int[] chunk = new int[size];
            for (int j = 0; j < size; j++) {
                chunk[j] = cursor + j;
            }
            chunks[i] = chunk;
            cursor += size;
        }
        return chunks;
    }

    /**
     * 变体一：顺序分派——主节点按顺序把每一块派给从节点，一块算完再派下一块（同一时刻只有一个从节点在干活）
     * @param chunks 已拆分好的任务块
     * @return 各从节点交回的部分结果数组（与任务块一一对应）
     */
    public long[] dispatchSequentially(int[][] chunks) {
        long[] partials = new long[chunks.length];
        for (int i = 0; i < chunks.length; i++) {
            // 按块号轮询派给从节点（块号对从节点数取模）：块比节点多时，从节点干完一块领下一块
            Slave slave = slaves.get(i % slaves.size());
            long partial = slave.compute(chunks[i]);
            System.out.println("  [主节点] 派第 " + (i + 1) + " 块（" + chunks[i].length + " 个数）给 "
                    + slave.getName() + "，交回部分和：" + partial);
            partials[i] = partial;
        }
        return partials;
    }

    /**
     * 变体二：并行分派——线程池开多个线程，每个从节点各领一块同时计算（发挥多核并行能力）
     * @param chunks 已拆分好的任务块
     * @return 各从节点交回的部分结果数组（与任务块一一对应）
     * @throws InterruptedException 等待线程池任务时被中断
     * @throws ExecutionException   从节点计算任务抛出异常
     */
    public long[] dispatchParallel(int[][] chunks) throws InterruptedException, ExecutionException {
        // 线程池：线程数取"块数与从节点数的较小值"，每个从节点对应一个并发执行单元
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(chunks.length, slaves.size()));
        try {
            // 为每一块登记一个计算任务（Callable 表示"有返回值的任务"），先全部提交、再统一收结果
            List<Future<Long>> futures = new ArrayList<Future<Long>>();
            for (int i = 0; i < chunks.length; i++) {
                final int index = i;
                final int[] chunk = chunks[i];
                final Slave slave = slaves.get(i % slaves.size());
                System.out.println("  [主节点] 派第 " + (i + 1) + " 块（" + chunk.length + " 个数）给 "
                        + slave.getName() + "（并行计算中...）");
                futures.add(pool.submit(new Callable<Long>() {
                    @Override
                    public Long call() {
                        // 从节点在自己的线程里计算本块——多个从节点同时干活
                        return slave.compute(chunk);
                    }
                }));
            }
            // Future.get() 阻塞等待该任务的结果：按提交顺序收结果（收齐之前主节点在此等待）
            long[] partials = new long[chunks.length];
            for (int i = 0; i < futures.size(); i++) {
                long partial = futures.get(i).get();
                partials[i] = partial;
                System.out.println("  [主节点] 收到 " + slaves.get(i % slaves.size()).getName()
                        + " 的部分和：" + partial);
            }
            return partials;
        } finally {
            // 温和停机：已提交的任务跑完后线程池退出（不再接新任务）
            pool.shutdown();
        }
    }

    /**
     * 汇总结果：把所有从节点交回的部分结果加起来，得到最终结果
     * @param partials 各从节点的部分结果数组
     * @return 最终汇总结果
     */
    public long collect(long[] partials) {
        // 主节点统一收口：所有部分和相加即最终答案
        long total = 0L;
        for (long partial : partials) {
            total += partial;
        }
        return total;
    }

    /**
     * 查询从节点数量
     * @return 从节点个数
     */
    public int getSlaveCount() {
        return slaves.size();
    }
}
