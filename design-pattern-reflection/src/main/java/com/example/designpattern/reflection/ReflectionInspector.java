package com.example.designpattern.reflection;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * 【反射模式】（Reflection，架构类）——反射检查器（变体一）：运行时透视任意对象，打印类名/字段/方法列表
 * <p>
 * 意图：让程序在运行时检查并操作任意对象的类型信息（类名、字段、方法），
 *      把"类型"本身当成数据来读写，框架（依赖注入、ORM、序列化）的通用化能力都建在它之上。
 * 角色：反射检查器（Inspector）——只读视角的反射工具，专注"看结构"，不改不调。
 * 类结构：提供静态方法 inspect(Object)，内部使用 JDK 反射 API 的 Class/Field/Method；
 *         被演示客户端 ReflectionDemo 调用。
 * 设计思路：入口参数是 Object（编译期只知道"是个对象"），运行时却能用 getClass() 拿到
 *         真实类型——这就是"类型信息变成数据"；随后逐项打印类名、父类、接口、
 *         字段（名字+类型）、方法（签名），像 X 光片一样把对象内部结构照出来。
 * 适用场景：调试工具、对象可视化、序列化框架（把字段名/值转成 JSON/XML）、
 *         ORM 框架（把类字段映射成数据库列）等一切"通用处理任意对象"的场景。
 * Spring 对照：Spring 启动时对每个 Bean 做"类扫描"（bean 的字段、方法、注解都靠反射读取），
 *         与本类的 inspect 同源同技术。
 * 通俗理解：X 光机——不拆开对象就能看到它的"骨架"：类名是病历姓名，字段是骨骼，方法是器官功能清单。
 */
public class ReflectionInspector {

    /** 私有构造：工具类不需要实例化，只提供静态方法 */
    private ReflectionInspector() {
    }

    /**
     * 透视对象结构（变体一核心）：打印运行时类名、父类、接口、全部字段与全部方法
     * 职责说明：只"读"对象的结构信息，不做任何修改与调用——反射的只读用法
     * @param obj 任意对象（编译期类型是 Object，运行时才揭晓真实类型）
     */
    public static void inspect(Object obj) {
        // 第 1 步：拿到运行时类型（编译期只知道 obj 是 Object，这里揭晓真实身份）
        Class<?> clazz = obj.getClass();
        System.out.println("  --- X 光透视开始：运行时类型信息 ---");
        System.out.println("  类全名   : " + clazz.getName());
        System.out.println("  类简单名 : " + clazz.getSimpleName());

        // 第 2 步：父类与接口——继承链也是运行时可读的数据
        Class<?> superClass = clazz.getSuperclass();
        System.out.println("  父类     : " + (superClass == null ? "无" : superClass.getName()));
        Class<?>[] interfaces = clazz.getInterfaces();
        if (interfaces.length == 0) {
            System.out.println("  实现接口 : 无");
        } else {
            for (Class<?> i : interfaces) {
                System.out.println("  实现接口 : " + i.getName());
            }
        }

        // 第 3 步：字段列表——getDeclaredFields() 返回本类声明的全部字段（含私有）
        Field[] fields = clazz.getDeclaredFields();
        System.out.println("  字段列表（共 " + fields.length + " 个，含私有）:");
        for (Field field : fields) {
            // Modifier.toString 把修饰符位掩码翻译成 "private static final" 这样的文本
            System.out.println("    - " + Modifier.toString(field.getModifiers()) + " "
                    + field.getType().getSimpleName() + " " + field.getName());
        }

        // 第 4 步：方法列表——getDeclaredMethods() 返回本类声明的全部方法（含私有）
        Method[] methods = clazz.getDeclaredMethods();
        System.out.println("  方法列表（共 " + methods.length + " 个，含私有）:");
        for (Method method : methods) {
            System.out.println("    - " + Modifier.toString(method.getModifiers()) + " "
                    + method.getReturnType().getSimpleName() + " " + method.getName() + "()");
        }
        System.out.println("  --- X 光透视结束 ---");
    }
}
