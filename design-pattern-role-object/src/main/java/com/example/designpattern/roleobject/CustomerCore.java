package com.example.designpattern.roleobject;

/**
 * 【角色对象模式】（Role Object，架构类）——核心对象：客户的“身份证”，只有身份数据，没有任何领域行为
 * 意图：把“一个人”与“一个人在各种场合扮演的角色（角色：同一对象在不同场景下的行为集合）”分开，
 *      角色以插件形式动态挂到核心对象上，避免把所有领域行为堆砌进一个核心类。
 * 角色：核心对象（Core）——被各种角色“穿戴”的宿主。
 * 类结构：只保存 id 与姓名两个身份字段，提供 getter 与 toString；
 *         被 Customer 持有，并被 BorrowerRole/InvestorRole 等角色持有引用——角色围绕核心转，核心不认识角色。
 * 设计思路：核心对象保持“纯净”（只装身份数据，不装任何业务方法）——新增一种角色（如“健身会员”）时，
 *         核心类一行都不用改，只需新增一个角色类挂上去，符合开闭原则（对扩展开放、对修改关闭）。
 * 适用场景：同一实体在多个业务场景拥有不同行为集合的领域建模（客户在银行是储户、在商场是买家）。
 * Spring 对照：Spring Security 中的用户主体（UserDetails 的 username 等身份属性）就是本类的工业实现——
 *             用户主体只装身份，权限行为全在 GrantedAuthority 角色里。
 * 通俗理解：同一个人——在公司是经理（审批权限），在图书馆是读者（借书权限）；
 *         “人”（核心）还是那个人，变的只是“挂在身上”的角色马甲。
 */
public class CustomerCore {

    /** 客户 id（身份标识） */
    private final int id;
    /** 客户姓名 */
    private final String name;

    /**
     * 创建客户核心（身份证）
     * @param id   客户 id
     * @param name 客户姓名
     */
    public CustomerCore(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * 获取客户 id
     * @return 客户 id
     */
    public int getId() {
        return id;
    }

    /**
     * 获取客户姓名
     * @return 客户姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 核心对象的文本描述（核心只有身份，没有任何业务行为）
     * @return 形如 "张三(id=1001)" 的描述
     */
    @Override
    public String toString() {
        return name + "(id=" + id + ")";
    }
}
