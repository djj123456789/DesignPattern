package com.example.designpattern.roleobject;

import java.util.HashMap;
import java.util.Map;

/**
 * 【角色对象模式】（Role Object，架构类）——客户：核心对象 + 角色表，负责把角色动态挂到同一个人身上
 * 意图：把“一个人”与“一个人在各种场合扮演的角色”分开，角色以插件形式动态挂到核心对象上、可增可减，
 *      避免把所有领域行为堆砌进一个核心类。
 * 角色：组合体（Composite）——核心与角色的“装配台”，模式核心。
 * 类结构：持有 CustomerCore（身份）+ 角色表 Map&lt;Class&lt;? extends Role&gt;, Role&gt;（角色类型 → 角色实例）；
 *         addRole(Role) 把角色挂上，getRole(Class) 按类型取角色，hasRole(Class) 判断是否拥有某角色，
 *         removeRole(Class) 动态摘下角色；被演示客户端 RoleObjectDemo 调用。
 * 设计思路：角色表用“角色类型”作键，保证同一类型只有一个实例（一个人只能有一个“借阅者”马甲，不会穿两件）；
 *         getRole 用泛型（泛型：编译期类型检查，拿出来的角色不用强转）返回具体角色类型，调用方直接点出角色行为；
 *         add/remove 都是运行时操作——角色可动态增减，新增角色只需新增角色类，核心与 Customer 都不用改。
 * 适用场景：同一实体多角色共存且动态变化的领域建模（客户、账号、员工）。
 * Spring 对照：Spring Security 的 UserDetails + GrantedAuthority 集合就是本类的工业实现——
 *             用户（UserDetails）挂多个权限角色（GrantedAuthority），鉴权时按角色类型判断。
 * 通俗理解：一个人的“衣帽间”——核心是本人，衣帽间（角色表）里挂着各种马甲；去图书馆披读者马甲，
 *         去证券公司披投资者马甲，同一人两种角色行为；马甲随挂随脱（动态增减）。
 */
public class Customer {

    /** 核心对象：客户的身份证（身份数据） */
    private final CustomerCore core;
    /** 角色表：角色类型 → 角色实例（同一类型角色只能挂一个，一人不穿两件同样的马甲） */
    private final Map<Class<? extends Role>, Role> roles = new HashMap<Class<? extends Role>, Role>();

    /**
     * 创建客户：先有身份证（核心），角色后续动态挂上
     * @param core 核心对象
     */
    public Customer(CustomerCore core) {
        this.core = core;
    }

    /**
     * 获取核心对象（身份证）
     * @return 核心对象
     */
    public CustomerCore getCore() {
        return core;
    }

    /**
     * 挂载角色：把一种角色动态附加到本客户身上（角色可运行时增减）
     * @param role 角色实例（内部持有同一个核心对象的引用）
     */
    public void addRole(Role role) {
        roles.put(role.getClass(), role);
        System.out.println("  [客户] " + core + " 挂上「" + role.getRoleName() + "」角色（角色表新增一项，核心对象不变）");
    }

    /**
     * 按类型获取角色：取出客户身上某一种角色的马甲，进而调用该角色的行为
     * @param roleClass 角色类型，如 BorrowerRole.class
     * @param <T>       角色类型（泛型：返回类型与传入的 Class 一致，调用方无需强转）
     * @return 该类型的角色实例；未挂载时返回 null
     */
    public <T extends Role> T getRole(Class<T> roleClass) {
        return roleClass.cast(roles.get(roleClass));
    }

    /**
     * 判断客户是否拥有某种角色
     * @param roleClass 角色类型
     * @return true 表示已挂载该角色
     */
    public boolean hasRole(Class<? extends Role> roleClass) {
        return roles.containsKey(roleClass);
    }

    /**
     * 摘下角色：动态移除一种角色（移除后该角色的行为立即不可用，其余角色不受影响）
     * @param roleClass 角色类型
     */
    public void removeRole(Class<? extends Role> roleClass) {
        Role removed = roles.remove(roleClass);
        System.out.println("  [客户] " + core + " 摘下「" + (removed == null ? "未挂载的角色" : removed.getRoleName())
                + "」角色（角色表移除一项）");
    }
}
