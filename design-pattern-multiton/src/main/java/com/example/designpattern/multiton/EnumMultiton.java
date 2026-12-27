package com.example.designpattern.multiton;

/**
 * 【多例模式】(Multiton,创建型)——枚举式多例变体:DEV/TEST/PROD 三个枚举常量各自持有一个实例。
 * <p>
 * 意图:用 Java 枚举(enum:语言层面保证常量个数固定的特殊类)实现"每 key 一个实例",
 *      枚举常量数量固定且由 JVM 保证全局唯一,免去手写注册表与同步代码。
 * 角色:多例(Multiton)——枚举式多例(EnumMultiton):每个枚举常量即一个 key 下的唯一实例
 * 类结构:DEV/TEST/PROD 三个枚举常量各自持有环境名与连接串字段;
 *         本模块中由 MultitonDemo 的 main 两次引用同一枚举常量验证唯一,
 *         并对照 MultitonDatabase 的"Map 注册表"实现,展示多例的两种写法。
 * 设计思路:复用单例模式中"枚举式"的安全机制(JVM 保证枚举常量全局唯一、防反射/序列化破坏),
 *         把"1 个常量"推广为"N 个常量",每个常量天然就是一个 key 的唯一实例;
 *         缺点是 key 必须预先在代码里枚举,不能在运行时动态增加新环境。
 * 适用场景:key 集合固定且已知(如部署环境 dev/test/prod、日志级别)的多例场景;
 *           对照 singleton 模块 EnumSingleton:单例只声明 1 个常量,这里声明 3 个。
 * <p>
 * 通俗理解:公司只有三枚专用章——开发章、测试章、生产章各一枚,每枚章固定配一个章盒
 *          (枚举常量),要盖章必须报章名;章的数量和种类在刻章时就定死了,不能临时加刻新章。
 */
public enum EnumMultiton {

    /** 开发环境实例:枚举常量本身即该 key 下的唯一实例 */
    DEV("dev", "jdbc:mysql://dev-db:3306/demo"),

    /** 测试环境实例 */
    TEST("test", "jdbc:mysql://test-db:3306/demo"),

    /** 生产环境实例 */
    PROD("prod", "jdbc:mysql://prod-db:3306/demo");

    /** 环境名 key */
    private final String key;

    /** 数据库连接串:每个常量携带各自环境的数据 */
    private final String connectionUrl;

    /**
     * 枚举私有构造:由 JVM 在类加载时为每个常量调用一次,天然保证"每 key 一次"。
     * @param key 环境名
     * @param connectionUrl 连接串
     */
    EnumMultiton(String key, String connectionUrl) {
        this.key = key;
        this.connectionUrl = connectionUrl;
    }

    /**
     * 获取环境名。
     * @return 本常量对应的环境名 key
     */
    public String getKey() {
        return key;
    }

    /**
     * 获取数据库连接串。
     * @return 本常量携带的连接串
     */
    public String getConnectionUrl() {
        return connectionUrl;
    }

    /**
     * 模拟连接数据库:与 Map 注册表变体提供相同的服务能力,便于两种写法对比。
     */
    public void connect() {
        System.out.println("  [" + key + "] 已连接数据库:" + connectionUrl);
    }
}
