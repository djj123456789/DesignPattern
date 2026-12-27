package com.example.designpattern.roleobject;

/**
 * 【角色对象模式】（Role Object，架构类）——角色契约：挂在核心对象上的一种“身份 + 行为集合”
 * 意图：把“一个人”与“一个人在各种场合扮演的角色”分开，角色以插件形式动态挂到核心对象上，
 *      避免把所有领域行为堆砌进一个核心类。
 * 角色：角色（Role）——核心对象在不同场景下的行为马甲。
 * 类结构：被 BorrowerRole（借阅者）、InvestorRole（投资者）实现；
 *         实现类都持有 CustomerCore 引用（角色要围绕某个核心转），由 Customer.addRole 挂到核心对象上，
 *         经 Customer.getRole(Class) 按类型取出使用。
 * 设计思路：角色是“行为 + 身份”的最小打包单位——每种角色一个类，互不干扰；
 *         与继承（子类继承父类，一个类只能“是”一种）相比，角色可以多个同时挂到同一核心上
 *         （一个人同时是读者和投资者），且运行时动态增删（继承在编译期就定死了）。
 * 适用场景：客户、用户等“身份多变、行为集合可组合”的领域建模。
 * Spring 对照：Spring Security 的 GrantedAuthority（授权对象）就是角色的工业实现——
 *             同一个用户对象（UserDetails）挂多个 GrantedAuthority（ROLE_USER、ROLE_ADMIN），按角色授权。
 * 通俗理解：公司工牌上的“职务卡”——同一个人可以同时别着“经理”和“读者”两张卡，去不同场合亮不同的卡。
 */
public interface Role {

    /**
     * 获取角色名称（标识这个角色是什么，如 "借阅者"、"投资者"）
     * @return 角色名称
     */
    String getRoleName();
}
