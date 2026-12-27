package com.example.designpattern.memoization;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 【记忆化模式】（Memoization，架构类）——记忆化缓存：把“输入 → 计算结果”记下来，相同输入直接返回缓存结果，不再重复计算
 * 意图：用空间换时间——把纯函数（同样的输入永远得到同样的输出、且不产生副作用的函数）的计算结果按输入缓存，
 *      相同输入直接命中缓存，省掉昂贵的重复计算。
 * 角色：记忆化容器（Memoizer）——“背单词的小本本”，模式核心。
 * 类结构：持结果表 Map&lt;String, Integer&gt;（输入 → 计算结果）；compute(input, func) 是核心方法：
 *         命中直接返回缓存值，未命中调用函数计算并回填；hitCount 记录命中次数；
 *         被演示客户端 MemoizationDemo 调用。
 * 设计思路：记忆化的前提是函数必须是纯函数（纯函数：同样的输入永远得到同样的输出、不产生副作用）——
 *         否则缓存的结果可能过期或错误；函数以 Function（函数式接口：只有一个抽象方法的接口，
 *         此处把“怎么算”作为参数传入）形式注入，记忆化容器与具体算法解耦（容器不关心算什么，只管缓存）。
 * 适用场景：斐波那契、递归树遍历等“相同子问题被反复计算”的昂贵计算；数据库查询结果缓存。
 * Spring 对照：Spring Cache 的 @Cacheable（方法结果按参数缓存，相同参数直接返回缓存值）就是本类的注解化版本；
 *             Guava Cache/LoadingCache 是其工业实现（另带过期、容量上限等能力）。
 * 通俗理解：背单词——背过的单词记在小本本上（结果表），下次遇到先翻本子（命中缓存），
 *         本子上没有才去查词典（真实计算），查到后再抄到本子上（回填）。
 */
public class Memoizer {

    /** 结果表：输入 → 计算结果（记忆化缓存本身） */
    private final Map<String, Integer> results = new HashMap<String, Integer>();
    /** 命中次数：有多少次读取是“直接翻本子”拿到的（不需要真实计算） */
    private int hitCount = 0;

    /**
     * 记忆化计算：相同输入第二次起直接返回缓存结果，不再调用计算函数（空间换时间）
     * 流程：先查结果表 → 命中：命中计数+1，直接返回；未命中：调用 func 真实计算、回填结果表并返回。
     *
     * @param input 计算输入（同时作为缓存键）
     * @param String 计算函数的输入类型为 String（Function<String, Integer> 的入参类型，与 input 参数一致）
     * @param func  昂贵计算函数（怎么算由调用方传入，本类只负责“记结果”）
     * @return 计算结果（命中缓存时是之前算好的旧结果，与重新计算的结果必然相同——前提是 func 是纯函数）
     */
    public int compute(String input, Function<String, Integer> func) {
        // 第一步：先查结果表（翻小本本）——命中（本子上有）就直接返回，昂贵的真实计算一次都不用做
        if (results.containsKey(input)) {
            hitCount++;
            System.out.println("  [记忆化] 缓存命中：input=" + input + " → " + results.get(input) + "（跳过真实计算）");
            return results.get(input);
        }
        // 第二步：未命中 → 调用函数真实计算（查词典），并把结果回填结果表（抄到小本本上，下次直接翻本子）
        int value = func.apply(input);
        results.put(input, value);
        System.out.println("  [记忆化] 已回填缓存：input=" + input + " → " + value);
        return value;
    }

    /**
     * 获取缓存命中次数（衡量记忆化“省了多少次真实计算”）
     * @return 命中次数
     */
    public int getHitCount() {
        return hitCount;
    }
}
