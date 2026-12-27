package com.example.designpattern.dependencyinjection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 【依赖注入】（Dependency Injection，架构类）——自定义注入注解：标记字段"这个依赖不由我自己创建，交给容器注入"
 * 意图：在运行期保留注解信息，让 MiniContainer 能通过反射（程序运行时动态读取和调用类的能力）
 *      读到被标记的字段并自动赋值，模拟 Spring 的 @Autowired。
 * 角色：注入标记（并非独立角色，而是连接容器与业务对象的"契约"）。
 * 类结构：@Target(ElementType.FIELD) 限定只能加在字段上（Spring 的 @Autowired 还能加在
 *         构造器、setter 方法上，教学版从简只支持字段）；
 *         被 FieldInjectedService 的 repository 字段使用，由 MiniContainer 扫描识别。
 * 设计思路：注解本身不干活，只做"标记"——真正执行注入的是容器里的反射代码；
 *         把"标记"与"执行"分离，业务类只需声明"我需要这个依赖"，
 *         依赖从哪来、何时给全部由容器决定，这正是控制反转（IoC，
 *         创建依赖的权力从业务类反转到容器）的落地点。
 * 适用场景：Spring 中 @Autowired/@Resource 注入 Service、Mapper 等 bean 的机制即此原理；
 *         Java 注解 + 反射是框架实现依赖注入的标准手法。
 * 通俗理解：就像包裹上贴的"收货地址"标签——标签本身不送货，
 *         但快递员（容器）看到标签就知道把货（依赖对象）送到哪个字段里。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Inject {
}
