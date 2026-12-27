package com.example.designpattern.simplefactory;

/**
 * 【简单工厂】(Simple Factory,创建型)——工厂类:根据类型名集中创建图形,并提供反射创建变体。
 * <p>
 * 意图:把分散在客户端各处的 new 逻辑集中到一处,客户端只需"报名字"就能拿到产品。
 * 角色:工厂(Factory),简单工厂三大角色之一。
 * 类结构:提供两个静态工厂方法——createShape(String type) 用 if-else 分支创建;
 *         createShapeByReflect(String className) 用 Class.forName 反射(程序运行时
 *         动态加载类并创建实例)创建;供 SimpleFactoryDemo 的 main 调用对比。
 * 设计思路:创建决策(if-else 判断)集中在工厂一处,客户端只依赖 Shape 接口与 ShapeFactory,
 *         新增图形时客户端调用代码不动;但"新增产品要改工厂的 if-else"本身违反
 *         开闭原则(对扩展开放、对修改关闭)——这正是简单工厂与工厂方法模式的本质区别:
 *         工厂方法为"每个产品配一个工厂",新增产品只新增工厂类、旧代码零修改
 *         (见 design-pattern-factory-method 模块)。
 * 适用场景:产品种类少且稳定、客户端只关心"要什么"不关心"怎么 new"的简单场景。
 * Spring 对照:Spring 的 BeanFactory 按 bean 名创建对象也是集中式创建,
 *             但 Spring 用"配置 + 反射"取代硬编码 if-else,新增 bean 无需改框架代码。
 * <p>
 * 通俗理解:电话总机——客户只需报一个分机号(类型名),总机(工厂)负责把线接到对应部门
 *          (创建对应产品);但每新开一个部门,总机的接线表(if-else)就要改一次。
 */
public final class ShapeFactory {

    /**
     * 私有构造:工厂只提供静态方法,不允许被实例化。
     * 为什么私有:工厂的全部能力都在静态方法里,实例化工厂毫无意义,私有构造明确禁止。
     */
    private ShapeFactory() {
    }

    /**
     * 按类型名创建图形(if-else 分支方式)。
     * 为什么用 if-else:简单工厂的核心就是"集中判断",类型少时直观易懂;
     * 缺点:新增产品必须修改本方法,违反开闭原则——这正是与工厂方法模式的分水岭。
     * @param type 类型名,如 "circle"/"square"/"rectangle"(忽略大小写)
     * @return 对应的图形产品;不认识的名字返回 null
     */
    public static Shape createShape(String type) {
        if ("circle".equalsIgnoreCase(type)) {
            return new Circle();
        } else if ("square".equalsIgnoreCase(type)) {
            return new Square();
        } else if ("rectangle".equalsIgnoreCase(type)) {
            return new Rectangle();
        }
        return null;                 // 未知类型返回 null,由客户端自行判空兜底
    }

    /**
     * 按全限定类名反射创建图形(反射变体)。
     * 为什么用反射:类名写进配置或参数后,新增产品类可以不改工厂代码——
     * 缓解了 if-else 变体"新增产品必改工厂"的开闭原则问题;代价是
     * 类名拼错要到运行时才报错,且反射创建有一定性能开销。
     * @param className 图形类的全限定类名(包名.类名),如 "com.example.designpattern.simplefactory.Circle"
     * @return 反射创建出的图形产品;类不存在或无法实例化时返回 null
     */
    public static Shape createShapeByReflect(String className) {
        try {
            // 反射第一步:按类名加载类(类不存在抛 ClassNotFoundException)
            Class<?> clazz = Class.forName(className);
            // 反射第二步:取无参构造器并调用它创建实例,再转成 Shape。
            // 这是 Java 7 起推荐的反射创建写法(Java 8 完全可用);
            // 更老的写法 clazz.newInstance() 自 JDK9 起被官方弃用,故不采用
            return (Shape) clazz.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            // 反射相关异常统一兜底:类不存在/不可实例化/构造器不可访问/构造器内部抛异常等,
            // 编译期都发现不了,只能运行时兜底——这就是反射创建要付出的代价
            System.out.println("  [反射创建失败] " + className + " 原因:" + e.getMessage());
        }
        return null;
    }
}
