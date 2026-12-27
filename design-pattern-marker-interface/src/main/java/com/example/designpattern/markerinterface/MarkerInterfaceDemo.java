package com.example.designpattern.markerinterface;

import java.util.ArrayList;
import java.util.List;

/**
 * 【标记接口模式】（Marker Interface，架构类）——演示客户端：保存贴标签的 User 成功、没标签的 Guest 被拒
 * 类结构：MarkerInterfaceDemo 扮演客户端（Client）角色，创建 User/Guest 交给
 *         PersistenceService 的两种保存入口，并演示标记接口带来的编译期类型安全。
 * 设计思路：验收标记接口的三个核心特性——(1) 空接口也能表达"能力"；(2) 运行时 instanceof 可识别；
 *         (3) 编译期类型检查能提前拦截错误。
 * 适用场景：教学演示，直观对比"贴了标签"与"没贴标签"的对象在框架眼中的待遇差异。
 * 运行方式：java com.example.designpattern.markerinterface.MarkerInterfaceDemo
 * 通俗理解：演示就是机场托运——贴"易碎品"标签的箱子（User）被妥善保存，
 *         没贴标签的箱子（Guest）被安检拦下；换个入口，没标签的箱子连传送带都上不去（编译报错）。
 */
public class MarkerInterfaceDemo {

    /**
     * 程序入口：演示标记接口的运行时识别、编译期检查与类型安全容器
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 标记接口模式（Marker Interface）演示 ==========");

        PersistenceService service = new PersistenceService();
        User user = new User(1, "张三");
        Guest guest = new Guest("路人甲");

        // 1. 运行时检查变体：save(Object) 接收任意对象
        //    演示特征：标记接口在运行时依然可被识别（instanceof），
        //    即使参数声明为 Object，方法体也能把"贴了标签"的对象挑出来
        System.out.println("--- 第 1 步：运行时 instanceof 检查（save(Object)） ---");
        service.save(user);   // User 实现了 Persistable → 允许保存
        service.save(guest);  // Guest 没实现 Persistable → 拒绝保存
        System.out.println();

        // 2. 编译期检查变体：saveStrict(Persistable) 只收带标签的对象
        //    演示特征：把"可持久化"变成参数类型——能传进来的对象编译器已经保证带标签；
        //    如果取消下面被注释行的注释写 service.saveStrict(guest)，代码直接编译失败，
        //    这就是标记接口比注解强的地方：注解只能在运行时靠反射读，标记接口编译期就拦
        System.out.println("--- 第 2 步：编译期类型检查（saveStrict(Persistable)） ---");
        service.saveStrict(user);
        // service.saveStrict(guest); // 取消注释会编译报错：Guest 不是 Persistable 类型
        System.out.println("（注释中隐藏了一行 service.saveStrict(guest)——若取消注释，编译期直接报错）");
        System.out.println();

        // 3. 标记接口参与类型系统：可以声明"只装可持久化对象"的容器
        //    演示特征：标记接口不是摆设，它可以做泛型（集合里限定元素类型的语法）参数——
        //    编译器会保证这个集合里永远装不进没标签的对象
        System.out.println("--- 第 3 步：类型安全的容器（List<Persistable>） ---");
        List<Persistable> persistables = new ArrayList<Persistable>();
        persistables.add(user);  // 合法：User 是 Persistable
        // persistables.add(guest); // 非法：取消注释会编译报错——Guest 进不了这个集合
        System.out.println("List<Persistable> 中现有对象数：" + persistables.size()
                + "（想往里放 Guest？编译器不让，标记接口提供了类型安全）");
        System.out.println();

        // 4. 标记接口 vs 注解对比（仅注释讲解）：
        //    标记接口：属于类型系统——编译期检查、可作为泛型参数，语义清晰"我是某种类型"；
        //    注解（@interface）：属于元数据——运行时用反射读取，能携带参数（如 @Table(name="user")），
        //    但不参与编译期类型检查。JDK 的 Serializable/Cloneable/RandomAccess/EventListener
        //    都是标记接口的经典应用。
        System.out.println("--- 第 4 步：对比注解 —— 标记接口是'类型'（编译期把关），注解是'备注'（运行时读取） ---");

        System.out.println("==================================================");
    }
}
