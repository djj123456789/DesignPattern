package com.example.designpattern.reflection;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 【反射模式】（Reflection，架构类）——反射调用器（变体二）：运行时按方法名动态调用任意对象的方法，不必写死代码
 * <p>
 * 意图：让程序在运行时检查并操作任意对象的类型信息（类名、字段、方法），
 *      把"类型"本身当成数据来读写，框架（依赖注入、ORM、序列化）的通用化能力都建在它之上。
 * 角色：反射调用器（Invoker）——写视角的反射工具，专注"按名调用"，与检查器（变体一）互补。
 * 类结构：提供静态方法 invoke(Object, String, Object...)，内部用 JDK 反射 API 的 Method；
 *         被演示客户端 ReflectionDemo 调用。
 * 设计思路：方法名是字符串（数据）而不是编译期写死的调用（代码），
 *         意味着"要调哪个方法"可以在运行时才决定；再配合 setAccessible(true)
 *         突破 private 访问限制，连私有方法都能调——这正是框架能"进到对象内部干活"的原因。
 * 适用场景：框架的通用执行引擎——测试框架按注解/配置执行方法、Spring 按 @Bean 注解调用工厂方法、
 *         命令分发器按命令名调用对应处理方法。
 * Spring 对照：Spring 的 BeanPostProcessor、@Bean 工厂方法调用、AOP 代理最终都通过
 *         Method.invoke 完成，与本类做法完全一致。
 * 通俗理解：电话总机——不需要认识每个部门的人，拿到"姓名（方法名）"就能接通（调用），
 *         哪怕是谢绝外人直拨的内线（私有方法）也能通过总机转进去。
 */
public class ReflectiveInvoker {

    /** 私有构造：工具类不需要实例化，只提供静态方法 */
    private ReflectiveInvoker() {
    }

    /**
     * 按方法名动态调用对象的方法（变体二核心）：支持无参方法，找不到方法时抛运行时异常
     * 职责说明：方法名以字符串传入——调用目标由"运行时的数据"决定，而不是编译期写死的代码
     * @param obj        目标对象
     * @param methodName 要调用的方法名（运行时才知道的字符串）
     * @return 方法返回值；void 方法返回 null
     */
    public static Object invoke(Object obj, String methodName) {
        Class<?> clazz = obj.getClass();
        try {
            // 第 1 步：按名字找到方法（这里演示无参方法；带参方法见下面 invokeForPrivate 的做法）
            Method method = clazz.getDeclaredMethod(methodName);
            // 第 2 步：突破访问控制——私有方法也允许调用（Java 8 允许，Java 17 对 JDK 内部类收紧）
            method.setAccessible(true);
            // 第 3 步：在 obj 上真正执行该方法（invoke 的底层由 JVM 直接支持）
            return method.invoke(obj);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("对象 " + clazz.getSimpleName() + " 上没有方法：" + methodName, e);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("没有权限调用方法：" + methodName, e);
        } catch (InvocationTargetException e) {
            // 被调用的方法自己抛了异常时，原始异常包在 InvocationTargetException 里
            throw new IllegalStateException("调用方法 " + methodName + " 时内部抛异常：" + e.getCause(), e);
        }
    }

    /**
     * 按方法名 + 参数值动态调用（带参版）：根据参数的实际类型定位方法，演示私有带参方法的动态调用
     * @param obj        目标对象
     * @param methodName 要调用的方法名
     * @param args       参数值（按顺序与方法形参一一对应）
     * @return 方法返回值；void 方法返回 null
     */
    public static Object invokeWithArgs(Object obj, String methodName, Object... args) {
        Class<?> clazz = obj.getClass();
        // 第 1 步：根据参数值拼出参数类型数组（找方法需要"名字 + 参数类型"才能唯一确定）
        Class<?>[] paramTypes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            paramTypes[i] = args[i].getClass();
        }
        try {
            Method method;
            try {
                // 第 2 步：按"方法名 + 参数类型"定位方法（先按参数值的运行时类型找）
                method = clazz.getDeclaredMethod(methodName, paramTypes);
            } catch (NoSuchMethodException e) {
                // 第 2 步补充：没找到时，把包装类型翻译成基本类型再找一次——
                // 参数值 10.0 传进来会被装箱（把基本类型包成对象）成 Double，
                // 而方法签名里写的可能是基本类型 double，两者在反射里是不同"型号"，必须对齐
                for (int i = 0; i < paramTypes.length; i++) {
                    paramTypes[i] = primitiveOf(paramTypes[i]);
                }
                method = clazz.getDeclaredMethod(methodName, paramTypes);
            }
            // 第 3 步：突破访问控制（本演示用私有方法 raisePrice 展示这一能力）
            method.setAccessible(true);
            // 第 4 步：动态执行，传入参数值
            return method.invoke(obj, args);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("对象 " + clazz.getSimpleName() + " 上没有方法：" + methodName, e);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("没有权限调用方法：" + methodName, e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("调用方法 " + methodName + " 时内部抛异常：" + e.getCause(), e);
        }
    }

    /**
     * 把包装类型翻译成对应的基本类型（如 Double.class → double.class），非包装类型原样返回
     * 职责说明：反射按"型号"精确匹配方法，包装类型与基本类型是两种型号，查找方法前必须对齐
     * @param wrapperType 参数值的运行时类型（可能是包装类型）
     * @return 对应的基本类型；若传入的不是包装类型则原样返回
     */
    private static Class<?> primitiveOf(Class<?> wrapperType) {
        if (wrapperType == Double.class) {
            return double.class;
        }
        if (wrapperType == Integer.class) {
            return int.class;
        }
        if (wrapperType == Long.class) {
            return long.class;
        }
        if (wrapperType == Float.class) {
            return float.class;
        }
        if (wrapperType == Boolean.class) {
            return boolean.class;
        }
        if (wrapperType == Byte.class) {
            return byte.class;
        }
        if (wrapperType == Short.class) {
            return short.class;
        }
        if (wrapperType == Character.class) {
            return char.class;
        }
        return wrapperType;
    }
}
