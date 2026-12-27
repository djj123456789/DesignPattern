package com.example.designpattern.reflection;

import java.lang.reflect.Constructor;

/**
 * 【反射模式】（Reflection，架构类）——演示客户端：透视对象结构 → 动态调用方法 → 反射创建对象，三步展示"类型信息变数据"
 * <p>
 * 意图：让程序在运行时检查并操作任意对象的类型信息（类名、字段、方法），
 *      把"类型"本身当成数据来读写，框架（依赖注入、ORM、序列化）的通用化能力都建在它之上。
 * 角色：客户端（Client）——驱动三个反射动作的演示者。
 * 类结构：配合示例对象 Product（被透视对象）、ReflectionInspector（变体一：只读透视）、
 *         ReflectiveInvoker（变体二：按名调用），以及 JDK 反射 API 的 Constructor 完成反射创建。
 * 设计思路：三个步骤层层递进——先"看"（inspect 把类结构当数据打印）、再"动"（invoke 按字符串名调用方法，
 *         连私有方法都穿透）、最后"造"（Constructor 反射创建对象）；每一步都体现同一件事：
 *         代码里写死的类型/方法名，变成了运行时可读可改的数据。
 * 适用场景：一切需要"通用地处理任意类"的框架能力。
 * Spring 对照：Spring 的 Bean 实例化（按配置的类名反射 new 对象）、依赖注入（反射读字段并赋值）、
 *         方法调用（AOP/事务代理）三步与本次演示一一对应。
 * 通俗理解：X 光机——透视任意对象（看类名/字段/方法），还能隔空操作（调方法），
 *         甚至按图纸重新造一个（反射创建），全程不用写死代码。
 * 运行方式：java com.example.designpattern.reflection.ReflectionDemo
 */
public class ReflectionDemo {

    /**
     * 程序入口：演示反射三件套——透视结构（变体一）、动态调用（变体二）、反射创建对象
     * @param args 命令行参数（本演示不使用）
     */
    public static void main(String[] args) {
        System.out.println("========== 反射模式（Reflection）演示 ==========");

        // 1. 准备被透视对象：一个普通商品对象（编译期它只是 Object 视角，运行时才揭晓真身）
        Object product = new Product("智能手机", 2999.0);
        System.out.println("1. 被透视对象就绪：" + product + "\n");

        // 2. 变体一：透视对象结构——打印运行时类名/字段/方法列表
        //    演示特征：参数类型是 Object，却能打印出真实类的全名、父类、私有字段与私有方法——
        //    反射把"类型信息"变成可读的数据，这就是通用化的基石
        System.out.println("--- 变体一：ReflectionInspector 透视对象结构 ---");
        ReflectionInspector.inspect(product);
        System.out.println();

        // 3. 变体二：动态调用公开方法——方法名是运行时传入的字符串，而不是编译期写死的调用
        //    演示特征：调用目标由"数据"（字符串 "getName"）决定，写工具的人根本不认识 Product 类
        System.out.println("--- 变体二：ReflectiveInvoker 按方法名动态调用 ---");
        Object name = ReflectiveInvoker.invoke(product, "getName");
        System.out.println("  动态调用 getName() 结果：" + name);

        // 4. 变体二进阶：动态调用私有方法——setAccessible 突破访问限制（编译期外部绝对调不到）
        //    演示特征：私有方法 raisePrice 也被"隔空操作"，这就是框架能进对象内部干活的原理
        System.out.println();
        System.out.println("--- 变体二进阶：穿透 private 调用私有方法 ---");
        ReflectiveInvoker.invokeWithArgs(product, "raisePrice", 10.0);
        System.out.println("  调用后对象状态：" + product);

        // 5. 反射创建对象：拿构造器（Constructor）在运行时"按图纸造对象"
        //    演示特征：类名与参数都是运行时数据，代码里没有 new Product(...)，对象照样造出来
        System.out.println();
        System.out.println("--- 反射创建对象：运行时 new 一个对象 ---");
        try {
            Constructor<?> constructor = Product.class.getConstructor(String.class, double.class);
            Object created = constructor.newInstance("蓝牙耳机", 499.0);
            System.out.println("  反射创建成功：" + created);
            // 对刚造出来的对象同样可以动态调用——框架拿到反射创建的对象后常接着装配（注入依赖）
            System.out.println("  对反射创建的对象动态调用 getPrice() 结果：" + ReflectiveInvoker.invoke(created, "getPrice"));
        } catch (Exception e) {
            System.out.println("  反射创建失败：" + e.getMessage());
        }

        System.out.println("==================================================");
        System.out.println("要点：反射把类型信息也变成数据，框架靠它实现通用化（依赖注入/序列化/ORM 的基石）");
    }
}
