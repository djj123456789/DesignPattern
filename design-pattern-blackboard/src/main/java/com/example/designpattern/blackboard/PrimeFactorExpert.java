package com.example.designpattern.blackboard;

import java.util.ArrayList;
import java.util.List;

/**
 * 【黑板】（Blackboard，架构类）——专家一：质因数分解专家（只懂把数字拆成质因子的乘积）
 * 角色：具体知识源（ConcreteKnowledgeSource），黑板模式中的一位专家。
 * 类结构：实现 KnowledgeSource 接口——canContribute 在"黑板有 ≥2 的数字且
 *         尚未产出 factors"时为 true；contribute 用试除法做质因数分解
 *         （如 60 → 2×2×3×5），把 List<Integer> 结果写回黑板。
 * 设计思路：专家只懂自己领域——质因数分解对 0、1 没有意义（1 不是质数也不是合数，
 *         无法分解出质因子），所以 canContribute 对 <2 的数字直接拒绝，
 *         体现"不适用就不参与"的专家自律；结果按约定 key（factors）写回黑板，
 *         供后续专家接力使用。
 * 适用场景：语音识别中的"声学专家"只负责把声音片段识别成音素，正如此类单一职责专家。
 * 通俗理解：就像"只会拆积木的工程师"——你给他一块数字积木（≥2 的数字），
 *         他把它拆成不能再拆的质数小积木（质因子）；给他 1 或 0，他摆手说"这不在我业务范围内"。
 */
public class PrimeFactorExpert implements KnowledgeSource {

    /**
     * 读取专家名称
     * @return 专家名称
     */
    @Override
    public String getName() {
        return "质因数分解专家";
    }

    /**
     * 判断能否贡献：黑板上有 ≥2 的数字、且 factors 尚未产出时才能出手
     * @param blackboard 黑板
     * @return true 表示可以贡献（质因数分解只对 ≥2 的数有意义）
     */
    @Override
    public boolean canContribute(Blackboard blackboard) {
        Integer number = blackboard.getNumber();
        return number != null && number >= 2 && !blackboard.contains(Blackboard.KEY_FACTORS);
    }

    /**
     * 执行贡献：对黑板上的数字做质因数分解，结果写回黑板
     * @param blackboard 黑板
     */
    @Override
    public void contribute(Blackboard blackboard) {
        int number = blackboard.getNumber();
        List<Integer> factors = factorize(number);
        blackboard.write(Blackboard.KEY_FACTORS, factors);
        System.out.println("  [" + getName() + "] 对 " + number + " 做质因数分解：" + formatFactors(factors)
                + " → 把 factors 写回黑板");
    }

    /**
     * 试除法质因数分解：从小到大尝试用质数除尽，直到剩下质数
     * @param number 待分解的数字（≥2）
     * @return 质因子列表（如 60 → [2, 2, 3, 5]）
     */
    private List<Integer> factorize(int number) {
        List<Integer> factors = new ArrayList<Integer>();
        int n = number;
        // 试除法（逐个试除的朴素分解方法）：从 2 开始试除，能除尽就记录因子并继续除
        for (int i = 2; i * i <= n; i++) {
            while (n % i == 0) {
                factors.add(i);
                n /= i;
            }
        }
        // 循环结束后若 n 仍大于 1，说明剩下的是最后一个质因子（如 60 除完后剩 5）
        if (n > 1) {
            factors.add(n);
        }
        return factors;
    }

    /**
     * 把质因子列表格式化成乘法算式（演示打印用）
     * @param factors 质因子列表
     * @return 形如 2×2×3×5 的字符串
     */
    private String formatFactors(List<Integer> factors) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < factors.size(); i++) {
            if (i > 0) {
                builder.append("×");
            }
            builder.append(factors.get(i));
        }
        return builder.toString();
    }
}
