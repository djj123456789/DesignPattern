package com.example.designpattern.blackboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 【黑板】（Blackboard，架构类）——黑板：所有知识源共享的读写区，存放问题数据与中间结果
 * 角色：黑板（Blackboard），黑板模式三大角色之一（黑板/知识源/控制器）。
 * 类结构：内部 Map<String,Object> 用约定的 key 存放数据——构造时写入问题数据（number），
 *         提供 write（写入结果）/read（读取结果）/contains（判断是否存在）与
 *         getNumber/getFactors 等类型化读取方法，以及 printAll 打印当前黑板内容；
 *         被各知识源（专家）读写、被 BlackboardController 巡视。
 * 设计思路：黑板是协作的"交汇点"——各专家互相不认识、不直接通信，
 *         只通过黑板上约定的 key 读写数据：前一个专家写下的中间结果（intermediate result，
 *         求解过程中逐步产生、供后续步骤使用的结果），后一个专家读取后继续推进，
 *         解空间（所有可能的解答范围）随着专家贡献逐步收敛。
 * 适用场景：AI 语音识别系统（声学/语言/词汇专家围绕共享假设黑板协作）、
 *         专家系统（expert system，模拟领域专家推理的 AI 系统）架构、
 *         编译器各阶段共享中间表示也类似黑板。
 * 通俗理解：就像"教室黑板上的接力解题"——不同科目的课代表（专家）围着同一块黑板，
 *         各写各擅长的部分：数学课代表写下题目（问题数据），
 *         分解课代表写下第一步（中间结果），求和课代表看着上一步继续算，
 *         谁也不跟谁说话，只看黑板——黑板上内容越来越接近最终答案。
 */
public class Blackboard {

    /** 约定的 key：问题数据（待求解的数字） */
    public static final String KEY_NUMBER = "number";

    /** 约定的 key：质因数分解结果（List<Integer>） */
    public static final String KEY_FACTORS = "factors";

    /** 约定的 key：数位和结果（Integer） */
    public static final String KEY_DIGIT_SUM = "digitSum";

    /** 约定的 key：质因子之和（Integer，由数位求和专家接力产出） */
    public static final String KEY_FACTOR_SUM = "factorSum";

    /** 共享数据区：key → 数据（问题数据与各专家写下的中间结果） */
    private final Map<String, Object> data = new HashMap<String, Object>();

    /**
     * 构造黑板：把问题数据（待求解的数字）写上黑板，等待专家们来求解
     * @param number 问题数据：待求解的数字
     */
    public Blackboard(int number) {
        data.put(KEY_NUMBER, number);
    }

    /**
     * 写入数据：专家把求解结果写回黑板（用约定的 key 供其他专家读取）
     * @param key   约定的数据名（如 factors/digitSum）
     * @param value 数据内容
     */
    public void write(String key, Object value) {
        data.put(key, value);
    }

    /**
     * 读取数据（通用读取）
     * @param key 约定的数据名
     * @return 数据内容，不存在返回 null
     */
    public Object read(String key) {
        return data.get(key);
    }

    /**
     * 判断黑板上是否已存在某项数据（专家判断"要不要贡献"的依据）
     * @param key 约定的数据名
     * @return true 表示已存在
     */
    public boolean contains(String key) {
        return data.containsKey(key);
    }

    /**
     * 读取问题数据（待求解的数字）
     * @return 问题数字
     */
    public Integer getNumber() {
        return (Integer) data.get(KEY_NUMBER);
    }

    /**
     * 读取质因数分解结果
     * @return 质因子列表，尚未产出返回 null
     */
    @SuppressWarnings("unchecked")
    public List<Integer> getFactors() {
        return (List<Integer>) data.get(KEY_FACTORS);
    }

    /**
     * 读取数位和结果
     * @return 数位和，尚未产出返回 null
     */
    public Integer getDigitSum() {
        return (Integer) data.get(KEY_DIGIT_SUM);
    }

    /**
     * 读取质因子之和（接力结果）
     * @return 质因子之和，尚未产出返回 null
     */
    public Integer getFactorSum() {
        return (Integer) data.get(KEY_FACTOR_SUM);
    }

    /**
     * 打印当前黑板全部内容（按固定顺序，便于演示观察解空间逐步收敛的过程）
     */
    public void printAll() {
        String[] keys = new String[]{KEY_NUMBER, KEY_FACTORS, KEY_DIGIT_SUM, KEY_FACTOR_SUM};
        List<String> lines = new ArrayList<String>();
        for (String key : keys) {
            if (data.containsKey(key)) {
                lines.add(key + "=" + data.get(key));
            }
        }
        System.out.println("  [黑板当前内容] " + lines);
    }
}
