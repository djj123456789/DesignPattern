package com.example.designpattern.forkjoin;

import java.util.concurrent.RecursiveTask;

/**
 * 【分而治之模式】(Fork/Join，并发模式)——求和任务（SumTask）：可递归拆分的计算任务
 * 职责：计算区间 [start, end) 内所有整数的和；区间大于阈值就拆成左右两半，
 *      左半边 fork 出去交给其他线程并行算，右半边自己算（任务窃取优化），
 *      最后 join 汇合两半结果——大任务化整为零、算完归总。
 * 角色：可分解任务（ForkJoinTask）——继承 JDK 的 RecursiveTask&lt;Long&gt;
 *      （带返回值的分治任务，fork 是"分出去"、join 是"收回来"）。
 * 类结构：字段 start/end/threshold/verbose（区间、拆分阈值、是否打印拆分细节）；
 *      compute() 是递归核心：区间小于等于阈值 → 直接 for 循环串行求和；
 *      否则对半拆分、fork 左半边、compute 右半边、join 汇总。
 * 设计思路：分治三要素——分（拆两半）、治（小到阈值就串行算）、合（join 汇总）。
 *      阈值决定拆多细：太大则并行度不足，太小则拆分与调度开销盖过收益；
 *      JDK 官方建议单任务计算量在 100~10000 次基本运算之间。
 * 适用场景：JDK ForkJoinPool 是 parallelStream（并行流）的底层引擎；
 *      大数组排序（Arrays.parallelSort）、MapReduce 大数据处理、
 *      递归树遍历求和都是典型分治场景。
 * 通俗理解：搬砖——一块大砖太重，掰成两半，每半再掰……掰到每人搬得动的大小
 *      就自己搬；最后把所有人力气合起来就是总工程量。掰到多小才停？
 *      就是阈值：再掰下去省的时间还不如掰砖本身花的时间。
 */
public class SumTask extends RecursiveTask<Long> {

    private static final long serialVersionUID = 1L; // ForkJoinTask 要求可序列化，约定固定版本号

    /** 求和区间起点（含） */
    private final int start;

    /** 求和区间终点（不含），求和区间即 [start, end) */
    private final int end;

    /** 拆分阈值：区间长度超过它才继续拆 */
    private final int threshold;

    /** 是否打印拆分细节：细粒度拆分时子任务太多，关闭打印避免刷屏 */
    private final boolean verbose;

    /**
     * 构造求和任务
     *
     * @param start     区间起点（含）
     * @param end       区间终点（不含）
     * @param threshold 拆分阈值：区间长度 <= 阈值时不再拆分，直接串行求和
     * @param verbose   是否打印拆分与串行计算细节
     */
    public SumTask(int start, int end, int threshold, boolean verbose) {
        this.start = start;
        this.end = end;
        this.threshold = threshold;
        this.verbose = verbose;
    }

    /**
     * 分治核心：够小就串行算，太大就拆两半 fork 出去并行算再 join 汇总
     *
     * @return 区间 [start, end) 的整数和
     */
    @Override
    protected Long compute() {
        int length = end - start;
        if (length <= threshold) {
            // 治：区间小到阈值以内，不再拆分，直接串行算（掰不动就自己搬）
            long sum = 0;
            for (int i = start; i < end; i++) {
                sum += i;
            }
            if (verbose) {
                System.out.println("    [SumTask] " + Thread.currentThread().getName()
                        + " 区间 [" + start + ", " + end + ") 够小，串行求和 = " + sum);
            }
            return sum;
        }
        // 分：把大区间对半拆成左右两个子任务（大砖掰两半）
        int middle = start + length / 2;
        if (verbose) {
            System.out.println("    [SumTask] 区间 [" + start + ", " + end + ") 太大，拆成 ["
                    + start + ", " + middle + ") 和 [" + middle + ", " + end + ")");
        }
        SumTask leftTask = new SumTask(start, middle, threshold, verbose);
        SumTask rightTask = new SumTask(middle, end, threshold, verbose);
        leftTask.fork();                          // 左半边 fork 出去：放进工作队列，由其他线程"窃取"并行执行
        Long rightResult = rightTask.compute();   // 右半边自己直接算：少一次 fork 往返，JDK 推荐的优化
        Long leftResult = leftTask.join();        // 合：join 左半边——没算完就阻塞等，算完拿结果
        return leftResult + rightResult;          // 两半之和就是整个区间的和
    }
}
