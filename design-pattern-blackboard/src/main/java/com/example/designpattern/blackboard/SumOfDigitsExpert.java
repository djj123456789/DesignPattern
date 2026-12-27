package com.example.designpattern.blackboard;

import java.util.List;

/**
 * 【黑板】（Blackboard，架构类）——专家二：数位求和专家（主责数位和，并接力对质因子求和）
 * 角色：具体知识源（ConcreteKnowledgeSource），黑板模式中的一位专家。
 * 类结构：实现 KnowledgeSource 接口——canContribute 在两种情况之一成立时为 true：
 *         ①黑板有数字且 digitSum 未产出（主责：数位求和）；
 *         ②黑板已有 factors 且 factorSum 未产出（接力：对专家一的因子求和）；
 *         contribute 按先主责后接力的顺序执行其中一项并写回黑板。
 * 设计思路：本专家演示黑板模式两大特性——"专家可多次贡献"（第一轮求数位和、
 *         第二轮接力求因子和）与"接力协作"（后一专家消费前一专家写回黑板的中间结果
 *         factors 继续求解，解空间逐步收敛）；
 *         各专家只懂自己领域：本专家不懂质因数分解，但看得懂专家一写下的因子列表并继续加工。
 * 适用场景：语音识别中"语言专家"基于声学专家产出的音素序列继续推理出单词，
 *         正是这种"消费前人中间结果"的接力模式。
 * 通俗理解：就像"只懂算和的会计"——他不关心数字怎么被拆开（不懂分解），
 *         但黑板上一出现数字他就先算个数位和（主责）；
 *         等拆解专家把质因子写上黑板，他又接力把那些因子加起来（接力），
 *         前后两轮都贡献，全靠看黑板办事。
 */
public class SumOfDigitsExpert implements KnowledgeSource {

    /**
     * 读取专家名称
     * @return 专家名称
     */
    @Override
    public String getName() {
        return "数位求和专家";
    }

    /**
     * 判断能否贡献：数位和未产出（主责），或因子已产出但因子和未产出（接力）时为 true
     * @param blackboard 黑板
     * @return true 表示本专家可以贡献
     */
    @Override
    public boolean canContribute(Blackboard blackboard) {
        // 主责条件：有数字且数位和尚未产出
        boolean digitSumReady = blackboard.getNumber() != null && !blackboard.contains(Blackboard.KEY_DIGIT_SUM);
        // 接力条件：专家一已把 factors 写回黑板、且因子和尚未产出
        boolean factorSumReady = blackboard.contains(Blackboard.KEY_FACTORS) && !blackboard.contains(Blackboard.KEY_FACTOR_SUM);
        return digitSumReady || factorSumReady;
    }

    /**
     * 执行贡献：优先完成主责（数位和），否则完成接力（对专家一的因子求和）
     * @param blackboard 黑板
     */
    @Override
    public void contribute(Blackboard blackboard) {
        // 主责：对原始数字求数位和（如 60 → 6+0=6）
        if (blackboard.getNumber() != null && !blackboard.contains(Blackboard.KEY_DIGIT_SUM)) {
            int number = blackboard.getNumber();
            int digitSum = digitSum(number);
            blackboard.write(Blackboard.KEY_DIGIT_SUM, digitSum);
            System.out.println("  [" + getName() + "] 对 " + number + " 求数位和：" + number + " 各位相加 = " + digitSum
                    + " → 把 digitSum 写回黑板");
            return;
        }
        // 接力：消费专家一写回黑板的 factors，对因子求和（如 2+2+3+5=12）
        if (blackboard.contains(Blackboard.KEY_FACTORS) && !blackboard.contains(Blackboard.KEY_FACTOR_SUM)) {
            List<Integer> factors = blackboard.getFactors();
            int factorSum = 0;
            for (Integer factor : factors) {
                factorSum += factor;
            }
            blackboard.write(Blackboard.KEY_FACTOR_SUM, factorSum);
            System.out.println("  [" + getName() + "] 接力求解：消费质因数分解专家的 factors，对因子求和 = " + factorSum
                    + " → 把 factorSum 写回黑板");
        }
    }

    /**
     * 数位求和：把数字的每一位相加（如 60 → 6+0=6）
     * @param number 待求和的数字
     * @return 数位和
     */
    private int digitSum(int number) {
        int sum = 0;
        int n = number;
        // 每次取个位（n % 10）累加，然后去掉个位（n /= 10），直到取完所有位
        while (n > 0) {
            sum += n % 10;
            n /= 10;
        }
        return sum;
    }
}
