package com.example.designpattern.delegation;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 【委派模式】（Delegation，架构类）——演示客户端：对比"直接调用"与"委派调用"，并运行时替换委派目标
 * 类结构：DelegationDemo 扮演客户端（Client）角色，组装被委派者 RealPrinter/FilePrinter
 *         与委派者 DelegatingPrinter；自身不参与打印逻辑，只发起调用。
 * 设计思路：验收委派模式的三个核心特性——(1) 委派者自己不干活，只转发；(2) 转发前后可附加职责；
 *         (3) 委派目标运行时可变（组合优于继承）。
 * 适用场景：教学演示，直观对比"直接调用真实实现"与"经委派者间接调用"的行为差异。
 * 运行方式：java com.example.designpattern.delegation.DelegationDemo
 * 通俗理解：演示就像"直接冲进机房找打印机"（直接调用）对比"把任务交给前台，前台帮你登记、
 *         转交、回执"（委派调用）；中途前台把活转给另一台机器（运行时换目标），你毫无感知。
 */
public class DelegationDemo {

    /**
     * 程序入口：演示委派模式的转发、附加职责与运行时换目标三大特性
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 委派模式（Delegation）演示 ==========");

        // 1. 直接调用：不经过委派者，客户端直接使用真实实现
        //    演示特征：被委派者本身是完整可用的类——没有委派者时也能直接干活，
        //    说明委派不是"必须的壳"，而是一种可选的组合复用手段
        System.out.println("--- 第 1 步：直接调用真实打印机（不经委派者） ---");
        Printer directPrinter = new RealPrinter();
        directPrinter.print("直接打印：委派模式第一课");
        System.out.println();

        // 2. 委派调用：同一份打印请求改走委派者
        //    演示特征：委派者自己不实现打印逻辑，只把请求转发（转发：原样转交）给被委派者；
        //    同时演示转发前后附加额外职责（前置日志、后置换行）——这是委派者存在的价值之一
        System.out.println("--- 第 2 步：经委派者转发打印（前置日志 + 后置换行） ---");
        DelegatingPrinter delegating = new DelegatingPrinter(new RealPrinter());
        delegating.print("委派打印：前台转交机房打印");
        System.out.println();

        // 3. 运行时替换委派目标：同一个委派者，把目标从"真实打印机"换成"文件打印机"
        //    演示特征：组合（持有对象）与继承的本质区别——继承的目标在编译期写死、不可换；
        //    组合持有的目标对象运行时想换就换，委派者本身一行代码都不用改，
        //    这就是"优先组合而非继承"的由来
        System.out.println("--- 第 3 步：运行时把委派目标换成文件打印机 ---");
        String outputFile = "delegation_print_output.txt";
        delegating.setDelegate(new FilePrinter(outputFile));
        delegating.print("委派打印：内容落盘到文件");
        System.out.println();

        // 4. 读取文件验证：打印请求确实由 FilePrinter 落到了磁盘文件上
        //    演示特征：同一个 print(String) 调用，委派目标不同、结果落点就不同——
        //    调用方与委派者都没有为"写文件"改过任何代码
        System.out.println("--- 第 4 步：读取文件验证打印结果已落盘 ---");
        readFileAndShow(outputFile);
        System.out.println();

        // 5. 委派链：委派者实现了 Printer 接口，所以它自己也能成为另一个委派者的目标
        //    演示特征：面向接口编程带来的嵌套能力——每层委派者各自附加职责，职责像积木一样层层叠加，
        //    这是继承（单一路径、结构写死）做不到的灵活组合
        System.out.println("--- 第 5 步：委派者嵌套成链（每层各加一层职责） ---");
        DelegatingPrinter outer = new DelegatingPrinter(new DelegatingPrinter(new RealPrinter()));
        outer.print("委派打印：双层转发");
        System.out.println();

        // 6. 与继承对比总结（仅注释讲解，不写额外代码）：
        //    继承：子类 extends 父类，编译期就绑定死了，只能单继承，父类一变子类跟着变（紧耦合）；
        //    委派：组合持有目标，运行时换目标、可嵌套多层、转发前后可加职责（松耦合）。
        //    所以 GoF 设计原则里说"优先组合而非继承"。
        System.out.println("--- 第 6 步：委派 vs 继承 —— 组合可换、可叠、可加戏；继承写死、单线、跟着变 ---");

        System.out.println("==================================================");
    }

    /**
     * 读取输出文件并把内容打印到控制台（验证文件打印机确实完成了写入）
     * @param filePath 要读取的文件路径
     */
    private static void readFileAndShow(String filePath) {
        File file = new File(filePath);
        // BufferedReader 按行读取文件内容；JDK 8 用 InputStreamReader 显式指定 UTF-8 编码
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            System.out.println("  文件内容（" + file.getAbsolutePath() + "）：");
            while ((line = reader.readLine()) != null) {
                System.out.println("    " + line);
            }
        } catch (IOException e) {
            System.out.println("  读取文件失败：" + e.getMessage());
        }
    }
}
