package com.example.designpattern.specification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 【规格模式】演示：商品筛选——原子规格独立判断，复合规格 and/or/not 自由组合。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Specification（规格接口）与
 *         NameSpecification/PriceSpecification（原子规格，复合规格由 and/or/not 现场组合）等模式角色组装起来跑一遍。
 * <p>
 * 演示场景：电商商品列表筛选。先演示两个原子规格（名称含"手机"、价格 1000~5000）
 *          各自独立筛选；再用 and 组合（手机且价格适中）、or 组合（手机或高价）、
 *          not 取反（非手机）；最后展示复合结果继续嵌套组合（价格低于 5000 且非手机）——
 *          证明"规则即对象"，组合后的规则仍然是一个可复用的规则。
 * 类结构：本类为演示入口，依赖规格接口 Specification 与各具体/复合规格；
 *         内置通用筛选器 filter()，只面向 Specification 接口编程，
 *         规则如何增删组合，筛选器一行都不用改。
 * 设计思路：把验证要点拆成"原子规格单独用→and 组合→or 组合→not 取反→嵌套再组合"五个场景逐步演示，
 *         每一步打印一行输出并配行注释，让学习者对照输出理解"规则即对象，组合后的规则仍是可复用规则"。
 * 适用场景：学习规格模式时直接运行本类 main 方法，对照输出与注释理解原子规格的独立使用
 *         与 and/or/not 的自由组合。
 * 运行方式：java com.example.designpattern.specification.SpecificationDemo
 * <p>
 * 【通俗理解】本类就是超市的"智能安检门"：给门（筛选器）插哪张规则卡（规格）
 * 就按哪套规则放行。单插"含手机"卡只放行手机；插上"并且价格1000~5000"的
 * 组合卡就只放行两条都符合的；想放行非手机商品，把卡翻个面（not 取反）即可。
 * 门本身永远一样，换卡不换门——规则变了，筛选流程一行不用改。
 */
public class SpecificationDemo {

    /**
     * 通用筛选器：挑出商品列表中满足规格的商品——只面向 Specification 接口编程
     * @param source 待筛选的商品列表
     * @param spec   筛选规格（原子规格或任意嵌套的组合规格均可）
     * @return 满足规格的商品列表
     */
    private static List<Product> filter(List<Product> source, Specification<Product> spec) {
        List<Product> result = new ArrayList<Product>();
        for (Product product : source) {
            if (spec.isSatisfiedBy(product)) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * 打印筛选结果
     * @param title  筛选条件说明
     * @param result 筛选出的商品列表
     */
    private static void print(String title, List<Product> result) {
        System.out.println("  " + title + " → 命中 " + result.size() + " 件：");
        for (Product product : result) {
            System.out.println("      " + product);
        }
    }

    /**
     * 程序入口：演示规格的独立使用与 and/or/not 组合
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 规格模式（Specification）演示：商品筛选 ==========");

        // 1. 准备商品列表（模拟数据库查出的全量商品）
        List<Product> products = Arrays.asList(
                new Product("华为手机 Mate60", "数码", 5999),
                new Product("小米手机 14", "数码", 3999),
                new Product("戴尔笔记本电脑", "数码", 5499),
                new Product("苹果香蕉", "水果", 15),
                new Product("蓝牙耳机", "数码", 299),
                new Product("机械键盘", "外设", 899)
        );
        System.out.println("\n--- 全量商品共 " + products.size() + " 件 ---");

        // 2. 原子规格：每条规则各自封装成对象，可单独使用——演示"规则即对象"
        System.out.println("\n--- 场景一：原子规格单独使用 ---");
        Specification<Product> nameSpec = new NameSpecification("手机");
        Specification<Product> midPriceSpec = new PriceSpecification(1000, 5000);
        print("名字含'手机'", filter(products, nameSpec));
        print("价格在 1000~5000 元", filter(products, midPriceSpec));

        // 3. and 组合：两个原子规格拼出"手机且价格适中"——演示"规则可组合"
        System.out.println("\n--- 场景二：and 组合（手机 且 价格 1000~5000） ---");
        Specification<Product> phoneAndMidPrice = nameSpec.and(midPriceSpec);
        print("手机且价格适中", filter(products, phoneAndMidPrice));

        // 4. or 组合："手机 或 高价（5000 以上）"——同一批原子规格换种组合就是新规则
        System.out.println("\n--- 场景三：or 组合（手机 或 价格 5000 以上） ---");
        Specification<Product> highPriceSpec = new PriceSpecification(5000, 999999);
        Specification<Product> phoneOrHighPrice = nameSpec.or(highPriceSpec);
        print("手机或高价", filter(products, phoneOrHighPrice));

        // 5. not 取反：把"手机"规则翻个面变成"非手机"——演示规则取反，无需新写规则类
        System.out.println("\n--- 场景四：not 取反（非手机商品） ---");
        print("非手机商品", filter(products, nameSpec.not()));

        // 6. 嵌套再组合：not() 的结果直接再参与 and——复合规格仍是规格，组合能力无限堆叠
        System.out.println("\n--- 场景五：嵌套再组合（价格低于 5000 且 非手机） ---");
        Specification<Product> cheapNotPhone = new PriceSpecification(0, 5000).and(nameSpec.not());
        print("价格低于 5000 且非手机", filter(products, cheapNotPhone));

        System.out.println("\n==================================================");
    }
}
