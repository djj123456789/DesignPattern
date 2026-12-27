package com.example.designpattern.blackboard;

import java.util.ArrayList;
import java.util.List;

/**
 * 【黑板】（Blackboard，架构类）——演示：两个专家围绕黑板接力求解数字问题
 * 角色：客户端（Client），黑板模式的演示入口。
 * 类结构：先为数字 60 创建黑板并注册质因数分解、数位求和两位专家，
 *         由控制器驱动协作求解（专家一分解 → 专家二数位和与因子求和接力 → 收敛）；
 *         再换数字 28 复用同一批专家求解；最后用边界数字 1 展示
 *         "专家只懂自己领域、不适用就不参与"的收敛行为。
 * 设计思路：演示的核心看点有三——多专家协作（两个专家互不认识、只通过黑板间接配合）、
 *         各专家只懂自己领域（质因数分解专家对 1 直接宣布不适用）、
 *         解空间逐步收敛（黑板上数据一轮比一轮齐全，直到无人能再贡献）。
 * 适用场景：对照 AI 语音识别（多个知识源共享假设黑板逐步识别出文本）、
 *         专家系统架构（多个领域规则协同推理）。
 * 通俗理解：就像"黑板上接力解题"——数学老师（控制器）安排两位课代表（专家）：
 *         分解课代表把 60 拆成 2×2×3×5 写上黑板，求和课代表先算出数位和 6，
 *         又看着黑板上的因子接力算出因子和 12；没人能再写时，题就解完了。
 * 运行方式：java com.example.designpattern.blackboard.BlackboardDemo
 */
public class BlackboardDemo {

    /**
     * 程序入口：三个问题场景演示黑板模式的协作求解过程
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 黑板（Blackboard）演示 ==========");
        System.out.println("核心思想：多个专家互不通信，只围绕共享黑板读写，协作解出最终答案\n");

        // 第 1 步：注册专家团队——两位专家互不认识，只约定黑板上数据的 key
        List<KnowledgeSource> experts = new ArrayList<KnowledgeSource>();
        experts.add(new PrimeFactorExpert());
        experts.add(new SumOfDigitsExpert());

        // ================= 问题一：数字 60 =================
        // 演示特征：多专家协作 + 接力求解——专家一分解，专家二先数位和、再消费因子结果接力求和
        System.out.println("--- 问题一：数字 60（质因数分解 + 数位和 + 因子和接力） ---");
        // 第 2 步：把问题数据写上黑板——初始黑板只有问题，没有任何答案
        System.out.println("  2. 在黑板上写下问题数据 number=60：");
        Blackboard blackboard60 = new Blackboard(60);
        blackboard60.printAll();
        // 第 3 步：控制器启动协作求解——观察三件事：专家轮流出手、接力消费中间结果、解空间逐步收敛
        System.out.println("  3. 控制器驱动协作求解：");
        BlackboardController controller = new BlackboardController(blackboard60, experts);
        controller.solve();
        System.out.println("  结果解读：factors=[2,2,3,5] 是专家一第 1 轮产出；digitSum=6 是专家二第 1 轮产出；");
        System.out.println("           factorSum=12 是专家二第 2 轮接力产出——后一专家消费前一专家的中间结果\n");

        // ================= 问题二：数字 28（控制器与专家复用） =================
        // 演示特征：换一个问题、同一批专家——控制器代码零修改，各专家自动各展所长
        System.out.println("--- 问题二：数字 28（同一批专家复用，控制器零修改） ---");
        // 第 4 步：新黑板 + 同一个控制器逻辑与专家团队，再跑一遍
        BlackboardController controller28 = new BlackboardController(new Blackboard(28), experts);
        controller28.solve();
        System.out.println("  结果解读：同一批专家对新问题自动求解——各专家只按黑板数据判断能否出手\n");

        // ================= 问题三：边界数字 1 =================
        // 演示特征：各专家只懂自己领域——质因数分解专家宣布"不在我的领域"，只有求和专家出手
        System.out.println("--- 问题三：边界数字 1（专家只懂自己领域，不适用就不参与） ---");
        // 第 5 步：数字 1 没有质因数——专家一全程拒绝贡献，专家二仍求出数位和 1，随后收敛
        BlackboardController controller1 = new BlackboardController(new Blackboard(1), experts);
        controller1.solve();
        System.out.println("  结果解读：质因数分解专家全程无贡献（1 无法分解），数位求和专家照常求出 digitSum=1，");
        System.out.println("           随后无专家能再贡献、自动收敛——各专家只懂自己领域、不越界参与\n");

        // ================= 小结 =================
        // 演示特征：多专家协作、各专家只懂自己领域、解空间逐步收敛
        System.out.println("--- 小结 ---");
        System.out.println("  黑板 = 共享工作区，知识源 = 各领域专家，控制器 = 调度员；");
        System.out.println("  专家间零耦合、可随时增删，解空间随着专家轮流贡献逐步收敛——");
        System.out.println("  对照 AI 语音识别（声学/语言等专家共享假设黑板）与专家系统架构。");
        System.out.println("==================================================");
    }
}
