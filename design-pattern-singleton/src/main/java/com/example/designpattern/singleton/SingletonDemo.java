package com.example.designpattern.singleton;

/**
 * 【单例模式】（Singleton，创建型）——演示客户端：四种实现各取两次实例，比对 hashCode 验证全局唯一
 * 类结构：SingletonDemo 扮演单例模式的客户端（Client）角色，自身不参与实例创建，
 *         通过各单例类提供的 getInstance()/枚举常量获取实例，与 EagerSingleton（饿汉式）、
 *         LazySingleton（懒汉式 DCL）、EnumSingleton（枚举式）、HolderSingleton（静态内部类式）
 *         四个具体单例协作演示。
 * 设计思路：单例模式的核心验收标准是"多次获取返回同一实例"，因此对每种实现各取两次，
 *         用 == 引用比较 + hashCode 比对双重验证全局唯一性，两种判断同时成立才证明实现正确。
 * 适用场景：教学演示或单元测试中，用于直观验证各类单例实现是否满足"全局唯一"契约。
 * 运行方式：java com.example.designpattern.singleton.SingletonDemo
 * 通俗理解：整个公司只有一个公章——谁要用都来盖这个章，章本身只有一个，永远盖出同一个印。
 *         本类就像"让几个人先后来盖章"：用四种不同的放章方式（饿汉式提前刻好、懒汉式用时才刻、
 *         枚举式保险柜存放、静态内部类式储物间按需刻章）各取两次章去盖，比对盖章印记（== 引用比较与 hashCode），
 *         验出大家用的始终是同一枚公章。
 */
public class SingletonDemo {

    /**
     * 程序入口：依次演示饿汉式、懒汉式（DCL）、枚举式、静态内部类（Holder）式四种单例实现
     * 验证思路：对每种实现各获取两次实例，用 == 引用比较与 hashCode 比对双重验证全局唯一性；
     * 四种实现写法不同（类加载即创建 / 双检锁懒创建 / 枚举常量 / 静态内部类懒加载），
     * 但都满足单例模式同一个核心契约——无论获取多少次，永远返回同一个实例。
     *
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 单例模式（Singleton）演示 ==========");

        // 1. 饿汉式：两次获取应为同一实例
        //    演示特征：类加载即创建的饿汉式，无论调用多少次 getInstance() 都应返回同一个对象
        EagerSingleton eager1 = EagerSingleton.getInstance();
        EagerSingleton eager2 = EagerSingleton.getInstance();
        // == 引用比较证明两次拿到的是同一个对象，hashCode 相同进一步佐证全局唯一性
        System.out.println("饿汉式   两次获取同一实例？" + (eager1 == eager2)
                + "（hashCode: " + eager1.hashCode() + " / " + eager2.hashCode() + "）");

        // 2. 懒汉式（双检锁）：两次获取应为同一实例
        //    演示特征：首次调用触发创建、之后复用的懒汉式，两次调用同样必须返回同一实例
        LazySingleton lazy1 = LazySingleton.getInstance();
        LazySingleton lazy2 = LazySingleton.getInstance();
        // 若 DCL 双重判空失效导致重复创建，== 会为 false，此处即验证其并发正确性
        System.out.println("懒汉式   两次获取同一实例？" + (lazy1 == lazy2)
                + "（hashCode: " + lazy1.hashCode() + " / " + lazy2.hashCode() + "）");

        // 3. 枚举式：两次获取应为同一实例
        //    演示特征：枚举常量由 JVM 保证全局唯一，直接两次引用 INSTANCE 必然得到同一对象
        EnumSingleton enum1 = EnumSingleton.INSTANCE;
        EnumSingleton enum2 = EnumSingleton.INSTANCE;
        System.out.println("枚举式   两次获取同一实例？" + (enum1 == enum2)
                + "（hashCode: " + enum1.hashCode() + " / " + enum2.hashCode() + "）");
        // 通过唯一实例调用业务方法，演示单例对外提供统一的全局服务入口
        enum1.doSomething();

        // 4. 静态内部类（Holder）式：两次获取应为同一实例
        //    演示特征：实例不在 HolderSingleton 类加载时创建，而是首次调用 getInstance()
        //    触发静态内部类 SingletonHolder 加载时才创建——懒加载（不用不创建）与线程安全兼得
        HolderSingleton holder1 = HolderSingleton.getInstance();
        HolderSingleton holder2 = HolderSingleton.getInstance();
        // 首次调用触发内部类加载并创建实例，之后调用直接复用，== 为 true 证明全局唯一
        System.out.println("静态内部类式   两次获取同一实例？" + (holder1 == holder2)
                + "（hashCode: " + holder1.hashCode() + " / " + holder2.hashCode() + "）");

        System.out.println("==================================================");
    }
}
