package com.example.designpattern.dependencyinjection;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * 【依赖注入】（Dependency Injection，架构类）——迷你 DI 容器：模拟 Spring IoC 容器的注册与自动注入
 * 角色：注入器/容器（Assembler），依赖注入模式的核心角色——负责创建对象并完成依赖装配。
 * 类结构：持有"类型注册表 implTypes（接口 → 实现类）"与"单例池 singletons（类型 → 已创建实例）"；
 *         提供 register(Class,Class) 注册映射、create(Class) 反射实例化并扫描 @Inject 字段注入；
 *         被 DependencyInjectionDemo 调用演示"容器自动注入"。
 * 设计思路：模拟 Spring 容器的核心三步——注册（对照 BeanDefinition 注册）、实例化（反射 new）、
 *         注入（扫描 @Inject 字段递归解析依赖并 set 值）；
 *         依赖的创建与装配全部收归容器，业务类只需声明"我要什么"，不需要知道"怎么来"，
 *         这就是控制反转（IoC，创建权从业务类反转到容器）+ 依赖注入（DI，
 *         依赖由容器塞给业务类）的完整闭环；
 *         默认"单例"（每次 create 同一类型返回同一实例），对照 Spring 的默认作用域 singleton。
 * 适用场景：Spring 的 ApplicationContext 即生产级实现（getBean 等价于 create）；
 *         本类只保留教学必需的十几行反射，真实框架还要处理作用域、生命周期回调、
 *         循环依赖（A 依赖 B、B 又依赖 A）、@PostConstruct 等复杂问题。
 * 通俗理解：就像一台"自动配料机"——你点一杯奶茶（create），机器（容器）先看配方表（注册表）
 *         知道你点的"奶茶"该用哪种做法（接口→实现），再自动把茶底、奶、珍珠（依赖）
 *         一个不落地加好递给你，你只管喝（用），不管怎么做（创建）。
 */
public class MiniContainer {

    /** 类型注册表：接口类型 → 实现类（对照 Spring 的 BeanDefinition 注册表） */
    private final Map<Class<?>, Class<?>> implTypes = new HashMap<Class<?>, Class<?>>();

    /** 单例池：类型 → 已创建好的实例（对照 Spring 的单例池 singletonObjects） */
    private final Map<Class<?>, Object> singletons = new HashMap<Class<?>, Object>();

    /**
     * 注册接口与实现的映射：告诉容器"当有人要这个类型时，给他创建哪种实现"
     * @param type     接口类型（或任意类型）
     * @param implType 该接口的实现类（必须有无参构造器）
     */
    public void register(Class<?> type, Class<?> implType) {
        implTypes.put(type, implType);
        System.out.println("  [MiniContainer] 注册映射：" + type.getSimpleName() + " → " + implType.getSimpleName());
    }

    /**
     * 从容器获取对象：若已创建则直接返回单例，否则反射实例化 + 扫描 @Inject 字段自动注入
     * @param type 需要的类型（接口或类）
     * @param <T>  泛型占位符（泛型：让方法能适配任意类型的语法），返回类型与入参类型一致
     * @return 装配好依赖的对象
     * @throws IllegalStateException 未注册且无无参构造器、或依赖缺失时抛出
     */
    public <T> T create(Class<T> type) {
        // 第 1 步：单例池已有直接返回——对照 Spring 默认单例作用域（singleton），多次 getBean 返回同一实例
        Object existing = singletons.get(type);
        if (existing != null) {
            System.out.println("  [MiniContainer] " + type.getSimpleName() + " 单例池已存在，直接复用同一实例");
            return type.cast(existing);
        }
        // 第 2 步：查注册表确定实现类（接口 → 实现类的映射，没注册过就用类型本身）
        Class<?> implType = implTypes.get(type);
        if (implType == null) {
            implType = type;
        }
        // 第 3 步：反射实例化（对照 Spring 根据 BeanDefinition 反射 new 出 bean）
        Object instance = instantiate(implType);
        // 第 4 步：扫描 @Inject 字段并注入（对照 Spring 的依赖注入阶段）
        injectFields(instance, implType);
        // 第 5 步：放入单例池，后续 create 直接复用
        singletons.put(type, instance);
        return type.cast(instance);
    }

    /**
     * 反射调用无参构造器创建对象
     * @param implType 要实例化的实现类
     * @return 新创建的对象（依赖尚未注入）
     * @throws IllegalStateException 类没有无参构造器或构造器不可访问时抛出
     */
    private Object instantiate(Class<?> implType) {
        try {
            Object instance = implType.getDeclaredConstructor().newInstance();
            System.out.println("  [MiniContainer] 反射实例化 " + implType.getSimpleName()
                    + "（创建权已从调用方转移到容器——控制反转）");
            return instance;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("容器实例化失败：" + implType.getName()
                    + "（需要一个可访问的无参构造器）", e);
        }
    }

    /**
     * 扫描对象声明字段中带 @Inject 注解的字段，逐个解析依赖并注入
     * @param instance 待注入的对象
     * @param implType 对象的实际类型（在其声明的字段中扫描注解）
     */
    private void injectFields(Object instance, Class<?> implType) {
        for (Field field : implType.getDeclaredFields()) {
            if (field.isAnnotationPresent(Inject.class)) {
                // 按字段类型解析依赖：单例池有则复用，注册表有则递归创建
                Object dependency = resolve(field.getType());
                try {
                    // setAccessible 突破 private 限制，允许给私有字段赋值（对照 Spring 底层同为反射注入）
                    field.setAccessible(true);
                    field.set(instance, dependency);
                    System.out.println("  [MiniContainer] 扫描到 @Inject 字段 " + field.getName()
                            + "，注入 ← " + dependency.getClass().getSimpleName());
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("字段注入失败：" + field.getName(), e);
                }
            }
        }
    }

    /**
     * 按类型解析依赖：单例池命中直接复用，注册表命中递归创建，否则报错
     * @param fieldType 依赖的接口/类类型
     * @return 该类型的实例
     * @throws IllegalStateException 容器中查无此类型时抛出
     */
    private Object resolve(Class<?> fieldType) {
        Object bean = singletons.get(fieldType);
        if (bean != null) {
            return bean;
        }
        if (implTypes.containsKey(fieldType)) {
            return create(fieldType);
        }
        throw new IllegalStateException("容器中未注册依赖：" + fieldType.getName()
                + "，请先 register(...)");
    }
}
