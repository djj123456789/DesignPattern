package com.example.designpattern.registry;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 【注册表模式】（Registry，架构/持久层常用模式）——注册表：全局对象注册与按名查找的"登记处"
 * <p>
 * 职责：提供全局唯一的对象登记与查找入口——登记（register）、按名查找（lookup）、
 * 注销（remove）、清空（removeAll）、列出全部登记名（names），
 * 让程序各处都能凭"名字"拿到同一个对象实例，而不必把对象引用一路传递。
 * <p>
 * 角色：注册表（Registry）——本模式的核心角色，全局共享的"登记簿"。
 * <p>
 * 类结构：内部持有静态 Map&lt;String, Service&gt;（名称 → 实例）作为登记簿；
 * 对外提供 register / lookup / remove / removeAll / names 五个静态操作；
 * 静态成员 + 静态方法意味着整个程序只有一份登记簿，任何代码位置都能直接访问。
 * <p>
 * 设计思路：把"查找共享对象"集中到一个全局登记处——
 * 需要服务时按名字 lookup，而不是把服务对象作为参数一路传递
 * （传递依赖：构造函数参数、方法参数层层接力地把对象传下去）。
 * 好处：省掉大量"传参样板代码"，任何角落都能方便地取到共享对象；
 * 风险：全局状态让依赖关系变得隐晦（谁在用这个对象，从代码签名上看不出来）、
 * 难以测试与并发维护，所以本类特意提供 remove / removeAll，
 * 用"登记簿可清理"提醒使用者克制使用，避免退化成"全局大杂烩"。
 * <p>
 * 适用场景：少量全局共享对象的集中管理（应用配置、公共组件、连接池入口等）；
 * 对应 Spring 容器本身（Bean 名 → 实例的注册表）、JDK 的 RMI Registry、JNDI 命名服务等。
 * <p>
 * 通俗理解：小区门卫室的"快递代收登记本"——每个快递（对象）登记一个姓名（名字），
 * 谁去领只要报名字就能拿到（lookup），不用挨家挨户敲门问（层层传参）；
 * 但如果登记本越写越厚、谁都能乱写乱撕，
 * 最后谁也说不清哪个快递是谁的——这就是过度使用的风险。
 */
public class Registry {

    /** 登记簿：名称 → 实例。静态成员保证整个程序共享同一份登记簿 */
    private static Map<String, Service> registry = new HashMap<String, Service>();

    /**
     * 登记服务：把服务实例以"名称 → 实例"的形式记入登记簿
     * @param service 待登记的服务实例（其名称由 service.getName() 提供，作为登记键）
     */
    public static void register(Service service) {
        String name = service.getName();
        if (registry.containsKey(name)) {
            // 同名已登记：提示覆盖风险——这正是全局登记簿可能被"悄悄顶替"的隐患
            System.out.println("  [提示] 名称 " + name + " 已登记过，本次登记将覆盖原实例");
        }
        registry.put(name, service);
        System.out.println("  已登记服务：" + name);
    }

    /**
     * 按名查找服务：从登记簿中取出对应实例
     * @param name 服务名称（登记时的键）
     * @return 对应的服务实例；未登记过则返回 null
     */
    public static Service lookup(String name) {
        return registry.get(name);
    }

    /**
     * 注销服务：把指定名称的服务从登记簿中移除
     * @param name 待移除的服务名称
     * @return 被移除的服务实例；若本来就没登记，返回 null（语义与 Map.remove 一致）
     */
    public static Service remove(String name) {
        Service removed = registry.remove(name);
        if (removed != null) {
            System.out.println("  已注销服务：" + name);
        } else {
            System.out.println("  [提示] 名称 " + name + " 未登记，无需注销");
        }
        return removed;
    }

    /**
     * 清空登记簿：移除全部已登记服务（模拟"重新初始化"场景）
     */
    public static void removeAll() {
        registry.clear();
        System.out.println("  登记簿已清空");
    }

    /**
     * 列出当前全部登记名：返回只读视图，防止外部直接修改登记簿
     * @return 当前登记簿中全部服务名称的只读集合
     */
    public static Set<String> names() {
        return Collections.unmodifiableSet(registry.keySet());
    }

    /**
     * 私有构造：本类是纯静态工具形态的注册表，禁止外部实例化
     */
    private Registry() {
    }
}
