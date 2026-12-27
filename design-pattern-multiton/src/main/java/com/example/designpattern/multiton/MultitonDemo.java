package com.example.designpattern.multiton;

/**
 * 【多例模式】(Multiton,创建型)模式演示:按环境名取数据库连接,同一 key 同一实例、不同 key 不同实例。
 * 角色：客户端（Client）——模式外的调用方（演示入口），负责把 MultitonDatabase（Map 注册表式多例实现）
 *         与 EnumMultiton（枚举式多例实现）两种实现组装起来跑一遍。
 * <p>
 * 演示场景:多环境数据库连接管理——dev/test/prod 三个环境各自只需要一个连接实例。
 * 类结构:本类为演示入口(客户端 Client),调用 MultitonDatabase.getInstance(key)
 *         与枚举常量 EnumMultiton.DEV 等两种多例实现协作演示。
 * 设计思路:对每种实现演示"同一 key 取两次(应相同) + 不同 key 各取一次(应不同)",
 *         用 == 引用比较与 hashCode 比对双重验证;再对照注释点明多例与单例、对象池的差异。
 * 适用场景:验证多例实现的"每 key 唯一"契约,与 singleton 模块的"全局唯一"契约形成对照。
 * 通俗理解:单身公寓楼——报同一房间号开门永远是同一住户,换房间号才换人;
 *         本演示就是"同房间敲两次门、再换房间敲门",看住户是不是各就各位。
 * 运行方式:java com.example.designpattern.multiton.MultitonDemo
 */
public class MultitonDemo {

    /**
     * 程序入口:演示 Map 注册表式与枚举式两种多例实现。
     * @param args 命令行参数(本演示未使用)
     */
    public static void main(String[] args) {
        System.out.println("========== 多例模式（Multiton）演示 ==========");

        // 1. Map 注册表式:同一 key(dev)取两次
        //    演示特征:懒加载 + 每 key 唯一——首次 getInstance("dev") 触发创建并登记,
        //    第二次直接复用注册表中的实例(观察:不会再次打印"[创建]"),两次 hashCode 必然相同
        System.out.println("--- 1. Map 注册表式:同一 key 取两次 ---");
        MultitonDatabase dev1 = MultitonDatabase.getInstance("dev");
        MultitonDatabase dev2 = MultitonDatabase.getInstance("dev");
        System.out.println("  两次获取 dev 是同一实例?" + (dev1 == dev2)
                + "（hashCode: " + dev1.hashCode() + " / " + dev2.hashCode() + "）");

        // 2. Map 注册表式:换不同 key(prod)再取
        //    演示特征:不同 key 各自独立——prod 首次请求时真正创建新实例,
        //    dev 与 prod 是不同的两个对象,实例总数随 key 种类增长
        System.out.println("--- 2. Map 注册表式:不同 key 各自独立 ---");
        MultitonDatabase prod1 = MultitonDatabase.getInstance("prod");
        MultitonDatabase prod2 = MultitonDatabase.getInstance("prod");
        System.out.println("  prod 两次获取同一实例?" + (prod1 == prod2)
                + "（hashCode: " + prod1.hashCode() + " / " + prod2.hashCode() + "）");
        System.out.println("  dev 与 prod 是不同实例?" + (dev1 != prod1)
                + "（hashCode: " + dev1.hashCode() + " / " + prod1.hashCode() + "）");
        System.out.println("  当前注册表实例总数:" + MultitonDatabase.getInstanceCount()
                + " 个——实例数 = key 种类数,这正是多例与单例的区别:单例永远 1 个");

        // 3. 通过唯一实例调用业务方法
        //    演示特征:多例实例按 key 携带各自的数据(连接串不同),各 key 的业务互不干扰
        System.out.println("--- 3. 各 key 实例携带各自数据 ---");
        dev1.connect();
        prod1.connect();

        // 4. 枚举式多例变体:两次引用同一枚举常量应为同一实例
        //    演示特征:枚举常量由 JVM 保证全局唯一,免去手写 Map 与 synchronized,
        //    是"key 集合固定"时的更简写法(对照 singleton 模块 EnumSingleton 的枚举式)
        System.out.println("--- 4. 枚举式多例变体 ---");
        EnumMultiton enumDev1 = EnumMultiton.DEV;
        EnumMultiton enumDev2 = EnumMultiton.DEV;
        System.out.println("  两次引用 DEV 是同一实例?" + (enumDev1 == enumDev2)
                + "（hashCode: " + enumDev1.hashCode() + " / " + enumDev2.hashCode() + "）");
        System.out.println("  DEV 与 PROD 是不同实例?" + (enumDev1 != EnumMultiton.PROD)
                + "——每个枚举常量各是一个 key 的实例");
        enumDev1.connect();

        // 5. 两种变体对比总结
        //    演示特征辨析:Map 注册表式 key 可运行时动态增加,但需手写同步与判空;
        //    枚举式 key 需预先声明,但由 JVM 保证唯一,代码最简最安全
        System.out.println("--- 5. 两种变体对比 ---");
        System.out.println("  Map 注册表式:key 可运行时动态增加,但需手写 synchronized 与判空;");
        System.out.println("  枚举式:key 需预先声明,但由 JVM 保证每 key 唯一,代码最简、最安全;");
        System.out.println("  对象池(如 design-pattern-object-pool)则不同:实例用后归还可再次借出,实例数与 key 无关。");

        System.out.println("==================================================");
    }
}
