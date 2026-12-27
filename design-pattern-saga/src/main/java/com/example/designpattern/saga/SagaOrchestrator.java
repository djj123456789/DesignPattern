package com.example.designpattern.saga;

import java.util.ArrayList;
import java.util.List;

/**
 * 【SAGA 模式】（Saga，架构类）——编排器：按顺序指挥各步骤执行，失败时按逆序指挥补偿（回滚）
 * 意图：把长事务拆成多个局部事务顺序执行，任一步失败则按逆序补偿已成功的步骤，保证最终一致性。
 * 角色：编排器（Orchestrator）——接力队的“总指挥”，手里拿着步骤清单，谁先谁后、谁摔了怎么补救，全听它的。
 * 类结构：持步骤清单 List&lt;SagaStep&gt;，addStep() 添加步骤，execute() 是核心编排逻辑：
 *         顺序执行各步并记录进度，一旦某步失败，立即从“最后一步已成功的步骤”开始逆序调用 compensate()；
 *         被演示客户端 SagaDemo 调用。
 * 设计思路：编排式 SAGA（有一个中心指挥官统一安排每一步；与之相对的是协同式 SAGA——各步骤自己喊下一个，
 *         没有指挥官）把“流程怎么走、失败怎么办”集中在一处，流程清晰、易改易测；
 *         补偿顺序必须是逆序（后做的先撤销，像叠盘子：后放的先拿）——保证数据依赖关系正确；
 *         对比两阶段提交（2PC）：2PC 全程加锁等所有人表决，SAGA 每步先提交、失败再补偿，不阻塞、吞吐高。
 * 适用场景：微服务订单支付库存链路等需要明确流程编排的长事务。
 * Spring 对照：Seata SAGA 模式的状态机编排引擎做的是同一件事（执行 + 补偿的状态机）；
 *             Spring 本地事务的 @Transactional 是单库版（一个数据库事务全提交或全回滚），
 *             SAGA 是跨库版（多个数据库各自提交，失败靠补偿对齐）。
 * 通俗理解：接力搬箱子总指挥——拿着名单按顺序喊人搬（execute），谁摔了就按倒序喊前面的人
 *         按本子搬回去（compensate），最终箱子回到原点（最终一致）。
 */
public class SagaOrchestrator {

    /** 步骤清单：按添加顺序构成整个 SAGA 链条（正序执行） */
    private final List<SagaStep> steps = new ArrayList<SagaStep>();

    /**
     * 添加一个局部事务步骤（步骤按添加顺序执行）
     * @param step 局部事务步骤，如 OrderStep/PaymentStep/InventoryStep
     */
    public void addStep(SagaStep step) {
        steps.add(step);
    }

    /**
     * 编排执行整个 SAGA 流程：顺序执行各步骤；某步失败时，对“已成功的步骤”按逆序调用补偿（回滚）
     * 核心规则：失败步骤自己不补偿（它没提交成功）；补偿方向与执行方向相反（逆序：后做的先撤销）。
     *
     * @return true 表示所有步骤全部成功；false 表示某步失败、已触发逆序补偿
     */
    public boolean execute() {
        System.out.println("----- SAGA 流程开始（顺序执行各步骤）-----");
        for (int i = 0; i < steps.size(); i++) {
            SagaStep step = steps.get(i);
            boolean success = step.execute(); // 顺序执行第 i 步（正序：先下单、再扣款、最后扣库存）
            if (!success) {
                // 某步失败：立即触发补偿（回滚）——对“已成功的步骤”（下标 0 ~ i-1）按逆序逐个撤销
                System.out.println("!! 第 " + (i + 1) + " 步失败，开始逆序补偿前 " + i + " 个已成功的步骤（后做的先撤销）...");
                for (int j = i - 1; j >= 0; j--) {
                    steps.get(j).compensate(); // 逆序补偿：先撤销最后成功的那步，依次往前（像叠盘子：后放的先拿）
                }
                System.out.println("!! 补偿完成：已把前 " + i + " 步的数据改回原样，系统回到一致状态（最终一致）");
                System.out.println("----- SAGA 流程结束（失败 + 已补偿）-----");
                return false;
            }
        }
        System.out.println("===== 全部 " + steps.size() + " 步成功，整个事务完整提交，无需补偿 =====");
        return true;
    }
}
