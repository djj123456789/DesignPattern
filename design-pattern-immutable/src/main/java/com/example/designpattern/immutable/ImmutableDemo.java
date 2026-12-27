package com.example.designpattern.immutable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 【不可变对象模式】(Immutable，并发模式)——演示客户端
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 Person（不可变对象——没有 setter、修改即新建）、PersonPrinter（读者线程——只读共享对象）等模式角色组装起来跑一遍
 * 类结构：ImmutableDemo 扮演编排者：构造一个 Person 演示"修改返回新对象、原对象不变"，
 *         再把它交给两个读者线程并发读取，最后尝试强行修改爱好列表，展示不可变性如何被守住。
 * 设计思路：演示分三幕——第一幕展示核心语义"没有 setter，修改即新建"；
 *         第二幕展示并发价值"多处共享同一对象、零同步也安全"；
 *         第三幕展示防御底线"可变字段被只读包装守住，想改也改不了"。
 * 适用场景：教学演示，全面验证不可变对象"共享即安全"的三大支柱。
 * 运行方式：java com.example.designpattern.immutable.ImmutableDemo
 * 通俗理解：身份证信息的三种日常——换地址只能补办新证（修改返回新对象）、
 *         旧证复印很多份到处都能用（多线程共享）、想拿涂改液改旧证上的字根本改不动
 *         （只读包装 + 异常兜底）。
 */
public class ImmutableDemo {

    /**
     * 程序入口：演示不可变对象的"修改即新建、共享即安全、想改改不了"
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 不可变对象模式（Immutable）演示 ==========");

        // ---- 第一幕：修改返回新对象，原对象纹丝不动 ----
        System.out.println("\n【第一幕】没有 setter：任何“修改”都返回新对象");
        // 用 Arrays.asList 构造初始爱好列表（JDK 8 写法；注意项目禁止 JDK 9+ 的 List.of）
        List<String> hobbies = new ArrayList<String>(Arrays.asList("读书", "跑步", "写代码"));
        Person original = new Person("张三", 30, hobbies);
        System.out.println("原对象：" + original.getName() + "，" + original.getAge() + " 岁，爱好：" + original.getHobbies());

        // 1. 修改爱好来源列表：演示防御性拷贝——构造后外部再改原列表，不影响 Person
        //    演示特征：构造器里复制了一份，外部列表的后续改动被隔离在对象之外
        hobbies.add("打游戏");
        System.out.println("外部列表加了一项后，Person 的爱好仍是：" + original.getHobbies());

        // 2. “修改”年龄：withAge 返回全新对象
        //    演示特征：修改即新建——新旧两个对象并存，旧对象完全不受影响
        Person grown = original.withAge(31);
        System.out.println("调用 withAge(31) 后——");
        System.out.println("    新对象：" + grown.getName() + "，" + grown.getAge() + " 岁");
        System.out.println("    原对象：" + original.getName() + "，" + original.getAge() + " 岁（纹丝不动）");
        System.out.println("    两个对象是同一个引用吗？" + (original == grown) + "（false 证明修改返回的是新对象）");

        // ---- 第二幕：多处共享同一对象，并发读取零同步 ----
        System.out.println("\n【第二幕】共享即安全：两个线程同时读同一个 Person，全程无锁");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        // 两个读者线程共享同一个 original 引用，各读 4 次
        // 演示特征：不可变对象随便被多少线程同时读，都不会读到"改到一半"的中间状态
        pool.execute(new PersonPrinter(original, 4));
        pool.execute(new PersonPrinter(original, 4));
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        // ---- 第三幕：想改也改不了——只读视图守住底线 ----
        System.out.println("\n【第三幕】强行修改会被拒绝：getHobbies() 返回的是只读视图");
        try {
            // 演示特征：返回的列表被 Collections.unmodifiableList 包装，add 会抛异常——
            //         不可变性不是"口头约定"，而是代码层面强制执行的
            original.getHobbies().add("偷偷塞一项");
            System.out.println("意外：居然修改成功了？！");
        } catch (UnsupportedOperationException e) {
            System.out.println("    修改被拒绝：UnsupportedOperationException（符合预期，不可变性守住了）");
        }

        System.out.println("\n==================================================");
    }
}
