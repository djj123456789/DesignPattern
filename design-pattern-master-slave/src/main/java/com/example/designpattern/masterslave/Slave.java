package com.example.designpattern.masterslave;

/**
 * 【主从模式】(Master/Slave，架构模式)——从节点：只负责"干活"，算完把结果汇报给主节点
 * 意图：把一个大任务拆成小块分给多个从节点并行执行，主节点负责拆、派、收；
 *      从节点只关心"把手头这一块算好"，其余一概不管。
 * 角色：从节点（Slave）——主从模式中的执行者，干完活向上汇报结果。
 * 类结构：持有一个名字（演示输出用）；compute(int[]) 计算本块数字之和并返回；
 *         被主节点 Master 顺序或并行分派，结果由主节点 collect 汇总。
 * 设计思路：从节点是"无状态执行者"——只根据输入计算输出，不保存任何任务级状态，
 *         因此同一批从节点可以反复接活；每个从节点都可以跑在独立线程上（并行执行），
 *         从节点数量即并行度，加机器（加从节点）就能扩容（水平扩展：通过增加节点数量提升能力）。
 * 适用场景：MapReduce 的 Worker（每台机器算自己分片）、MySQL 主从复制中的从库（只干
 *         复制/读的活）、科学计算的任务分片执行。
 * 通俗理解：从节点就是包工头手下的"工人"——包工头（主节点）把活儿切成块分下来，
 *         工人只管埋头把自己这块干完，把结果报上去；工人越多，同一批活儿干得越快。
 */
public class Slave {

    /** 从节点名字（演示输出用，无业务含义） */
    private final String name;

    /**
     * 构造从节点
     * @param name 从节点名字
     */
    public Slave(String name) {
        this.name = name;
    }

    /**
     * 计算本块任务：把任务块里所有数字累加求和
     * @param chunk 主节点分派的数字块（本从节点负责的这一小块任务）
     * @return 本块数字之和（用 long 接收：100000 个数的和可能超过 int 上限，避免溢出）
     */
    public long compute(int[] chunk) {
        // 逐项累加：从节点的全部工作就是算好自己这一块
        long sum = 0L;
        for (int value : chunk) {
            sum += value;
        }
        return sum;
    }

    /**
     * 查询从节点名字
     * @return 从节点名字
     */
    public String getName() {
        return name;
    }
}
