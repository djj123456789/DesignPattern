package com.example.designpattern.memoization;

import java.util.function.Function;

/**
 * 【记忆化模式】（Memoization，架构类）——演示客户端：同一输入第二次命中缓存，并对比无缓存时的重复计算
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Memoizer（记忆化容器）、FibonacciCalculator（计算器）等模式角色组装起来跑一遍
 * 类结构：MemoizationDemo 扮演调用方：创建 Memoizer 与 FibonacciCalculator，
 *         用“有记忆化”与“无记忆化”两条路径计算同样的 fib(30)，对比耗时与真实计算次数。
 * 设计思路：演示按“对比才有说服力”组织——（1）首次 compute("30")：未命中 → 真实计算并回填（计时）；
 *         （2）再次 compute("30")：命中缓存，几乎零耗时、零真实计算（记忆化的价值）；
 *         （3）compute("20")：不同输入，各自独立缓存（未命中 → 真实计算）；
 *         （4）变体对比：绕过 Memoizer 直接调计算器两次——两次都真实计算（重复劳动，耗时翻倍）；
 *         （5）输出命中统计。
 * 适用场景：教学演示，直观感受“用空间换时间”——多花一点内存存结果，省掉海量重复计算。
 * 运行方式：java com.example.designpattern.memoization.MemoizationDemo
 * 通俗理解：背单词对比实验——有本子的人第二遍直接翻本子（命中缓存）；没本子的人每遍都重查词典（真实计算）。
 */
public class MemoizationDemo {

    /**
     * 程序入口：演示记忆化的命中复用，并对比无缓存时同样的计算做两遍的浪费
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 记忆化模式（Memoization）演示 ==========");
        System.out.println("核心思想：用空间换时间——把纯函数（同输入必同输出、无副作用）的计算结果按输入缓存，相同输入直接返回缓存值\n");

        // 组装：记忆化容器（小本本）+ 昂贵计算器（查词典）
        Memoizer memoizer = new Memoizer();
        FibonacciCalculator calculator = new FibonacciCalculator();
        // 计算函数：用 lambda（可写成匿名函数的表达式）实现函数式接口 Function——“怎么算”由调用方注入，
        // 记忆化容器只负责“记结果”，算法与缓存职责分离
        Function<String, Integer> fibFunc = new Function<String, Integer>() {
            /**
             * 计算函数：实现 Function 接口——"怎么算"由调用方注入，把昂贵的斐波那契计算交给计算器。
             * @param input 输入的项数（如 "30" 表示计算第 30 项）
             * @return 斐波那契计算结果（同输入必同输出，纯函数）
             */
            @Override
            public Integer apply(String input) {
                return calculator.compute(input);
            }
        };

        // ---- 场景一：首次计算 fib(30)——未命中，真实计算并回填 ----
        // 演示特征：结果表为空，必然未命中 → 触发真实计算（打印“真实计算”）→ 回填结果表；
        //          fib(30) 递归展开上百万次加法，耗时肉眼可见
        System.out.println("【场景一】首次 compute(\"30\")，缓存为空 → 真实计算...");
        long firstStart = System.currentTimeMillis();
        System.out.println("  结果 fib(30)=" + memoizer.compute("30", fibFunc)
                + "，耗时 " + (System.currentTimeMillis() - firstStart) + " ms");

        // ---- 场景二：再次计算 fib(30)——命中缓存，跳过真实计算 ----
        // 演示特征：同样输入直接命中结果表，没有“真实计算”日志、耗时接近 0——
        //          用一点内存换掉上百万次加法，这就是“空间换时间”
        System.out.println("\n【场景二】再次 compute(\"30\")，应命中缓存（跳过真实计算）...");
        long secondStart = System.currentTimeMillis();
        System.out.println("  结果 fib(30)=" + memoizer.compute("30", fibFunc)
                + "，耗时 " + (System.currentTimeMillis() - secondStart) + " ms");
        System.out.println("  （对比：场景一真实计算上百万次加法，场景二直接翻本子——两次结果相同，因为斐波那契是纯函数）");

        // ---- 场景三：不同输入各自独立缓存 ----
        // 演示特征：换一个输入 "20"，结果表里没有 → 未命中，再次真实计算；之后 "20" 也会有自己的缓存条目
        System.out.println("\n【场景三】换个输入 compute(\"20\")，不同输入各自独立缓存 → 再次真实计算...");
        System.out.println("  结果 fib(20)=" + memoizer.compute("20", fibFunc));

        // ---- 场景四：变体对比——无记忆化，同样的计算做两遍 ----
        // 演示特征：绕过 Memoizer 直接调计算器两次，两次都真实计算（打印两次“真实计算”）——
        //          真实项目中这种“同一个问题算 N 遍”的浪费正是记忆化要消灭的
        System.out.println("\n【场景四】变体对比：不经过 Memoizer，直接调计算器算两遍 fib(30)...");
        System.out.println("  第一遍：" + calculator.compute("30") + "（真实计算）");
        System.out.println("  第二遍：" + calculator.compute("30") + "（又真实计算一遍——同样的工作重复做，浪费时间）");

        // ---- 场景五：命中统计 ----
        // 演示特征：3 次记忆化调用中命中 1 次（场景二）——真实项目中命中率越高，记忆化省下的计算越多
        System.out.println("\n【场景五】输出缓存命中统计...");
        System.out.println("  [统计] 记忆化缓存共命中 " + memoizer.getHitCount() + " 次");

        System.out.println("\n==================================================");
        System.out.println("总结：记忆化=纯函数的计算结果按输入缓存（空间换时间）；同输入直接返回缓存值，省掉重复的昂贵计算（@Cacheable/Guava Cache 是工业实现）");
    }
}
