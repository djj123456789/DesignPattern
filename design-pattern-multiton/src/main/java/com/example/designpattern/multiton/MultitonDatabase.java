package com.example.designpattern.multiton;

import java.util.HashMap;
import java.util.Map;

/**
 * 【多例模式】(Multiton,创建型)——多例类:按环境名(key)管理数据库连接,每个 key 全局只有一个实例。
 * <p>
 * 意图:保证一个类在"每个 key"下仅有一个实例,并按 key 提供访问点——可看作单例模式的推广。
 * 角色:多例(Multiton)——具体多例类(ConcreteMultiton):按 key 懒创建并登记各 key 的唯一实例
 * 类结构:私有构造器 + 私有静态 Map 注册表(instances) + 静态同步工厂方法 getInstance(key);
 *         本模块中由 MultitonDemo 的 main 按 "dev"/"prod" 等 key 多次调用 getInstance,
 *         比对 hashCode 验证"同一 key 同一实例、不同 key 不同实例"。
 * 设计思路:把单例的"全局唯一"放宽为"每 key 唯一":实例注册表(Map,键值对容器)中
 *         key 已存在就直接复用已有实例,key 不存在才创建并登记(注册:创建后放入 Map);
 *         方法加 synchronized(同步锁:同一时刻只允许一个线程进入)保证多线程同时
 *         首次请求同一 key 时也只会创建一个实例,不破坏"每 key 唯一"。
 * 与单例/对象池的区别:单例=全类只有 1 个实例;多例=每 key 1 个实例(实例总数 = key 种类数);
 *         对象池=实例用后归还、可被再次借出(实例数与 key 无关,实例会被反复创建/回收)。
 * 适用场景:多环境配置、多数据源连接管理、按租户隔离的缓存等"一类一实例"的场景。
 * Spring 对照:Spring 的多数据源(如 @DS 注解 + DynamicDataSource 按数据源名路由连接)
 *             与 NamedBean(按 bean 名从容器取 bean)的思想一致——名字即 key,按名取唯一实例。
 * <p>
 * 通俗理解:单身公寓楼——整栋楼不是只住一个人(那是单例),而是"每个房间号住一个人":
 *         报同一房间号(同一个 key),开门见到的永远是同一位住户(同一个实例);
 *         换一个房间号,才会见到另一位住户。对象池则像"钟点房":谁用完退房,下一个人接着住。
 */
public class MultitonDatabase {

    /** 实例注册表:key(环境名)→ 该环境下全局唯一的数据库连接实例
     *  为什么用 Map:按 key 快速查找实例,已创建就直接复用,这是"每 key 唯一"的数据根基 */
    private static final Map<String, MultitonDatabase> instances = new HashMap<String, MultitonDatabase>();

    /** 环境名 key:决定本实例归属哪个环境(如 dev/test/prod) */
    private final String key;

    /** 该环境对应的数据库连接串:演示"不同 key 的实例携带不同数据" */
    private final String connectionUrl;

    /**
     * 私有构造:杜绝外部 new,实例只能经 getInstance(key) 按 key 创建并登记。
     * 为什么私有:与单例同理,封死外部随意 new 的通道,保证"每个 key 只创建一次"
     * 由本类集中控制,不会出现绕过注册表的野实例。
     * @param key 环境名(如 dev/test/prod)
     */
    private MultitonDatabase(String key) {
        this.key = key;
        // 由 key 派生连接串,体现"不同 key 的实例携带不同数据"
        this.connectionUrl = "jdbc:mysql://" + key + "-db:3306/demo";
        // 创建时打印 hashCode,便于演示观察"什么时候真正创建了新实例"
        System.out.println("  [创建] 环境 " + key + " 的数据库连接实例(hashCode: " + hashCode() + ")");
    }

    /**
     * 按 key 获取全局唯一实例(懒加载 + 线程安全)。
     * 为什么加 synchronized:多线程同时首次请求同一 key 时,若不加锁,
     * 可能各自穿过判空、重复创建,破坏"每 key 唯一"的契约;
     * 锁住整个方法,同一时刻只有一个线程执行"查表 + 建实例"。
     * @param key 环境名,作为实例注册表的键
     * @return 该 key 对应的唯一实例(首次请求时创建并登记,之后直接复用)
     */
    public static synchronized MultitonDatabase getInstance(String key) {
        MultitonDatabase instance = instances.get(key);      // 先查注册表:key 已存在说明实例早已创建
        if (instance == null) {
            instance = new MultitonDatabase(key);            // 懒加载:首次用到该 key 时才创建,不用不创建
            instances.put(key, instance);                    // 登记注册:放入 Map,之后同一 key 一律复用
        }
        return instance;
    }

    /**
     * 获取当前注册表中已创建实例的个数:便于演示"实例总数 = key 种类数"。
     * @return 已创建实例个数
     */
    public static int getInstanceCount() {
        return instances.size();
    }

    /**
     * 获取环境名。
     * @return 本实例归属的环境名 key
     */
    public String getKey() {
        return key;
    }

    /**
     * 获取数据库连接串。
     * @return 本实例持有的连接串
     */
    public String getConnectionUrl() {
        return connectionUrl;
    }

    /**
     * 模拟连接数据库:演示多例实例对外提供的服务能力,
     * 调用方始终经由"该 key 下的唯一实例"执行业务。
     */
    public void connect() {
        System.out.println("  [" + key + "] 已连接数据库:" + connectionUrl);
    }
}
