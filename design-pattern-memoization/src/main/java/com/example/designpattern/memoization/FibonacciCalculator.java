package com.example.designpattern.memoization;

/**
 * 【记忆化模式】（Memoization，架构类）——昂贵计算器：递归求斐波那契数（计算量指数级增长），每次顶层调用打印“真实计算”
 * 意图：用空间换时间，把纯函数的计算结果按输入缓存，相同输入直接返回缓存结果；
 *      本类是“昂贵计算”本身——记忆化要优化的对象：同样的输入被反复重算，浪费巨大。
 * 角色：昂贵计算函数（Expensive Function）——被记忆化包裹的计算逻辑。
 * 类结构：compute(String) 把输入字符串转成整数 n，打印“真实计算 fib(n)”后调用私有递归 fib(int) 完成计算；
 *         自身不做任何缓存——由 Memoizer 包裹后自动获得缓存能力（职责分离：算法与缓存各管各的）。
 * 设计思路：递归斐波那契 fib(n) = fib(n-1) + fib(n-2) 的计算量随 n 指数级增长（n 每加 1，计算量约乘 1.6 倍），
 *         n=30 时已需要上百万次加法——是演示“重复计算有多浪费”的经典素材；
 *         递归内部不打印（会刷爆控制台），只在顶层调用打印一次“真实计算”作为“确实算了”的证据；
 *         斐波那契是纯函数（同样的 n 永远得到同样的结果、无副作用），天然适合记忆化。
 * 适用场景：递归求解、动态规划、正则解析等“相同子问题反复出现”的计算。
 * Spring 对照：Spring Cache @Cacheable 标注的业务方法（如按 id 查用户）就是本类在真实项目中的样子。
 * 通俗理解：背单词的“查词典动作”——查“fib(30)”这个词很费劲（要翻上百万页），
 *         而且同一个人查两遍，两遍都这么费劲；记忆化就是让他第二遍直接翻小本本。
 */
public class FibonacciCalculator {

    /**
     * 顶层计算入口：打印“真实计算”证据，再调用私有递归完成计算（自身不做缓存）
     * @param input 输入字符串，内容为要计算的 n（如 "30" 表示求 fib(30)）
     * @return fib(n) 的值
     */
    public int compute(String input) {
        int n = Integer.parseInt(input);
        System.out.println("    [计算器] 真实计算 fib(" + n + ")...（递归展开，计算量随 n 指数级增长）");
        return fib(n);
    }

    /**
     * 私有递归：fib(n) = fib(n-1) + fib(n-2)，fib(0)=0、fib(1)=1（内部递归不打印，避免输出爆炸）
     * @param n 斐波那契序号
     * @return 第 n 个斐波那契数
     */
    private int fib(int n) {
        if (n <= 1) {
            return n;
        }
        // 指数级重复：fib(n-2) 会被左右两棵子树各算一遍，越深的子问题被重复计算的次数越多
        return fib(n - 1) + fib(n - 2);
    }
}
