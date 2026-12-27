package com.example.designpattern.iterator;

/**
 * 【迭代器模式】（Iterator，行为型）——演示客户端：员工花名册遍历
 * 角色：客户端（Client），只面向 Container/Iterator 两个接口编程。
 * 类结构：通过 Container 引用获取具体容器 NameRepository 的实例，再反复调用
 *         getIterator() 得到独立迭代器完成多次遍历，全程不接触容器内部存储。
 * 设计思路：演示"顺序访问、不暴露内部表示"带来的解耦收益——客户端遍历代码
 *         与存储结构完全无关，同一容器可同时产生多个互不干扰的迭代器；并通过
 *         越界 next() 验证迭代器的健壮性约定。
 * 适用场景：作为模式的演示/教学入口，也可作为"客户端如何规范使用迭代器"
 *         （先 hasNext 再 next、独立迭代器多次遍历）的调用示例参考。
 * 演示场景：人事系统打印花名册，客户端只通过迭代器顺序访问每个成员，
 *           完全不知道（也不关心）内部是数组还是 List，
 *           更换存储结构不影响客户端代码——顺序访问、不暴露内部表示。
 * 通俗理解：本类就是"点名的人"——只向花名册本子（NameRepository）要一根"手指"（Iterator），
 *         按"还有下一个吗？下一个是谁？"的顺序问下去，从头到尾不碰名单本身；
 *         想倒着点一遍就换"倒着点名的手指"（ReverseNameIterator），两根手指各点各的互不影响。
 * 运行方式：java com.example.designpattern.iterator.IteratorDemo
 */
public class IteratorDemo {

    /**
     * 演示入口：多次获取迭代器遍历花名册，并演示越界访问行为。
     *
     * @param args 命令行参数（本演示未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 迭代器模式（Iterator）演示 ==========");

        // 1. 员工花名册内部用 String[] 数组存储，客户端只面对 Container 接口
        Container roster = new NameRepository();

        // 2. 第一次获取迭代器：顺序遍历整个花名册
        System.out.println("--- 第一次遍历：按顺序打印花名册 ---");
        for (Iterator it = roster.getIterator(); it.hasNext(); ) {
            // 演示特征：客户端按 hasNext→next 的固定协议遍历，看不到内部数组
            System.out.println("花名册成员：" + it.next());
        }

        // 3. 第二次独立获取迭代器：证明每个迭代器各自维护游标、从头开始互不影响
        System.out.println("\n--- 第二次遍历：重新获取迭代器，从头开始 ---");
        Iterator iterator2 = roster.getIterator();
        while (iterator2.hasNext()) {
            // 演示特征：新迭代器游标从 0 重新开始，与第一次遍历互不影响
            System.out.println("花名册成员：" + iterator2.next());
        }

        // 4. 越界访问：游标走到末尾后再调 next()，得到友好提示而不是异常
        System.out.println("\n--- 越过末尾继续 next() ---");
        iterator2.next();

        // 5. 反向遍历变体：新增的 ReverseNameIterator 接收一个正向迭代器，
        //    构造时把元素依次压栈，遍历时按"后进先出"从尾到头弹出
        // 演示特征：新增一种遍历方式只需新增一个迭代器类，容器 NameRepository、
        //    既有迭代器与客户端遍历协议（hasNext/next）全部零改动（开闭原则）
        System.out.println("\n--- 反向遍历：新增 ReverseNameIterator 变体 ---");
        Iterator reverseIt = new ReverseNameIterator(roster.getIterator());
        while (reverseIt.hasNext()) {
            System.out.println("花名册成员（逆序）：" + reverseIt.next());
        }

        // 6. 多迭代器并存：正向与反向两个迭代器同时持有、交替取元素
        // 演示特征：每个迭代器各自维护自己的遍历状态（正向靠游标、反向靠栈），
        //    对同一容器同时发起多个遍历互不影响——"遍历状态封装在迭代器自身"的直接体现
        System.out.println("\n--- 多个迭代器同时遍历，互不影响 ---");
        Iterator forwardIt = roster.getIterator();
        Iterator reverseIt2 = new ReverseNameIterator(roster.getIterator());
        System.out.println("正向取：" + forwardIt.next() + "，反向取：" + reverseIt2.next());
        System.out.println("正向取：" + forwardIt.next() + "，反向取：" + reverseIt2.next());

        System.out.println("==================================================");
    }
}
