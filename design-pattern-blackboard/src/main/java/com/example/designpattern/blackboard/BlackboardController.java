package com.example.designpattern.blackboard;

import java.util.List;

/**
 * 【黑板】（Blackboard，架构类）——控制器：循环巡视各专家，谁 canContribute 就调用谁 contribute
 * 角色：控制器（Controller），黑板模式三大角色之一（黑板/知识源/控制器）。
 * 类结构：持有黑板与专家列表，核心方法 solve() 循环巡视——
 *         每一轮逐个询问专家 canContribute，能贡献的就调用 contribute 并计数，
 *         整轮无人贡献则判定"解空间收敛"结束循环；另设最大轮数上限防止意外死循环。
 * 设计思路：控制器是"调度员"而非"求解者"——它不懂任何领域知识，
 *         只负责公平地反复询问专家、组织接力；专家贡献会改变黑板状态，
 *         从而改变其他专家下一轮的 canContribute 结果，如此多轮迭代，
 *         黑板上数据逐步齐全（解空间逐步收敛）直到无人能再贡献。
 * 适用场景：语音识别系统的调度控制模块、多 Agent 协作系统（多个自治程序协作求解）
 *         的中心调度器。
 * 通俗理解：就像"会诊现场的护士长"——她不懂医，只负责一轮一轮挨个问专家
 *         "现在有新情况了，您能出手吗"；专家出手后病情（黑板）变化，
 *         下一轮接着问，直到所有专家都说"我看完了"（收敛），会诊结束。
 */
public class BlackboardController {

    /** 最大巡视轮数：防止意外情况下死循环（教学保险丝） */
    private static final int MAX_ROUNDS = 10;

    /** 共享黑板 */
    private final Blackboard blackboard;

    /** 参与协作的专家列表 */
    private final List<KnowledgeSource> experts;

    /**
     * 构造控制器：绑定黑板与专家团队
     * @param blackboard 共享黑板
     * @param experts    知识源（专家）列表
     */
    public BlackboardController(Blackboard blackboard, List<KnowledgeSource> experts) {
        this.blackboard = blackboard;
        this.experts = experts;
    }

    /**
     * 启动协作求解：循环巡视专家，直到某轮无人贡献（解空间收敛）或达到轮数上限
     */
    public void solve() {
        int round = 0;
        while (round < MAX_ROUNDS) {
            round++;
            System.out.println("--- 第 " + round + " 轮巡视：逐个询问专家 canContribute ---");
            int contributions = 0;
            // 每轮按顺序询问所有专家：能贡献就贡献（贡献会改变黑板，影响后面专家的判断）
            for (KnowledgeSource expert : experts) {
                if (expert.canContribute(blackboard)) {
                    expert.contribute(blackboard);
                    contributions++;
                } else {
                    System.out.println("  [" + expert.getName() + "] 当前无贡献（所需数据不满足，或该领域结果已产出）");
                }
            }
            // 整轮无人贡献：解空间已收敛，协作结束
            if (contributions == 0) {
                System.out.println("--- 本轮无任何专家贡献：解空间收敛，协作求解结束 ---");
                break;
            }
        }
        System.out.println("--- 最终黑板状态 ---");
        blackboard.printAll();
    }
}
